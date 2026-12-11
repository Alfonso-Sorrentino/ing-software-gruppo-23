package it.unisa.diem.softeng.group23.service;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import it.unisa.diem.softeng.group23.input.BookingRequest;
import it.unisa.diem.softeng.group23.model.ActivityType;
import it.unisa.diem.softeng.group23.model.Booking;

import java.util.List;
import java.util.ArrayList;
import java.util.Set;
import java.util.HashSet;
import java.time.LocalDate;
import java.time.LocalTime;

public class RecurrenceGeneratorTest
{
    private static final LocalDate DATE = LocalDate.of(2026, 12, 14);       // Giorno: Lunedì
    private static final LocalTime START_TIME = LocalTime.of(9, 0);
    private static final LocalTime END_TIME = LocalTime.of(11, 0);
    private static final String SERIES_ID = "series1";

    private RecurrenceGenerator generator;

    @BeforeEach
    public void setup()
    {
        generator = new RecurrenceGenerator();
    }

    /** @brief Restituisce le date delle prenotazioni, nell'ordine della lista */
    private List<LocalDate> dates(List<Booking> bookings)
    {
        List<LocalDate> dates = new ArrayList<>();
        for(Booking booking : bookings)
            dates.add(booking.getDate());

        return dates;
    }

    /** @brief Crea una richiesta ricorrente dal lunedì DATE fino alla data di termine indicata */
    private BookingRequest recurringRequest(LocalDate seriesEnd)
    {
        return new BookingRequest("class1", "lect1", ActivityType.LECTURE, "Lezione", DATE, START_TIME, END_TIME, seriesEnd);
    }

    /** @brief TC-RG-01: una richiesta non ricorrente produce una sola prenotazione, senza serie e con i dati della richiesta */
    @Test
    public void testGenerateSingle()
    {
        BookingRequest request = new BookingRequest("class1", "lect1", ActivityType.EXAM, "Ingegneria del Software", DATE, START_TIME, END_TIME);

        List<Booking> recurrences = generator.generate(request, null);
        assertEquals(1, recurrences.size());

        Booking booking = recurrences.get(0);
        assertNotNull(booking.getId());
        assertEquals("class1", booking.getClassroomId());
        assertEquals("lect1", booking.getLecturerId());
        assertEquals(ActivityType.EXAM, booking.getType());
        assertEquals("Ingegneria del Software", booking.getTitle());
        assertEquals(DATE, booking.getDate());
        assertEquals(START_TIME, booking.getStartTime());
        assertEquals(END_TIME, booking.getEndTime());
        assertNull(booking.getSeriesId());
        assertFalse(booking.isRecurring());
    }

    /** @brief TC-RG-02: le occorrenze sono settimanali, ordinate per data, includono la data di termine e superano il cambio d'anno */
    @Test
    public void testGenerateWeekly()
    {
        LocalDate seriesEnd = DATE.plusWeeks(4);
        List<Booking> bookings = generator.generate(recurringRequest(seriesEnd), SERIES_ID);

        assertEquals(List.of(DATE, DATE.plusWeeks(1), DATE.plusWeeks(2), DATE.plusWeeks(3), seriesEnd), dates(bookings));
    }

    /** @brief TC-RG-03: tutte le occorrenze hanno la stessa fascia oraria e lo stesso seriesId */
    @Test
    public void testGenerateSameSlotAndSeries()
    {
        List<Booking> bookings = generator.generate(recurringRequest(DATE.plusWeeks(4)), SERIES_ID);

        for(Booking booking : bookings)
        {
            assertEquals(START_TIME, booking.getStartTime());
            assertEquals(END_TIME, booking.getEndTime());
            assertEquals(SERIES_ID, booking.getSeriesId());
            assertTrue(booking.isRecurring());
        }
    }

    /** @brief TC-RG-04: ogni occorrenza riceve un identificativo diverso */
    @Test
    public void testGenerateUniqueIds()
    {
        List<Booking> bookings = generator.generate(recurringRequest(DATE.plusWeeks(4)), SERIES_ID);

        Set<String> allIds = new HashSet<>();
        for(Booking booking : bookings)
            allIds.add(booking.getId());

        assertEquals(bookings.size(), allIds.size());
    }

    /** @brief TC-RG-05: se la data di termine cade in un altro giorno della settimana l'ultima occorrenza è quella precedente */
    @Test
    public void testGenerateEndOnOtherWeekday()
    {
        LocalDate endDate = DATE.plusWeeks(3);
        LocalDate seriesEnd = endDate.plusDays(6);      // Giorno: Domenica

        List<Booking> bookings = generator.generate(recurringRequest(seriesEnd), SERIES_ID);
        assertEquals(List.of(DATE, DATE.plusWeeks(1), DATE.plusWeeks(2), endDate), dates(bookings));
    }

    /** @brief TC-RG-06: se la data di termine coincide con la data iniziale la serie ha una sola occorrenza */
    @Test
    public void testGenerateEndOnStartDate()
    {
        List<Booking> bookings = generator.generate(recurringRequest(DATE), SERIES_ID);
        assertEquals(1, bookings.size());
        assertEquals(List.of(DATE), dates(bookings));
        assertEquals(SERIES_ID, bookings.get(0).getSeriesId());
    }

    /** @brief TC-RG-07: una richiesta assente è un errore di programmazione */
    @Test
    public void testGenerateNull()
    {
        assertThrows(IllegalArgumentException.class, () -> generator.generate(null, SERIES_ID));
    }
}