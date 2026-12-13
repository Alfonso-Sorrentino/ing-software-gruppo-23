package it.unisa.diem.softeng.group23.service;

import it.unisa.diem.softeng.group23.exception.BookingStartedException;
import it.unisa.diem.softeng.group23.exception.ConflictException;
import it.unisa.diem.softeng.group23.exception.PersistenceException;
import it.unisa.diem.softeng.group23.exception.ValidationException;
import it.unisa.diem.softeng.group23.input.BookingRequest;
import it.unisa.diem.softeng.group23.model.ActivityType;
import it.unisa.diem.softeng.group23.model.Archive;
import it.unisa.diem.softeng.group23.model.Booking;
import it.unisa.diem.softeng.group23.model.Classroom;
import it.unisa.diem.softeng.group23.model.Lecturer;
import it.unisa.diem.softeng.group23.persistence.ArchiveRepository;
import it.unisa.diem.softeng.group23.validation.BookingValidator;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.time.Clock;
import java.time.ZoneId;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.nio.file.Path;

public class BookingServiceTest
{
    private static final ZoneId ZONE = ZoneId.systemDefault();
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 10, 10, 0);    // giovedì
    private static final LocalDate DATE = LocalDate.of(2026, 12, 14);                   // lunedì successivo
    private static final LocalDate SERIES_END = DATE.plusWeeks(3);                      // 4 occorrenze: 14/12, 21/12, 28/12, 04/01

    private ArchiveStore store;
    private BookingService service;
    private BookingRequest request;             ///< Prenotazione singola valida: C1, L1, lunedì 09:00–11:00
    private BookingRequest recurringRequest;    ///< Serie valida: C1, L1, ogni lunedì 09:00–11:00 per 4 settimane

    /** @brief Repository finto: non legge né scrive alcun file */
    private static class FakeRepository implements ArchiveRepository
    {
        @Override
        public Archive load()
        {
            return new Archive();
        }

        @Override
        public void save(Archive archive)
        {
        }

        @Override
        public Path getLocation()
        {
            return Path.of("test-archive.json");
        }
    }

    @BeforeEach
    public void setup()
    {
        Clock clock = Clock.fixed(NOW.atZone(ZONE).toInstant(), ZONE);

        Classroom classroom = new Classroom("C1", "A01", "Aula Uno", "Edificio E", 0, 50);
        Classroom otherClassroom = new Classroom("C2", "A02", "Aula Due", "Edificio E", 0, 50);
        Lecturer lecturer = new Lecturer("L1", "m.rossi@unisa.it", "Mario", "Rossi");
        Lecturer otherLecturer = new Lecturer("L2", "l.bianchi@unisa.it", "Luca", "Bianchi");

        Archive archive = new Archive(List.of(classroom, otherClassroom), List.of(lecturer, otherLecturer), List.of());
        store = new ArchiveStore(archive, new FakeRepository(), clock);

        service = new BookingService(store, new BookingValidator(clock), new ConflictChecker(), new RecurrenceGenerator(), clock);

        request = new BookingRequest("C1", "L1", ActivityType.LECTURE, "Analisi I", DATE, LocalTime.of(9, 0), LocalTime.of(11, 0));
        recurringRequest = new BookingRequest("C1", "L1", ActivityType.LECTURE, "Analisi I", DATE, LocalTime.of(9, 0), LocalTime.of(11, 0), SERIES_END);
    }


    /*------------------HELPER------------------*/


    /** @brief Inserisce nell'archivio una prenotazione già iniziata rispetto al clock: oggi 09:00–11:00, sono le 10:00 */
    private void insertStarted() throws PersistenceException
    {
        Booking started = new Booking("S1", "C2", "L2", ActivityType.LECTURE, "In corso", NOW.toLocalDate(), LocalTime.of(9, 0), LocalTime.of(11, 0));
        store.commit(archive -> archive.getBookings().add(started));
    }

    /** @brief Cerca nell'archivio la prenotazione con l'id indicato */
    private Booking find(String id)
    {
        return store.getArchive().getBookings().stream().filter(b -> b.getId().equals(id)).findFirst().orElse(null);
    }

    /** @brief Richiesta per la modifica delle successive: stessa serie spostata alle 14:00–16:00 */
    private BookingRequest followingRequest(LocalDate from)
    {
        return new BookingRequest("C1", "L1", ActivityType.LECTURE, "Analisi I", from, LocalTime.of(14, 0), LocalTime.of(16, 0), SERIES_END);
    }

    /** @brief Inserisce tre prenotazioni con aule e docenti diversi: B1 (C1, L1), B2 (C1, L2), B3 (C2, L1) */
    private void insertForFilter() throws PersistenceException
    {
        Booking first = new Booking("B1", "C1", "L1", ActivityType.LECTURE, "Analisi I", DATE, LocalTime.of(9, 0), LocalTime.of(11, 0));
        Booking second = new Booking("B2", "C1", "L2", ActivityType.EXAM, "Fisica", DATE.plusDays(1), LocalTime.of(9, 0), LocalTime.of(11, 0));
        Booking third = new Booking("B3", "C2", "L1", ActivityType.SEMINAR, "Seminario", DATE.plusDays(2), LocalTime.of(9, 0), LocalTime.of(11, 0));

        store.commit(archive -> archive.getBookings().addAll(List.of(first, second, third)));
    }

    /** @brief Restituisce gli identificativi delle prenotazioni, nell'ordine della lista */
    private List<String> ids(List<Booking> bookings)
    {
        return bookings.stream().map(Booking::getId).toList();
    }


    /*------------------ADD SINGLE------------------*/


    /** @brief TC-BS-01: addSingle registra una prenotazione valida, con id generato e senza serie, e la salva nell'archivio */
    @Test
    public void addSingleValid() throws Exception
    {
        Booking booking = service.addSingle(request);

        assertNotNull(booking.getId());
        assertFalse(booking.isRecurring());
        assertEquals("C1", booking.getClassroomId());
        assertEquals("L1", booking.getLecturerId());
        assertEquals(DATE, booking.getDate());
        assertEquals(LocalTime.of(9, 0), booking.getStartTime());
        assertEquals(LocalTime.of(11, 0), booking.getEndTime());
        assertNotNull(find(booking.getId()));
    }

    /** @brief TC-BS-02: addSingle lancia ValidationException se i dati non rispettano i vincoli e non modifica l'archivio */
    @Test
    public void addSingleInvalid()
    {
        BookingRequest invalid = new BookingRequest("C1", "L1", ActivityType.LECTURE, "Analisi I", DATE, LocalTime.of(11, 0), LocalTime.of(9, 0));

        assertThrows(ValidationException.class, () -> service.addSingle(invalid));
        assertTrue(store.getArchive().getBookings().isEmpty());
    }

    /** @brief TC-BS-03: addSingle lancia ConflictException se l'aula è occupata in una fascia sovrapposta e non modifica l'archivio */
    @Test
    public void addSingleConflict() throws Exception
    {
        service.addSingle(request);
        BookingRequest overlap = new BookingRequest("C1", "L2", ActivityType.EXAM, "Fisica", DATE, LocalTime.of(10, 0), LocalTime.of(12, 0));

        assertThrows(ConflictException.class, () -> service.addSingle(overlap));
        assertEquals(1, store.getArchive().getBookings().size());
    }


    /*------------------ADD RECURRING------------------*/


    /** @brief TC-BS-04: addRecurring genera un'occorrenza a settimana fino alla data di fine inclusa, tutte con lo stesso seriesId */
    @Test
    public void addRecurringValid() throws Exception
    {
        List<Booking> series = service.addRecurring(recurringRequest);

        assertEquals(4, series.size());
        String seriesId = series.get(0).getSeriesId();
        assertNotNull(seriesId);

        for(int i = 0; i < series.size(); i++)
        {
            assertEquals(DATE.plusWeeks(i), series.get(i).getDate());
            assertEquals(seriesId, series.get(i).getSeriesId());
        }

        assertEquals(4, store.getArchive().getBookings().size());
    }

    /** @brief TC-BS-05: addRecurring lancia ConflictException se una sola occorrenza è in conflitto e non registra nessuna occorrenza */
    @Test
    public void addRecurringConflict() throws Exception
    {
        service.addSingle(new BookingRequest("C1", "L2", ActivityType.EXAM, "Fisica", DATE.plusWeeks(2), LocalTime.of(10, 0), LocalTime.of(12, 0)));

        assertThrows(ConflictException.class, () -> service.addRecurring(recurringRequest));
        assertEquals(1, store.getArchive().getBookings().size());
    }


    /*------------------UPDATE------------------*/


    /** @brief TC-BS-06: update sostituisce un'occorrenza con i nuovi dati mantenendo lo stesso id e lo stesso seriesId */
    @Test
    public void updateValid() throws Exception
    {
        Booking original = service.addRecurring(recurringRequest).get(1);
        BookingRequest changed = new BookingRequest("C2", "L1", ActivityType.EXAM, "Esame Analisi I", original.getDate(), LocalTime.of(14, 0), LocalTime.of(16, 0));

        Booking updated = service.update(original.getId(), changed);

        assertEquals(original.getId(), updated.getId());
        assertEquals(original.getSeriesId(), updated.getSeriesId());
        assertEquals("C2", find(original.getId()).getClassroomId());
        assertEquals(LocalTime.of(14, 0), find(original.getId()).getStartTime());
        assertEquals(4, store.getArchive().getBookings().size());
    }

    /** @brief TC-BS-07: update non segnala un conflitto della prenotazione con sé stessa quando la nuova fascia si sovrappone alla vecchia */
    @Test
    public void updateNoSelfConflict() throws Exception
    {
        Booking original = service.addSingle(request);
        BookingRequest shifted = new BookingRequest("C1", "L1", ActivityType.LECTURE, "Analisi I", DATE, LocalTime.of(10, 0), LocalTime.of(12, 0));

        assertDoesNotThrow(() -> service.update(original.getId(), shifted));
        assertEquals(LocalTime.of(10, 0), find(original.getId()).getStartTime());
    }

    /** @brief TC-BS-08: update lancia BookingStartedException se la prenotazione è già iniziata */
    @Test
    public void updateStarted() throws Exception
    {
        insertStarted();

        assertThrows(BookingStartedException.class, () -> service.update("S1", request));
    }


    /*------------------PREVIEW FOLLOWING------------------*/


    /** @brief TC-BS-09: previewFollowing restituisce le nuove occorrenze senza modificare l'archivio */
    @Test
    public void previewFollowingValid() throws Exception
    {
        Booking second = service.addRecurring(recurringRequest).get(1);

        List<Booking> preview = service.previewFollowing(second.getId(), followingRequest(second.getDate()));

        assertEquals(3, preview.size());
        preview.forEach(b -> assertEquals(LocalTime.of(14, 0), b.getStartTime()));
        store.getArchive().getBookings().forEach(b -> assertEquals(LocalTime.of(9, 0), b.getStartTime()));
    }


    /*------------------UPDATE FOLLOWING------------------*/


    /** @brief TC-BS-10: updateFollowing sostituisce l'occorrenza selezionata e le successive, lascia invariate le precedenti e mantiene il seriesId */
    @Test
    public void updateFollowingValid() throws Exception
    {
        List<Booking> series = service.addRecurring(recurringRequest);
        Booking first = series.get(0);
        Booking second = series.get(1);

        List<Booking> updated = service.updateFollowing(second.getId(), followingRequest(second.getDate()));

        assertEquals(3, updated.size());
        updated.forEach(b -> {
            assertEquals(LocalTime.of(14, 0), b.getStartTime());
            assertEquals(first.getSeriesId(), b.getSeriesId());
        });
        assertEquals(LocalTime.of(9, 0), find(first.getId()).getStartTime());
        assertEquals(4, store.getArchive().getBookings().size());
    }

    /** @brief TC-BS-11: updateFollowing lancia ConflictException se una nuova occorrenza è in conflitto e non modifica l'archivio */
    @Test
    public void updateFollowingConflict() throws Exception
    {
        Booking second = service.addRecurring(recurringRequest).get(1);
        service.addSingle(new BookingRequest("C1", "L2", ActivityType.EXAM, "Fisica", DATE.plusWeeks(2), LocalTime.of(14, 0), LocalTime.of(15, 0)));

        assertThrows(ConflictException.class, () -> service.updateFollowing(second.getId(), followingRequest(second.getDate())));
        assertEquals(5, store.getArchive().getBookings().size());
        assertEquals(LocalTime.of(9, 0), find(second.getId()).getStartTime());
    }


    /*------------------DELETE------------------*/


    /** @brief TC-BS-12: delete cancella solo l'occorrenza selezionata e lascia le altre della serie */
    @Test
    public void deleteOccurrence() throws Exception
    {
        Booking second = service.addRecurring(recurringRequest).get(1);

        service.delete(second.getId());

        assertNull(find(second.getId()));
        assertEquals(3, store.getArchive().getBookings().size());
    }

    /** @brief TC-BS-13: delete lancia BookingStartedException se la prenotazione è già iniziata e non la cancella */
    @Test
    public void deleteStarted() throws Exception
    {
        insertStarted();

        assertThrows(BookingStartedException.class, () -> service.delete("S1"));
        assertNotNull(find("S1"));
    }


    /*------------------COUNT / DELETE FOLLOWING------------------*/


    /** @brief TC-BS-14: countFollowing conta l'occorrenza selezionata e le successive della serie */
    @Test
    public void countFollowingSeries() throws Exception
    {
        Booking second = service.addRecurring(recurringRequest).get(1);

        assertEquals(3, service.countFollowing(second.getId()));
    }

    /** @brief TC-BS-15: deleteFollowing cancella l'occorrenza selezionata e le successive, lascia le precedenti e restituisce il numero di cancellate */
    @Test
    public void deleteFollowingSeries() throws Exception
    {
        List<Booking> series = service.addRecurring(recurringRequest);

        assertEquals(3, service.deleteFollowing(series.get(1).getId()));
        assertEquals(1, store.getArchive().getBookings().size());
        assertNotNull(find(series.get(0).getId()));
    }


    /*------------------FIND AVAILABLE / GET ALL------------------*/


    /** @brief TC-BS-16: findAvailableClassrooms esclude le aule occupate e restituisce le libere ordinate per codice */
    @Test
    public void findAvailableClassrooms() throws Exception
    {
        store.commit(archive -> archive.getClassrooms().add(new Classroom("C0", "A00", "Aula Zero", "Edificio E", 0, 30)));
        service.addSingle(request);

        List<Classroom> free = service.findAvailableClassrooms(DATE, LocalTime.of(10, 0), LocalTime.of(12, 0));

        assertEquals(List.of("A00", "A02"), free.stream().map(Classroom::getCode).toList());
    }


    /*------------------FILTER------------------*/


    /** @brief TC-BS-17: filter senza filtri restituisce tutte le prenotazioni ordinate per data */
    @Test
    public void filterWithoutFilters() throws Exception
    {
        insertForFilter();
        assertEquals(List.of("B1", "B2", "B3"), ids(service.filter(null, null)));
    }

    /** @brief TC-BS-18: filter con un solo filtro restituisce le prenotazioni dell'aula o del docente indicati */
    @Test
    public void filterSingle() throws Exception
    {
        insertForFilter();
        assertEquals(List.of("B1", "B2"), ids(service.filter("C1", null)));
        assertEquals(List.of("B1", "B3"), ids(service.filter(null, "L1")));
    }

    /** @brief TC-BS-19: filter con entrambi i filtri restituisce solo le prenotazioni dell'aula tenute dal docente, vuota se non ce ne sono */
    @Test
    public void filterCombined() throws Exception
    {
        insertForFilter();
        assertEquals(List.of("B1"), ids(service.filter("C1", "L1")));
        assertTrue(service.filter("C2", "L2").isEmpty());
    }

    /** @brief TC-BS-20: getBetween restituisce le prenotazioni del periodo, estremi inclusi, ordinate per data */
    @Test
    public void getBetweenPeriod() throws Exception
    {
        insertForFilter();

        assertEquals(List.of("B2", "B3"), ids(service.getBetween(DATE.plusDays(1), DATE.plusDays(2))));
        assertEquals(List.of("B1"), ids(service.getBetween(DATE, DATE)));
        assertTrue(service.getBetween(DATE.plusDays(3), DATE.plusDays(9)).isEmpty());
    }
}