package it.unisa.diem.softeng.group23.input;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import it.unisa.diem.softeng.group23.model.ActivityType;

import java.time.LocalDate;
import java.time.LocalTime;

public class BookingRequestTest 
{
    private static final LocalDate DATE = LocalDate.of(2026, 12, 15);
    private static final LocalTime START_TIME = LocalTime.of(9, 0);
    private static final LocalTime END_TIME = LocalTime.of(11, 0);

    /** @brief TC-BR-01: una richiesta è ricorrente solo se ha un termine della serie */
    @Test
    public void testIsRecurring()
    {
        BookingRequest singleBooking = new BookingRequest("class1", "lect1", ActivityType.LECTURE, "Ingegneria del Software", DATE, START_TIME, END_TIME);
        BookingRequest recurringBooking = new BookingRequest("class2", "lect2", ActivityType.LECTURE, "Programmazione a Oggetti", DATE, START_TIME, END_TIME, DATE.plusWeeks(4));

        assertFalse(singleBooking.isRecurring());
        assertNull(singleBooking.getSeriesEnd());

        assertTrue(recurringBooking.isRecurring());
    }
}