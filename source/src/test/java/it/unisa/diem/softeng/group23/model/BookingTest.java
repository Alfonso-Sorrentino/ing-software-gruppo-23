package it.unisa.diem.softeng.group23.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

public class BookingTest
{
    private Booking booking;

    @BeforeEach
    private void setup()
    {
        booking = new Booking(null, null, null, null, null, null, null, null);
    }
}