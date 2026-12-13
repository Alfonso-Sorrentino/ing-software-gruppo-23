/**
 * @file ClassroomService.java
 * @brief Servizio applicativo per la gestione delle aule
 */

package it.unisa.diem.softeng.group23.service;

import it.unisa.diem.softeng.group23.model.Archive;
import it.unisa.diem.softeng.group23.model.Booking;
import it.unisa.diem.softeng.group23.model.Classroom;
import it.unisa.diem.softeng.group23.model.Constraints;

import it.unisa.diem.softeng.group23.validation.ClassroomValidator;

import it.unisa.diem.softeng.group23.input.ClassroomInput;
import it.unisa.diem.softeng.group23.exception.Field;
import it.unisa.diem.softeng.group23.exception.ValidationException;
import it.unisa.diem.softeng.group23.exception.PersistenceException;
import it.unisa.diem.softeng.group23.exception.ReferentialIntegrityException;

import java.util.UUID;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.time.Clock;
import java.time.LocalDateTime;

/**
 * @class ClassroomService
 * @brief Realizza i casi d'uso relativi alle aule
 * 
 * Gestisce la visualizzazione, la ricerca, l'inserimento, la modifica e la cancellazione delle aule.
 * I dati inseriti sono verificati e normalizzati da ClassroomValidator.
 * Il servizio controlla le regole che richiedono l'archivio: l'unicità del codice e l'integrità
 * referenziale, cioè l'assenza di prenotazioni attive alla cancellazione.
 * Ogni modifica passa da `ArchiveStore.commit()`.
 * L'aula mantiene il proprio identificativo quando è modificata, quindi le prenotazioni restano valide.
 * 
 * L'istante corrente è letto da un Clock passato al costruttore, per rendere i test riproducibili.
 * 
 * @see ClassroomValidator
 * @see ArchiveStore
 */
public class ClassroomService 
{
    private final ArchiveStore store;               ///< Archivio corrente per la lettura, la modifica, il salvataggio atomico e la notifica
    private final ClassroomValidator validator;     ///< Validatore dei dati inseriti nel modulo per le aule
    private final Clock clock;                      ///< Riferimento temporale sull'istante corrente


    /**
     * @brief Costruttore del servizio
     * 
     * @param[in] store     Archivio corrente su cui leggere e applicare le modifiche
     * @param[in] validator Validatore dei dati delle aule
     * @param[in] clock     Riferimento temporale da cui ricavare data e ora correnti
     */
    public ClassroomService(ArchiveStore store, ClassroomValidator validator, Clock clock)
    {
        this.store = store;
        this.validator = validator;
        this.clock = clock;
    }


    /*------------------METHODS------------------*/
    
    
    /**
     * @brief Restituisce tutte le aule in archivio
     * @return Lista delle aule ordinata per codice. Vuota se non ci sono aule registrate
     */
    public List<Classroom> getAll()
    {
        List<Classroom> classrooms = new ArrayList<>(store.getArchive().getClassrooms());
        Collections.sort(classrooms);

        return classrooms;
    }

    /**
     * @brief Ricerca le aule combinando tutti i criteri di ricerca indicati
     * 
     * Nome e codice ammettono una corrispondenza parziale, senza distinzione di maiuscole e minuscole.
     * Un criterio `null` o vuoto non è applicato.
     * 
     * @param[in] name          Testo da cercare nel nome
     * @param[in] code          Testo da cercare nel codice 
     * @param[in] minCapacity   Capacità minima richiesta 
     * 
     * @throws ValidationException Se la capienza minima è inferiore a 1: la ricerca non è eseguita
     * 
     * @return Lista delle aule che rispettano tutti i criteri, ordinate per codice, vuota se non ce ne sono
     */
    public List<Classroom> search(String name, String code, Integer minCapacity) throws ValidationException
    {
        if(minCapacity != null && minCapacity < Constraints.MIN_CAPACITY)
            throw new ValidationException(Map.of(Field.CAPACITY, "La capienza minima deve essere almeno " + Constraints.MIN_CAPACITY));

        List<Classroom> result = new ArrayList<>();

        for(Classroom c : getAll())
        {
            boolean nameMatches = name == null || name.isBlank() || c.getName().toLowerCase().contains(name.trim().toLowerCase());
            boolean codeMatches = code == null || code.isBlank() || c.getCode().toLowerCase().contains(code.trim().toLowerCase());
            boolean capacityMatches = minCapacity == null || c.getCapacity() >= minCapacity;

            if(nameMatches && codeMatches && capacityMatches)
                result.add(c);
        }

        return result;
    }

    /**
     * @brief Inserisce una nuova aula
     * 
     * Verifica e normalizza i dati tramite il validatore.
     * Controlla che il codice non sia già utilizzato da un'altra aula.
     * Genera l'identificativo e registra l'aula con un'unica modifica dell'archivio.
     * 
     * @param[in] input Dati dell'aula inseriti nel modulo
     * 
     * @throws ValidationException   Se i dati non rispettano i vincoli o il codice è già in uso
     * @throws PersistenceException  Se il salvataggio dell'archivio fallisce
     * 
     * @return Aula registrata con l'identificativo generato
     */
    public Classroom add(ClassroomInput input) throws ValidationException, PersistenceException
    {
        ClassroomInput clean = validator.validate(input);

        if(isCodeInUse(clean.getCode(), null))
            throw new ValidationException(Map.of(Field.CODE, "Il codice è già usato da un'altra aula"));

        Classroom classroom = new Classroom(UUID.randomUUID().toString(), clean.getCode(), clean.getName(), clean.getBuilding(), Integer.parseInt(clean.getFloor()), Integer.parseInt(clean.getCapacity()));

        store.commit(archive -> archive.getClassrooms().add(classroom));

        return classroom;
    }

    /**
     * @brief Modifica i dati di un'aula
     * 
     * L'aula mantiene lo stesso identificativo, quindi le prenotazioni restano valide.
     * Il codice è rifiutato solo se appartiene a un'altra aula.
     * 
     * @param[in] id      Identificativo dell'aula da modificare
     * @param[in] input   Nuovi dati dell'aula inseriti nel modulo
     * 
     * @throws IllegalArgumentException   Se nessuna aula ha l'identificativo indicato
     * @throws ValidationException        Se i dati non rispettano i vincoli o il codice appartiene a un'altra aula
     * @throws PersistenceException       Se il salvataggio dell'archivio fallisce
     * 
     * @return Aula aggiornata
     */
    public Classroom update(String id, ClassroomInput input) throws ValidationException, PersistenceException
    {
        if(store.getArchive().findClassroom(id) == null)
            throw new IllegalArgumentException("Classroom not found: " + id);

        ClassroomInput clean = validator.validate(input);

        if(isCodeInUse(clean.getCode(), id))
            throw new ValidationException(Map.of(Field.CODE, "Il codice è già usato da un'altra aula"));

        store.commit(archive -> {
            Classroom classroom = archive.findClassroom(id);
            classroom.setCode(clean.getCode());
            classroom.setName(clean.getName());
            classroom.setBuilding(clean.getBuilding());
            classroom.setFloor(Integer.parseInt(clean.getFloor()));
            classroom.setCapacity(Integer.parseInt(clean.getCapacity()));
        });

        return store.getArchive().findClassroom(id);
    }

    /**
     * @brief Conta le prenotazioni attive di un'aula
     * 
     * Vengono considerate tutte le prenotazioni programmate (non ancora iniziate) 
     * oppure attualmente in corso (non ancora concluse).
     * 
     * @param[in] id Identificativo dell'aula
     * 
     * @return Numero di prenotazioni attive dell'aula
     */
    public int countActiveBookings(String id)
    {
        LocalDateTime now = LocalDateTime.now(clock);
        int count = 0;

        for(Booking b : store.getArchive().getBookings())
        {
            if(b.getClassroomId().equals(id) && !b.isConcluded(now))
                count++;
        }

        return count;
    }

    /**
     * @brief Cancella l'aula e le sue prenotazioni concluse
     * 
     * @param[in] id Identificativo dell'aula da cancellare
     * 
     * @throws ReferentialIntegrityException   Se l'aula ha almeno una prenotazione attiva: viene indicato il numero di prenotazioni attive
     * @throws PersistenceException            Se il salvataggio dell'archivio fallisce
     */
    public void delete(String id) throws ReferentialIntegrityException, PersistenceException
    {
        int active = countActiveBookings(id);
        if(active > 0)
            throw new ReferentialIntegrityException(active);

        store.commit(archive -> {
            archive.getClassrooms().removeIf(c -> c.getId().equals(id));
            archive.getBookings().removeIf(b -> b.getClassroomId().equals(id));
        });
    }

    /**
     * @brief Il metodo controlla se un codice è gia assegnato a un'altra aula
     * 
     * Il confronto non distingue maiuscole e minuscole.
     * 
     * @param[in] code         Codice da verificare
     * @param[in] excludedId   Identificativo dell'aula da escludere dal controllo. `null` per non escluderne nessuna
     * 
     * @return `true` se esiste un'aula diversa da `excludedId` con lo stesso codice, `false` altrimenti
     */
    private boolean isCodeInUse(String code, String excludedId)
    {
        Archive archive = store.getArchive();

        for(Classroom c : archive.getClassrooms())
        {
            if(c.getCode().equalsIgnoreCase(code) && !c.getId().equals(excludedId))
                return true;
        }

        return false;
    }
}