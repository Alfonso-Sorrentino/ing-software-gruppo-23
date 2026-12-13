/**
 * @file BookingService.java
 * @brief Servizio applicativo per la gestione delle prenotazioni
 */

package it.unisa.diem.softeng.group23.service;

import it.unisa.diem.softeng.group23.model.Booking;
import it.unisa.diem.softeng.group23.model.Classroom;

import it.unisa.diem.softeng.group23.validation.BookingValidator;

import it.unisa.diem.softeng.group23.exception.ValidationException;
import it.unisa.diem.softeng.group23.input.BookingRequest;
import it.unisa.diem.softeng.group23.exception.Field;
import it.unisa.diem.softeng.group23.exception.PersistenceException;
import it.unisa.diem.softeng.group23.exception.ConflictException;
import it.unisa.diem.softeng.group23.exception.BookingStartedException;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.time.LocalTime;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Clock;

/**
 * @class BookingService
 * @brief Realizza i casi d'uso relativi alle prenotazioni
 * 
 * Gestisce la ricerca delle aule disponibili, la consultazione, l'inserimento, la modifica e la cancellazione 
 * di prenotazioni singole o ricorrenti.
 * Delega la validazione dei dati al BookingValidator.
 * Delega la generazione delle occorrenze al RecurrenceGenerator.
 * Delega il rilevamento delle sovrapposizioni di aule e docenti al ConflictChecker. 
 * Ogni modifica passa da `ArchiveStore.commit()`.
 * Una prenotazione modificata singolarmente mantiene il proprio identificativo e l'eventuale serie.
 * La modifica delle occorrenze successive sostituisce le occorrenze con nuove istanze, con nuovi identificativi e lo stesso identificativo di serie. 
 * 
 * L'istante corrente è letto da un Clock passato al costruttore, per rendere i test riproducibili.
 * 
 * @see RecurrenceGenerator
 * @see ConflictChecker
 * @see BookingValidator
 * @see ArchiveStore
 */
public class BookingService
{
    private final ArchiveStore store;             ///< Archivio corrente, l'unico punto di lettura dei dati
    private final BookingValidator validator;     ///< Validatore dei dati inseriti nel modulo per le prenotazioni
    private final ConflictChecker checker;        ///< Componente che rileva le sovrapposizioni per aula e per docente
    private final RecurrenceGenerator generator;  ///< Componente che genera le occorrenze settimanali di una serie
    private final Clock clock;                    ///< Riferimento temporale sull'istante corrente


    /**
     * @brief Costruttore del servizio BookingService
     * 
     * @param[in] store         Archivio corrente su cui leggere e applicare le modifiche
     * @param[in] validator     Validatore dei dati delle prenotazioni
     * @param[in] checker       Componente per il controllo dei conflitti
     * @param[in] generator     Generatore delle occorrenze delle prenotazioni ricorrenti
     * @param[in] clock         Riferimento temporale da cui ricavare data e ora correnti
     */
    public BookingService(ArchiveStore store, BookingValidator validator, ConflictChecker checker, RecurrenceGenerator generator, Clock clock)
    {
        this.store = store;
        this.validator = validator;
        this.checker = checker;
        this.generator = generator;
        this.clock = clock;
    }


    /*------------------METHODS------------------*/


    /**
     * @brief Restituisce tutte le prenotazioni dell'archivio
     * @return Lista non modificabile delle prenotazioni, ordinata per data e ora di inizio. Vuota se non sono presenti prenotazioni
     */
    public List<Booking> getAll()
    {
        return store.getArchive().getBookings().stream().sorted().toList();
    }

    /**
     * @brief Restituisce le prenotazioni che rispettano i filtri indicati
     *
     * I filtri si combinano: se sono indicati entrambi, sono restituite le prenotazioni
     * dell'aula tenute dal docente. Un filtro `null` non è applicato, quindi senza filtri
     * sono restituite tutte le prenotazioni.
     *
     * @param[in] classroomId Identificativo dell'aula
     * @param[in] lecturerId  Identificativo del docente
     *
     * @return Lista non modificabile delle prenotazioni corrispondenti, ordinata per data e ora di inizio. Vuota se non ce ne sono
     */
    public List<Booking> filter(String classroomId, String lecturerId)
    {
        return store.getArchive().getBookings().stream()
            .filter(booking -> classroomId == null || booking.getClassroomId().equals(classroomId))
            .filter(booking -> lecturerId == null || booking.getLecturerId().equals(lecturerId))
            .sorted()
            .toList();
    }

    /**
     * @brief Cerca le aulee libere in una fascia oraria
     * 
     * Verifica prima la fascia oraria tramite il BookingValidator per poi 
     * selezionare le aulee che non hanno prenotazioni attive sovrappose alla fascia.
     * 
     * @param[in] date      Giorno della fascia, dal lunedì al sabato e non nel passato
     * @param[in] startTime Ora di inzio
     * @param[in] endTime   Ora di fine
     * 
     * @throws ValidationException Se la fascia oraria inserita non rispetta i vincoli
     * 
     * @return Lista delle aulee disponibili, ordinate per codice. Vuota se non ce ne sono
     */
    public List<Classroom> findAvailableClassrooms(LocalDate date, LocalTime startTime, LocalTime endTime) throws ValidationException
    {
        validator.validateSlot(date, startTime, endTime);

        List<Booking> bookings = store.getArchive().getBookings();
        LocalDateTime now = LocalDateTime.now(clock);

        return store.getArchive().getClassrooms().stream().filter(c -> checker.isFree(c.getId(), date, startTime, endTime, bookings, now)).sorted().toList();
    }

    /**
     * @brief Inserisce una prenotazione singola
     * 
     * La prenotazione registrata non appartiene a nessuna serie.
     * 
     * @param[in] request Dati inseriti nel modulo
     * 
     * @throws ValidationException   Se i dati non rispettano i vincoli
     * @throws ConflictException     Se l'aula è occupata o il docente è impegnato nella fascia oraria
     * @throws PersistenceException  Se il salvataggio dell'archivio fallisce
     * 
     * @return Prenotazione registrata con l'indentificativo generato
     */
    public Booking addSingle(BookingRequest request) throws ValidationException, ConflictException, PersistenceException
    {
        BookingRequest validatedRequest = validator.validate(request);
        Booking newBooking = new Booking(UUID.randomUUID().toString(), validatedRequest.getClassroomId(), validatedRequest.getLecturerId(), validatedRequest.getType(), validatedRequest.getTitle(), validatedRequest.getDate(), validatedRequest.getStartTime(), validatedRequest.getEndTime());

        List<Booking> existing = store.getArchive().getBookings().stream().toList();
        
        checker.check(newBooking, existing, LocalDateTime.now(clock));

        store.commit(a -> a.getBookings().add(newBooking));

        return newBooking;
            
    }
    
    /**
     * @brief Inserisce una serie di prenotazioni settimanali
     * 
     * Genera un'occorrenza a settimana, nello stesso giorno e nella stessa fascia oraria, dalla data iniziale alla data di fine inclusa.
     * Tutte le occorrenze sono verificate prima della registrazione: la serie è registrata per intero o per nulla. 
     * 
     * @param[in] request Dati inseriti nel modulo
     * 
     * @throws ValidationException    Se i dati non rispettano i vincoli
     * @throws ConflicetException     Lanciata alla prima occorrenza in conflitto per aula o docente 
     * @throws PersistanceException   Se il salvataggio dell'archivio fallisce
     * 
     * @return Occorrenze registrare ordinate per data con lo stesso identificativo di serie
     */
    public List<Booking> addRecurring(BookingRequest request) throws ValidationException, ConflictException, PersistenceException
    {
        BookingRequest validatedReccurringRequest = validator.validate(request);
        List<Booking> newRecurringBookings = generator.generate(validatedReccurringRequest, UUID.randomUUID().toString());

        List<Booking> existing = store.getArchive().getBookings().stream().toList();

        for(Booking validation : newRecurringBookings)
            checker.check(validation, existing, LocalDateTime.now(clock));

        store.commit(a -> a.getBookings().addAll(newRecurringBookings));

        return newRecurringBookings;
    }

    /**
     * @brief Modifica una singola prenotazione o una singola occorrenza di una serie
     * 
     * La prenotazione è sostituita da una nuova istanza con lo stesso identificativo e lo stesso identificativo di serie. 
     * Il controllo dei conflitti esclude la prenotazione stessa.
     * 
     * @param[in] id        Identificativo della prenotazione da modificare
     * @param[in] request   Nuovi dati della prenotazione
     * 
     * @throws BookingStartedException    Se la prenotazione è già iniziata o conclusa
     * @throws ValidationException        Se i nuovi dati non rispettano i vincoli
     * @throws ConflictException          Se l'aula o il docente sono occupati nel nuovo intervallo
     * @throws PersistenceException       Se il salvataggio dell'archivio fallisce
     *
     * @return Prenotazione aggiornata
     */
    public Booking update(String id, BookingRequest request) throws BookingStartedException, ValidationException, ConflictException, PersistenceException
    {
        
        Booking booking = store.getArchive().findBooking(id);
        BookingRequest updateRequest = validator.validate(request);

        Booking updateBooking = new Booking(id, updateRequest.getClassroomId(), updateRequest.getLecturerId(), updateRequest.getType(), updateRequest.getTitle(), updateRequest.getDate(), updateRequest.getStartTime(), updateRequest.getEndTime(), booking.getSeriesId());

        List<Booking> existing = store.getArchive().getBookings().stream().toList();

        if(booking.hasStarted(LocalDateTime.now(clock)) || booking.isConcluded(LocalDateTime.now(clock)))
            throw new BookingStartedException(booking);

        checker.check(updateBooking, existing, Set.of(id), LocalDateTime.now(clock));

        store.commit(a -> a.getBookings().replaceAll(b -> b.getId().equals(id) ? updateBooking : b));

        return updateBooking;
    }

    /**
     * @brief Calcola le nuove occorrenze per la modifica delle successive
     *
     * Serve a mostrare all'operatore le occorrenze che risulteranno prima della conferma.
     * L'archivio non viene modificato.
     *
     * @param[in] id        Identificativo dell'occorrenza da cui parte la modifica
     * @param[in] request   Nuovi dati, compresa la data di termine della serie
     *
     * @throws BookingStartedException  Se l'occorrenza selezionata è già iniziata o conclusa
     * @throws ValidationException      Se i dati non rispettano i vincoli o se la nuova data non è successiva all'ultima occorrenza non modificata
     * 
     * @return Le nuove occorrenze che sostituirebbero quella selezionata e le successive
     */
    public List<Booking> previewFollowing(String id, BookingRequest request) throws BookingStartedException, ValidationException
    {
        Booking selected = store.getArchive().findBooking(id);

        if(selected.hasStarted(LocalDateTime.now(clock)))
            throw new BookingStartedException(selected);

        return buildFollowing(selected, request);

    }

    /**
     * @brief Modifica un'occorrenza e tutte le successive della stessa serie
     *
     * Rimuove l'occorrenza selezionata e le successive non ancora iniziate e registra
     * le nuove occorrenze con nuovi identificativi e lo stesso identificativo di serie.
     * Il controllo dei conflitti esclude le occorrenze sostituite.
     *
     * @param[in] id        Identificativo dell'occorrenza da cui parte la modifica
     * @param[in] request   Nuovi dati, compresa la data di termine della serie
     *
     * @throws BookingStartedException   Se l'occorrenza selezionata è già iniziata o conclusa
     * @throws ValidationException       Se i dati non rispettano i vincoli o se la nuova data non è valida
     * @throws ConflictException         Alla prima nuova occorrenza in conflitto per aula o docente
     * @throws PersistenceException      Se il salvataggio dell'archivio fallisce
     *
     * @return Le nuove occorrenze registrate, ordinate per data.
     */
    public List<Booking> updateFollowing(String id, BookingRequest request) throws BookingStartedException, ValidationException, ConflictException, PersistenceException
    {
        Booking selected = store.getArchive().findBooking(id);

        if(selected.hasStarted(LocalDateTime.now(clock)))
            throw new BookingStartedException(selected);

        List<Booking> replacements = buildFollowing(selected, request);
        Set<String> replacedIds = following(selected).stream().map(Booking::getId).collect(Collectors.toSet());

        List<Booking> existing = store.getArchive().getBookings();
        LocalDateTime now = LocalDateTime.now(clock);

        for(Booking occurrence : replacements)
            checker.check(occurrence, existing, replacedIds, now);

        store.commit(a -> {
            a.getBookings().removeIf(b -> replacedIds.contains(b.getId()));
            a.getBookings().addAll(replacements);
        });

        return replacements;
    }

    /**
     * @brief Cancella una prenotazione o una singola occorrenza di una serie
     *
     * @param[in] id Identificativo della prenotazione da cancellare
     *
     * @throws BookingStartedException    Se la prenotazione è già iniziata o conclusa
     * @throws PersistenceException       Se il salvataggio dell'archivio fallisce
     */
    public void delete(String id) throws BookingStartedException, PersistenceException
    {
        Booking booking = store.getArchive().findBooking(id);

        if(booking.hasStarted(LocalDateTime.now(clock)))
            throw new BookingStartedException(booking);

        store.commit(a -> a.getBookings().removeIf(b -> b.getId().equals(id)));
    }

    /**
     * @brief Conta le occorrenze coinvolte da una cancellazione o da una modifica delle successive
     *
     * Il valore è mostrato nella richiesta di conferma. Un risultato pari a 1 indica
     * che non esistono occorrenze successive.
     *
     * @param[in] id Identificativo dell'occorrenza selezionata
     * 
     * @return Numero di occorrenze della serie non ancora iniziate, a partire da quella selezionata
     */
    public int countFollowing(String id)
    {
        return following(store.getArchive().findBooking(id)).size();
    }

    /**
     * @brief Cancella un'occorrenza e tutte le successive della stessa serie
     *
     * @param[in] id Identificativo dell'occorrenza da cui parte la cancellazione
     *
     * @throws BookingStartedException    Se l'occorrenza selezionata è già iniziata o conclusa
     * @throws PersistenceException       Se il salvataggio dell'archivio fallisce
     *
     * @return Numero di occorrenze rimosse.
     */
    public int deleteFollowing(String id) throws BookingStartedException, PersistenceException
    {
        Booking selected = store.getArchive().findBooking(id);
        if(selected.hasStarted(LocalDateTime.now(clock)))
            throw new BookingStartedException(selected);

        Set<String> ids = following(selected).stream().map(Booking::getId).collect(Collectors.toSet());
        store.commit(a -> a.getBookings().removeIf(b -> ids.contains(b.getId())));

        return ids.size();
    }

    /**
     * @brief Restituisce le prenotazioni di un periodo per il calendario
     *
     * @param[in] from  Primo giorno del periodo
     * @param[in] to    Ultimo giorno del periodo
     *
     * @return Lista delle prenotazioni, ordinate per data e ora di inizio
     */
    public List<Booking> getBetween(LocalDate from, LocalDate to)
    {
        return store.getArchive().getBookings().stream().filter(b -> (b.getDate().isEqual(from) || b.getDate().isAfter(from)) && (b.getDate().isEqual(to) || b.getDate().isBefore(to))).sorted().toList();
    }

    /**
     * @brief Restituisce l'occorrenza selezionata e le successive della stessa serie non ancora iniziate
     *
     * Per una prenotazione singola restituisce solo la prenotazione stessa.
     *
     * @param[in] selected Occorrenza da cui partire
     *
     * @return Occorrenze coinvolte, ordinate per data
     */
    private List<Booking> following(Booking selected)
    {
        if(!selected.isRecurring())
            return List.of(selected);

        LocalDateTime now = LocalDateTime.now(clock);

        return getAll().stream()
            .filter(b -> selected.getSeriesId().equals(b.getSeriesId()))
            .filter(b -> !b.getStartDateTime().isBefore(selected.getStartDateTime()))
            .filter(b -> !b.hasStarted(now))
            .toList();
    }

    /**
     * @brief Valida i nuovi dati e genera le occorrenze che sostituiranno quella selezionata e le successive
     *
     * La nuova data deve essere successiva all'ultima occorrenza della serie che resta invariata.
     *
     * @param[in] selected  Occorrenza da cui parte la modifica
     * @param[in] request   Nuovi dati, compresa la data di termine della serie
     *
     * @throws ValidationException Se i dati non rispettano i vincoli o la nuova data non è successiva all'ultima occorrenza invariata
     *
     * @return Nuove occorrenze, ordinate per data, con lo stesso identificativo di serie
     */
    private List<Booking> buildFollowing(Booking selected, BookingRequest request) throws ValidationException
    {
        BookingRequest validated = validator.validate(request);

        LocalDate lastKept = getAll().stream()
            .filter(b -> selected.isRecurring() && selected.getSeriesId().equals(b.getSeriesId()))
            .filter(b -> b.getStartDateTime().isBefore(selected.getStartDateTime()))
            .map(Booking::getDate)
            .max(Comparator.naturalOrder())
            .orElse(null);

        if(lastKept != null && !validated.getDate().isAfter(lastKept))
            throw new ValidationException(Map.of(Field.DATE, "La nuova data deve essere successiva all'ultima occorrenza non modificata"));

        return generator.generate(validated, selected.getSeriesId());
    }
}