package it.unisa.diem.softeng.group23.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

public class BookingTest
{
    private static final LocalDate DATE = LocalDate.of(2026, 12, 15);;
    private static final LocalTime START_TIME = LocalTime.of(9,0);
    private static final LocalTime END_TIME = LocalTime.of(11, 0);

    private Booking booking;

    @BeforeEach
    public void setup()
    {
        booking = new Booking("book01", "class01", "lect01", ActivityType.LECTURE, "Ingegneria del Software", DATE, START_TIME, END_TIME);
    }

    /** @brief TC-BK-01: data e ora di inizio combinano la data con l'ora di inizio */
    @Test
    public void testGetStartDateTime()
    {
        assertEquals(LocalDateTime.of(DATE, START_TIME), booking.getStartDateTime());
    }

    /** @brief TC-BK-02: data e ora di fine combinano la data con l'ora di fine */
    @Test
    public void testGetEndDateTime()
    {
        assertEquals(LocalDateTime.of(DATE, END_TIME), booking.getEndDateTime());
    }

    /** @brief TC-BK-03: la prenotazione non è conclusa prima dell'ora di fine ed è conclusa dall'ora di fine in poi */
    @Test
    public void testIsConcluded()
    {
        assertFalse(booking.isConcluded(LocalDateTime.of(DATE, LocalTime.of(10, 59))));
        assertTrue(booking.isConcluded(LocalDateTime.of(DATE, END_TIME)));
    }

    /** @brief TC-BK-04: la prenotazione non è iniziata prima dell'ora di inizio ed è iniziata dall'ora di inizio in poi */
    @Test
    public void testHasStarted()
    {
        assertFalse(booking.hasStarted(LocalDateTime.of(DATE, LocalTime.of(8,59))));
        assertTrue(booking.hasStarted(LocalDateTime.of(DATE, START_TIME)));
    }

    /** @brief TC-BK-05: si sovrappongono solo fasce dello stesso giorno che si intersecano, non quelle adiacenti */
    @Test
    public void testOverlaps()
    {
        assertTrue(booking.overlaps(DATE, LocalTime.of(10, 0), LocalTime.of(12, 0)));
        assertFalse(booking.overlaps(DATE, LocalTime.of(8, 0), START_TIME));
        assertFalse(booking.overlaps(DATE, END_TIME, LocalTime.of(12, 0)));
        assertFalse(booking.overlaps(DATE.plusDays(1), START_TIME, END_TIME));
    }

    /** @brief TC-BK-06: una prenotazione è ricorrente solo se ha un identificativo di serie */
    @Test
    public void testIsRecurring()
    {
        Booking otherBooking = new Booking("book02", "class02", "lect02", ActivityType.SEMINAR, "Intelligenza Artificiale", DATE, START_TIME, END_TIME, "series1");

        assertFalse(booking.isRecurring());
        assertTrue(otherBooking.isRecurring());
    }

    /** @brief TC-BK-07: le prenotazioni si ordinano per data, poi per ora di inizio, poi per identificativo */
    @Test
    public void testCompareTo()
    {
        Booking previousDate = new Booking("book3", "class3", "lect3", ActivityType.LECTURE, "OOP", DATE.minusDays(1), START_TIME.plusHours(2), END_TIME.plusHours(2));
        Booking previousTime = new Booking("book4", "class4", "lect4", ActivityType.LECTURE, "OOP", DATE, START_TIME.minusHours(1), END_TIME);

        Booking sameStart = new Booking("book5", "class5", "lect5", ActivityType.LECTURE, "OOP", DATE, START_TIME, END_TIME);

        Booking nextDate = new Booking("book6", "class6", "lect6", ActivityType.LECTURE, "OOP", DATE.plusDays(1), START_TIME.minusHours(1), END_TIME.minusHours(1));
        Booking nextTime = new Booking("book7", "class7", "lect7", ActivityType.LECTURE, "OOP", DATE, START_TIME.plusHours(1), END_TIME.plusHours(1));

        assertTrue(booking.compareTo(previousDate) > 0);
        assertTrue(booking.compareTo(previousTime) > 0);

        assertTrue(booking.compareTo(sameStart) < 0);
        assertFalse(booking.compareTo(booking) == 0);

        assertTrue(booking.compareTo(nextDate) < 0);
        assertTrue(booking.compareTo(nextTime) < 0);
    }
}