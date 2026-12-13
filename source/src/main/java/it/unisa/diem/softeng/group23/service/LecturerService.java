/**
 * @file LecturerService.java
 * @brief Servizio applicativo per la gestione dei docenti
 */

package it.unisa.diem.softeng.group23.service;

import it.unisa.diem.softeng.group23.model.Lecturer;
import it.unisa.diem.softeng.group23.validation.LecturerValidator;

import it.unisa.diem.softeng.group23.exception.ValidationException;
import it.unisa.diem.softeng.group23.input.LecturerInput;
import it.unisa.diem.softeng.group23.exception.Field;
import it.unisa.diem.softeng.group23.exception.PersistenceException;
import it.unisa.diem.softeng.group23.exception.ReferentialIntegrityException;

import java.util.UUID;
import java.util.Map;
import java.util.List;
import java.util.Locale;
import java.time.Clock;
import java.time.LocalDateTime;

/**
 * @class LecturerService
 * @brief Realizza i casi d'uso relativi ai docenti
 * 
 * Gestisce la visualizzazione, la ricerca, l'inserimento, la modifica e la cancellazione dei docenti.
 * I dati inseriti sono verificati e normalizzati da LecturerValidator. 
 * Il servizio controlla le regole che richiedono l'archivio: l'unicità dell'e-mail e l'integrità
 * referenziale, cioè l'assenza di prenotazioni attive alla cancellazione.
 * Ogni modifica passa da `ArchiveStore.commit()`.
 * Il docente mantiene il proprio identificativo quando è modificato, quindi le prenotazioni restano valide.
 * 
 * L'istante corrente è letto da un Clock passato al costruttore, per rendere i test riproducibili.
 * 
 * @see LecturerValidator
 * @see ArchiveStore
 */
public class LecturerService
{
    private final ArchiveStore store;             ///< Archivio corrente per la lettura, la modifica, il salvataggio atomico e la notifica
    private final LecturerValidator validator;    ///< Validatore dei dati inseriti nel modulo per i docenti
    private final Clock clock;                    ///< Riferimento temporale sull'istante corrente


    /**
     * @brief Costruttore del servizio LecturerService 
     * 
     * @param[in] store     Archivio corrente su cui leggere e applicare le modifiche
     * @param[in] validator Validatore dei dati dei docenti
     * @param[in] clock     Riferimento temporale da cui ricavare data e ora correnti
     */
    public LecturerService(ArchiveStore store, LecturerValidator validator, Clock clock)
    {
        if(store == null || validator == null || clock == null)
            throw new IllegalArgumentException("LecturerService dependencies cannot be null");

        this.store = store;
        this.validator = validator;
        this.clock = clock;
    }


    /*------------------METHODS------------------*/


    /**
     * @brief Restituisce tutti i docenti in archivio
     * @return Lista dei docenti ordinata per cognome e nome. Vuota se non ci sono docenti registrati
     */
    public List<Lecturer> getAll()
    {
        return store.getArchive().getLecturers().stream().sorted().toList();
    }

    /**
     * @brief Ricerca i docenti il cui cognome o la cui e-mail contengono il testo indicato
     * 
     * Il testo è confrontato sia con il cognome sia con l'email: un docente è incluso nei
     * risultati se almeno uno dei due lo contiene. 
     * Il confronto ammette una corrispondenza parziale, senza distinzione di maiuscole e minuscole, 
     * dopo la rimozione degli spazi iniziali e finali. 
     * Un testo `null` o vuoto non applica alcun filtro e restituisce tutti i docenti.
     * 
     * @param[in] text  Testo da cercare nel cognome o nell'email
     * 
     * @return Lista dei docenti corrispondenti, ordinati per cognome e nome, vuota se non ce ne sono
     */ 
    public List<Lecturer> search(String text)
    {
        String cleanText = (text == null ? "" : text.trim()).toLowerCase(Locale.ROOT);
        return store.getArchive().getLecturers().stream()
            .filter(lecturer -> lecturer.getEmail().contains(cleanText) || lecturer.getLastName().toLowerCase(Locale.ROOT).contains(cleanText))
            .sorted()
            .toList();
    }

    /**
     * @brief Inserisce un nuovo docente
     * 
     * Verifica e normalizza i dati tramite il validatore.
     * Controlla che l'email non sia già utilizzata da un altro docente.
     * Genera l'identificativo e registra il docente con un'unica modifica dell'archivio.
     * 
     * @param[in] input Dati del docente inseriti nel modulo
     * 
     * @throws ValidationException   Se i dati non rispettano i vincoli o l'email è già in uso
     * @throws PersistenceException  Se il salvataggio dell'archivio fallisce
     * 
     * @return Docente registrato con l'identificativo generato
     */
    public Lecturer add(LecturerInput input) throws ValidationException, PersistenceException
    {
        LecturerInput validatedInput = validator.validate(input);
        if(isEmailInUse(validatedInput.getEmail(), null))
            throw new ValidationException(Map.of(Field.EMAIL, "Email già in uso"));

        Lecturer newLecturer = new Lecturer(UUID.randomUUID().toString(), validatedInput.getEmail(), validatedInput.getFirstName(), validatedInput.getLastName());
        store.commit(archive -> archive.getLecturers().add(newLecturer));

        return newLecturer;
    }

    /**
     * @brief Modifica i dati di un docente
     * 
     * Il docente mantiene lo stesso identificativo, quindi le prenotazioni restano valide.
     * L'email è rifiutata solo se appartiene a un altro docente.
     * 
     * @param[in] id      Identificativo del docente da modificare
     * @param[in] input   Nuovi dati del docente inseriti nel modulo
     * 
     * @throws IllegalArgumentException Se l'archivio non contiene docenti con l'id indicato
     * @throws ValidationException  Se i dati non rispettano i vincoli o l'email appartiene a un altro docente
     * @throws PersistenceException Se il salvataggio dell'archivio fallisce
     * 
     * @return Docente aggiornato
     */
    public Lecturer update(String id, LecturerInput input) throws ValidationException, PersistenceException
    {
        if(store.getArchive().findLecturer(id) == null)
            throw new IllegalArgumentException("Lecturer ID not found");

        LecturerInput validatedInput = validator.validate(input);
        if(isEmailInUse(validatedInput.getEmail(), id))
            throw new ValidationException(Map.of(Field.EMAIL, "Email già in uso"));

        store.commit(archive -> {
            Lecturer lecturer = archive.findLecturer(id);
            lecturer.setEmail(validatedInput.getEmail());
            lecturer.setFirstName(validatedInput.getFirstName());
            lecturer.setLastName(validatedInput.getLastName());
        });

        return store.getArchive().findLecturer(id);
    }

    /**
     * @brief Conta le prenotazioni attive di un docente
     * 
     * Vengono considerate tutte le prenotazioni programmate (non ancora iniziate) 
     * oppure attualmente in corso (non ancora concluse).
     * 
     * @param[in] id Identificativo del docente
     * 
     * @return Numero di prenotazioni attive del docente
     */
    public int countActiveBookings(String id)
    {
        LocalDateTime now = LocalDateTime.now(clock);

        return (int) store.getArchive().getBookings().stream()
            .filter(booking -> booking.getLecturerId().equals(id) && !booking.isConcluded(now))
            .count();
    }

    /**
     * @brief Cancella un docente e le sue prenotazioni concluse
     * 
     * @param[in] id Identificativo del docente da cancellare
     * 
     * @throws IllegalArgumentException        Se l'archivio non contiene docenti con l'id indicato
     * @throws ReferentialIntegrityException   Se il docente ha almeno una prenotazione attiva: viene indicato il numero di prenotazioni attive
     * @throws PersistenceException            Se il salvataggio dell'archivio fallisce
     */
    public void delete(String id) throws ReferentialIntegrityException, PersistenceException
    {
        if(store.getArchive().findLecturer(id) == null)
            throw new IllegalArgumentException("Lecturer ID not found");
        
        int activeBookings = countActiveBookings(id);

        if(activeBookings > 0)
            throw new ReferentialIntegrityException(activeBookings);

        store.commit(archive -> {
            archive.getLecturers().removeIf(lecturer -> lecturer.getId().equals(id));
            archive.getBookings().removeIf(booking -> booking.getLecturerId().equals(id));
        });
    }
    
    /**
     * @brief Il metodo controlla se un'email è gia assegnata ad un altro docente
     * 
     * @param[in] email        Email da verificare
     * @param[in] excludedId   Identificativo del docente da escludere dal controllo
     * 
     * @return `true` se esiste un docente diverso da `excludedId` con la stessa email, `false` altrimenti
     */
    private boolean isEmailInUse(String email, String excludedId)
    {
        return store.getArchive().getLecturers().stream()
            .anyMatch(lecturer -> lecturer.getEmail().equalsIgnoreCase(email) && !lecturer.getId().equals(excludedId));
    }
}