package it.unisa.diem.softeng.group23.service;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import it.unisa.diem.softeng.group23.model.Archive;
import it.unisa.diem.softeng.group23.model.Lecturer;
import it.unisa.diem.softeng.group23.model.Booking;
import it.unisa.diem.softeng.group23.model.ActivityType;
import it.unisa.diem.softeng.group23.input.LecturerInput;
import it.unisa.diem.softeng.group23.exception.Field;
import it.unisa.diem.softeng.group23.exception.PersistenceException;
import it.unisa.diem.softeng.group23.exception.ReferentialIntegrityException;
import it.unisa.diem.softeng.group23.exception.ValidationException;
import it.unisa.diem.softeng.group23.validation.LecturerValidator;
import it.unisa.diem.softeng.group23.persistence.ArchiveRepository;

import java.util.List;
import java.util.ArrayList;
import java.time.Clock;
import java.time.ZoneId;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.nio.file.Path;
import java.io.IOException;

public class LecturerServiceTest
{
    private static final ZoneId ZONE = ZoneId.of("Europe/Rome");
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 14, 10, 0);
    private static final LocalDate TODAY = NOW.toLocalDate();
    private static final Clock CLOCK = Clock.fixed(NOW.atZone(ZONE).toInstant(), ZONE);

    private Archive archive;
    private FakeRepository repository;
    private ArchiveStore store;
    private LecturerService service;

    /** @brief Repository finto: registra i salvataggi e, se richiesto, simula un errore di scrittura */
    private static class FakeRepository implements ArchiveRepository
    {
        private Archive saved;
        private int saves;
        private boolean fail;

        @Override
        public Archive load()
        {
            return new Archive();
        }

        @Override
        public void save(Archive archive) throws PersistenceException
        {
            if(fail)
                throw new PersistenceException("Scrittura non riuscita", new IOException("Spazio insufficiente"));

            saved = archive;
            saves++;
        }

        @Override
        public Path getLocation()
        {
            return Path.of("archivio.json");
        }
    }

    @BeforeEach
    public void setup()
    {
        Lecturer lecturer1 = new Lecturer("lect1", "m.rossi@unisa.it", "Mario", "Rossi");
        Lecturer lecturer2 = new Lecturer("lect2", "a.bianchi@unisa.it", "Anna", "Bianchi");
        Lecturer lecturer3 = new Lecturer("lect3", "v.deluca@unisa.it", "Vincenzo", "De Luca");

        List<Booking> bookings = List.of(
            new Booking("book1", "class1", "lect1", ActivityType.LECTURE, "Lezione Semestre", TODAY.minusDays(2), LocalTime.of(9, 0), LocalTime.of(11, 0)),
            new Booking("book2", "class1", "lect1", ActivityType.LECTURE, "Lezione Semestre", TODAY, LocalTime.of(8, 0), NOW.toLocalTime()),
            new Booking("book3", "class1", "lect1", ActivityType.LECTURE, "Lezione Semestre", TODAY, NOW.toLocalTime(), LocalTime.of(12, 0)),
            new Booking("book4", "class1", "lect2", ActivityType.LECTURE, "Lezione Semestre", TODAY.plusDays(1), LocalTime.of(9, 0), LocalTime.of(11, 0)),
            new Booking("book5", "class1", "lect3", ActivityType.LECTURE, "Lezione Semestre", TODAY.minusDays(2), LocalTime.of(14, 0), LocalTime.of(16, 0))
        );

        archive = new Archive(null, List.of(lecturer1, lecturer2, lecturer3), bookings);
        repository = new FakeRepository();
        store = new ArchiveStore(archive, repository, CLOCK);
        service = new LecturerService(store, new LecturerValidator(), CLOCK);
    }

    /** @brief Restituisce i cognomi dei docenti, nell'ordine della lista */
    private List<String> lastNames(List<Lecturer> lecturers)
    {
        List<String> lastNames = new ArrayList<>();
        for(Lecturer lecturer : lecturers)
            lastNames.add(lecturer.getLastName());

        return lastNames;
    }

    /** @brief TC-LS-01: archivio, validatore o clock assenti sono un errore di programmazione */
    @Test
    public void testLecturerServiceNull()
    {
        assertThrows(IllegalArgumentException.class, () -> new LecturerService(null, new LecturerValidator(), CLOCK));
        assertThrows(IllegalArgumentException.class, () -> new LecturerService(store, null, CLOCK));
        assertThrows(IllegalArgumentException.class, () -> new LecturerService(store, new LecturerValidator(), null));
    }

    /** @brief TC-LS-02: getAll restituisce tutti i docenti ordinati per cognome */
    @Test
    public void testGetAll()
    {
        assertEquals(List.of("Bianchi", "De Luca", "Rossi"), lastNames(service.getAll()));
    }

    /** @brief TC-LS-03: un testo null, vuoto o di soli spazi non applica alcun filtro */
    @Test
    public void testSearchWithoutFilter()
    {
        assertEquals(List.of("Bianchi", "De Luca", "Rossi"), lastNames(service.search(null)));
        assertEquals(List.of("Bianchi", "De Luca", "Rossi"), lastNames(service.search("  ")));
    }

     /** @brief TC-LS-04: il cognome ammette una corrispondenza parziale, senza distinzione di maiuscole e dopo la rimozione degli spazi */
    @Test
    public void testSearchByLastName()
    {
        assertEquals(List.of("Rossi"), lastNames(service.search("ROSSI")));
        assertEquals(List.of("De Luca"), lastNames(service.search("  de lu  ")));
    }

    /** @brief TC-LS-05: l'e-mail ammette una corrispondenza parziale, senza distinzione di maiuscole e dopo la rimozione degli spazi */
    @Test
    public void testSearchByEmail()
    {
        assertEquals(List.of("Bianchi"), lastNames(service.search("a.bian")));
        assertEquals(List.of("Bianchi", "De Luca", "Rossi"), lastNames(service.search(" @UNISA  "))); 
    }

    /** @brief TC-LS-06: se nessun docente corrisponde alla ricerca la lista è vuota */
    @Test
    public void testSearchNoMatch()
    {
        assertTrue(service.search("text").isEmpty());
    }

    /** @brief TC-LS-07: il docente è registrato con i dati normalizzati e un identificativo generato */
    @Test
    public void testAdd() throws ValidationException, PersistenceException
    {
        Lecturer addedLecturer = service.add(new LecturerInput(" L.veRDI@UNISA.iT", " Luigi  ", " Verdi "));

        assertNotNull(addedLecturer.getId());
        assertEquals("l.verdi@unisa.it", addedLecturer.getEmail());
        assertEquals("Luigi", addedLecturer.getFirstName());
        assertEquals("Verdi", addedLecturer.getLastName());
        assertSame(addedLecturer, store.getArchive().findLecturer(addedLecturer.getId()));
        assertEquals(4, store.getArchive().getLecturers().size());
        assertSame(store.getArchive(), repository.saved);
        assertEquals(1, repository.saves);
    }

    /** @brief TC-LS-08: dati non validi o un'e-mail già in uso, anche con maiuscole diverse, sono rifiutati e l'archivio non è modificato */
    @Test
    public void testAddInvalid()
    {
        ValidationException invalidLecturer = assertThrows(ValidationException.class, () -> service.add(new LecturerInput("g.verdi@gmail.com", "Giuseppe", "Verdi")));
        ValidationException duplicateLecturer = assertThrows(ValidationException.class, () -> service.add(new LecturerInput("M.ROSSI@unisa.it", "Marco", "Rossi")));

        assertTrue(invalidLecturer.hasError(Field.EMAIL));
        assertTrue(duplicateLecturer.hasError(Field.EMAIL));
        assertEquals(3, store.getArchive().getLecturers().size());
        assertEquals(0, repository.saves);
    }

    /** @brief TC-LS-09: il docente è aggiornato mantenendo l'identificativo, quindi le prenotazioni restano valide */
    @Test
    public void testUpdate() throws ValidationException, PersistenceException
    {
        Lecturer updatedLecturer = service.update("lect1", new LecturerInput("mario.rossi@unisa.it", "Mario Luigi", "Rossi"));

        assertEquals("lect1", updatedLecturer.getId());
        assertEquals("mario.rossi@unisa.it", updatedLecturer.getEmail());
        assertEquals("Mario Luigi", updatedLecturer.getFirstName());
        assertEquals("Rossi", updatedLecturer.getLastName());
        assertEquals(3, store.getArchive().getLecturers().size());
        assertEquals(1, service.countActiveBookings("lect1"));
        assertEquals(1, repository.saves);
    }

     /** @brief TC-LS-10: un docente può mantenere la propria e-mail, anche scritta con maiuscole diverse */
    @Test
    public void testUpdateSameEmail() throws ValidationException, PersistenceException
    {
        Lecturer updateLecturer = service.update("lect1", new LecturerInput("M.Rossi@Unisa.it", "Marco", "Rossi"));

        assertEquals("m.rossi@unisa.it", updateLecturer.getEmail());
        assertEquals("Marco", updateLecturer.getFirstName());
    }

    /** @brief TC-LS-11: l'e-mail di un altro docente, anche con maiuscole diverse, è rifiutata */
    @Test
    public void testUpdateEmailInUse()
    {
        ValidationException exception = assertThrows(ValidationException.class, () -> service.update("lect1", new LecturerInput("A.Bianchi@Unisa.it", "Mario", "Rossi")));
        
        assertTrue(exception.hasError(Field.EMAIL));
        assertEquals("m.rossi@unisa.it", store.getArchive().findLecturer("lect1").getEmail());
        assertEquals(0, repository.saves);
    }

    /** @brief TC-LS-12: se il salvataggio fallisce il docente mantiene i dati precedenti */
    @Test
    public void testUpdateFailure()
    {
        repository.fail = true;

        assertThrows(PersistenceException.class, () -> service.update("lect1", new LecturerInput("mario.rossi@unisa.it", "Mario Luigi", "Rossi")));

        assertEquals("m.rossi@unisa.it", store.getArchive().findLecturer("lect1").getEmail());
        assertEquals("Mario", store.getArchive().findLecturer("lect1").getFirstName());
        assertNull(store.getLastSave());
    }

    /** @brief TC-LS-13: sono contate le prenotazioni in corso e programmate, non quelle concluse */
    @Test
    public void testCountActiveBookings()
    {
        assertEquals(1, service.countActiveBookings("lect1"));
        assertEquals(1, service.countActiveBookings("lect2"));
        assertEquals(0, service.countActiveBookings("lect3"));
    }

    /** @brief TC-LS-14: il docente è cancellato insieme alle sue prenotazioni concluse, le prenotazioni degli altri restano */
    @Test
    public void testDelete() throws ReferentialIntegrityException, PersistenceException
    {
        service.delete("lect3");

        assertNull(store.getArchive().findLecturer("lect3"));
        assertNull(store.getArchive().findBooking("book5"));
        assertEquals(2, store.getArchive().getLecturers().size());
        assertEquals(4, store.getArchive().getBookings().size());
        assertEquals(1, repository.saves);
        assertEquals(NOW, store.getLastSave());
    }

    /** @brief TC-LS-15: un docente con prenotazioni attive non è cancellato e ne è indicato il numero */
    @Test
    public void testDeleteWithActiveBookings()
    {
        ReferentialIntegrityException exception = assertThrows(ReferentialIntegrityException.class, () -> service.delete("lect1"));

        assertEquals(1, exception.getActiveBookings());
        assertNotNull(store.getArchive().findLecturer("lect1"));
        assertEquals(5, store.getArchive().getBookings().size());
        assertEquals(0, repository.saves);
    }

    /** @brief TC-LS-16: modificare o cancellare un docente inesistente è un errore di programmazione */
    @Test
    public void testUnknownId()
    {
        assertThrows(IllegalArgumentException.class, () -> service.update( "lect4", new LecturerInput("m.vecchione@unisa.it", "Michele", "Vecchione")));
        assertThrows(IllegalArgumentException.class, () -> service.delete("lect4"));
        assertEquals(0, repository.saves);
    }
}