package it.unisa.diem.softeng.group23.service;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import it.unisa.diem.softeng.group23.exception.Field;
import it.unisa.diem.softeng.group23.exception.PersistenceException;
import it.unisa.diem.softeng.group23.exception.ReferentialIntegrityException;
import it.unisa.diem.softeng.group23.exception.ValidationException;
import it.unisa.diem.softeng.group23.input.ClassroomInput;
import it.unisa.diem.softeng.group23.model.ActivityType;
import it.unisa.diem.softeng.group23.model.Archive;
import it.unisa.diem.softeng.group23.model.Booking;
import it.unisa.diem.softeng.group23.model.Classroom;
import it.unisa.diem.softeng.group23.persistence.ArchiveRepository;
import it.unisa.diem.softeng.group23.validation.ClassroomValidator;

import java.io.IOException;
import java.nio.file.Path;
import java.time.*;
import java.util.*;

public class ClassroomServiceTest
{
    private static final ZoneId ZONE = ZoneId.of("Europe/Rome");
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 14);      // lunedì: "adesso" per il servizio
    private static final LocalTime NOW = LocalTime.of(10, 0);

    private FakeRepository repository;
    private ArchiveStore store;
    private ClassroomService service;

    @BeforeEach
    public void setup()
    {
        Classroom p3 = new Classroom("c-1", "P3", "Aula P3", "Edificio E", 2, 120);
        Classroom lab = new Classroom("c-2", "LAB-1", "Laboratorio Informatico", "Edificio E", 1, 30);
        Classroom f1 = new Classroom("c-3", "F1", "Aula F1", "Edificio F", 0, 60);

        List<Booking> bookings = List.of(
            booking("b-1", "c-1", TODAY.minusDays(2), LocalTime.of(9, 0), LocalTime.of(11, 0)),    // P3: conclusa
            booking("b-2", "c-1", TODAY, LocalTime.of(8, 0), NOW),                                  // P3: conclusa esattamente adesso
            booking("b-3", "c-1", TODAY, NOW, LocalTime.of(12, 0)),                                 // P3: in corso, iniziata adesso
            booking("b-4", "c-1", TODAY.plusDays(1), LocalTime.of(9, 0), LocalTime.of(11, 0)),     // P3: programmata
            booking("b-5", "c-2", TODAY.minusDays(2), LocalTime.of(14, 0), LocalTime.of(16, 0)));  // LAB-1: conclusa

        Clock clock = Clock.fixed(LocalDateTime.of(TODAY, NOW).atZone(ZONE).toInstant(), ZONE);
        repository = new FakeRepository();
        store = new ArchiveStore(new Archive(List.of(p3, lab, f1), null, bookings), repository, clock);
        service = new ClassroomService(store, new ClassroomValidator(), clock);
    }

    /** @brief Crea una prenotazione di prova per l'aula indicata */
    private Booking booking(String id, String classroomId, LocalDate date, LocalTime start, LocalTime end)
    {
        return new Booking(id, classroomId, "l-1", ActivityType.LECTURE, "Analisi I", date, start, end);
    }

    /** @brief Restituisce i codici delle aule, nell'ordine della lista */
    private List<String> codes(List<Classroom> classrooms)
    {
        List<String> codes = new ArrayList<>();
        for(Classroom c : classrooms)
            codes.add(c.getCode());

        return codes;
    }


    /*------------------getAll------------------*/


    /** @brief TC-CS-01: getAll restituisce tutte le aule ordinate per codice */
    @Test
    public void testGetAll()
    {
        assertEquals(List.of("F1", "LAB-1", "P3"), codes(service.getAll()));
    }


    /*------------------search------------------*/


    /** @brief TC-CS-02: i criteri null o vuoti non sono applicati */
    @Test
    public void testSearch1() throws ValidationException
    {
        assertEquals(List.of("F1", "LAB-1", "P3"), codes(service.search(null, null, null)));
        assertEquals(List.of("F1", "LAB-1", "P3"), codes(service.search("", "   ", null)));
    }

    /** @brief TC-CS-03: nome e codice ammettono una corrispondenza parziale senza distinzione di maiuscole */
    @Test
    public void testSearch2() throws ValidationException
    {
        assertEquals(List.of("F1", "P3"), codes(service.search("AULA", null, null)));
        assertEquals(List.of("LAB-1"), codes(service.search(null, "lab", null)));
    }

    /** @brief TC-CS-04: sono restituite le aule con capienza maggiore o uguale alla minima */
    @Test
    public void testSearch3() throws ValidationException
    {
        assertEquals(List.of("F1", "P3"), codes(service.search(null, null, 60)));
        assertEquals(List.of("P3"), codes(service.search(null, null, 61)));
        assertEquals(List.of("F1", "LAB-1", "P3"), codes(service.search(null, null, 1)));
    }

    /** @brief TC-CS-05: i criteri sono combinati e, se nessuna aula li rispetta, la lista è vuota */
    @Test
    public void testSearch4() throws ValidationException
    {
        assertEquals(List.of("P3"), codes(service.search("aula", "p", 100)));
        assertTrue(service.search("aula", "lab", null).isEmpty());
    }

    /** @brief TC-CS-06: una capienza minima inferiore a 1 è segnalata e la ricerca non è eseguita */
    @Test
    public void testSearch5()
    {
        ValidationException e = assertThrows(ValidationException.class, () -> service.search(null, null, 0));

        assertTrue(e.hasError(Field.CAPACITY));
    }


    /*------------------add------------------*/


    /** @brief TC-CS-07: l'aula è registrata con i dati normalizzati e un identificativo generato */
    @Test
    public void testAdd1() throws ValidationException, PersistenceException
    {
        Classroom added = service.add(new ClassroomInput(" aa-1 ", " Aula A1 ", " Edificio A ", " 1 ", " 80 "));

        assertNotNull(added.getId());
        assertEquals("AA-1", added.getCode());
        assertEquals("Aula A1", added.getName());
        assertEquals("Edificio A", added.getBuilding());
        assertEquals(1, added.getFloor());
        assertEquals(80, added.getCapacity());
        assertSame(added, store.getArchive().findClassroom(added.getId()));
        assertEquals(4, store.getArchive().getClassrooms().size());
        assertEquals(1, repository.saves);
    }

    /** @brief TC-CS-08: dati non validi o un codice già in uso, anche con maiuscole diverse, sono rifiutati e l'archivio non è modificato */
    @Test
    public void testAdd2()
    {
        ValidationException invalid = assertThrows(ValidationException.class,
                () -> service.add(new ClassroomInput("AA-1", "Aula A1", "Edificio A", "1", "0")));
        ValidationException duplicate = assertThrows(ValidationException.class,
                () -> service.add(new ClassroomInput("p3", "Aula A1", "Edificio A", "1", "80")));

        assertTrue(invalid.hasError(Field.CAPACITY));
        assertTrue(duplicate.hasError(Field.CODE));
        assertEquals(3, store.getArchive().getClassrooms().size());
        assertEquals(0, repository.saves);
    }


    /*------------------update------------------*/


    /** @brief TC-CS-09: l'aula è aggiornata mantenendo l'identificativo, quindi le prenotazioni restano valide */
    @Test
    public void testUpdate1() throws ValidationException, PersistenceException
    {
        Classroom updated = service.update("c-1", new ClassroomInput("p3-b", "Aula P3 bis", "Edificio E2", "3", "150"));

        assertEquals("c-1", updated.getId());
        assertEquals("P3-B", updated.getCode());
        assertEquals("Aula P3 bis", updated.getName());
        assertEquals("Edificio E2", updated.getBuilding());
        assertEquals(3, updated.getFloor());
        assertEquals(150, updated.getCapacity());
        assertEquals(3, store.getArchive().getClassrooms().size());
        assertEquals(2, service.countActiveBookings("c-1"));
        assertEquals(1, repository.saves);
    }

    /** @brief TC-CS-10: un'aula può mantenere il proprio codice */
    @Test
    public void testUpdate2() throws ValidationException, PersistenceException
    {
        Classroom updated = service.update("c-1", new ClassroomInput("p3", "Aula P3 bis", "Edificio E", "2", "120"));

        assertEquals("P3", updated.getCode());
        assertEquals("Aula P3 bis", updated.getName());
    }

    /** @brief TC-CS-11: il codice di un'altra aula, anche con maiuscole diverse, è rifiutato */
    @Test
    public void testUpdate3()
    {
        ValidationException e = assertThrows(ValidationException.class,
                () -> service.update("c-1", new ClassroomInput("f1", "Aula P3", "Edificio E", "2", "120")));

        assertTrue(e.hasError(Field.CODE));
        assertEquals("P3", store.getArchive().findClassroom("c-1").getCode());
        assertEquals(0, repository.saves);
    }

    /** @brief TC-CS-12: se il salvataggio fallisce l'aula mantiene i dati precedenti */
    @Test
    public void testUpdate4()
    {
        repository.failing = true;

        assertThrows(PersistenceException.class,
                () -> service.update("c-1", new ClassroomInput("P3-B", "Aula P3 bis", "Edificio E2", "3", "150")));

        assertEquals("P3", store.getArchive().findClassroom("c-1").getCode());
        assertEquals("Aula P3", store.getArchive().findClassroom("c-1").getName());
    }


    /*------------------countActiveBookings------------------*/


    /** @brief TC-CS-13: sono contate le prenotazioni in corso e programmate, non quelle concluse */
    @Test
    public void testCountActiveBookings()
    {
        assertEquals(2, service.countActiveBookings("c-1"));
        assertEquals(0, service.countActiveBookings("c-2"));
        assertEquals(0, service.countActiveBookings("c-3"));
    }


    /*------------------delete------------------*/


    /** @brief TC-CS-14: l'aula è cancellata insieme alle sue prenotazioni concluse, le prenotazioni delle altre restano */
    @Test
    public void testDelete1() throws ReferentialIntegrityException, PersistenceException
    {
        service.delete("c-2");

        assertNull(store.getArchive().findClassroom("c-2"));
        assertNull(store.getArchive().findBooking("b-5"));
        assertEquals(2, store.getArchive().getClassrooms().size());
        assertEquals(4, store.getArchive().getBookings().size());
        assertEquals(1, repository.saves);
    }

    /** @brief TC-CS-15: un'aula con prenotazioni attive non è cancellata e ne è indicato il numero */
    @Test
    public void testDelete2()
    {
        ReferentialIntegrityException e = assertThrows(ReferentialIntegrityException.class, () -> service.delete("c-1"));

        assertEquals(2, e.getActiveBookings());
        assertNotNull(store.getArchive().findClassroom("c-1"));
        assertEquals(5, store.getArchive().getBookings().size());
        assertEquals(0, repository.saves);
    }


    /*------------------REPOSITORY DI PROVA------------------*/


    /** @brief Repository in memoria: conta i salvataggi e, se richiesto, simula un errore di scrittura */
    private static class FakeRepository implements ArchiveRepository
    {
        private int saves = 0;
        private boolean failing = false;

        @Override
        public Archive load()
        {
            return new Archive();
        }

        @Override
        public void save(Archive archive) throws PersistenceException
        {
            if(failing)
                throw new PersistenceException("Scrittura non riuscita", new IOException("Disco pieno"));

            saves++;
        }

        @Override
        public Path getLocation()
        {
            return null;
        }
    }
}