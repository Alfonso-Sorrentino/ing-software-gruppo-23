package it.unisa.diem.softeng.group23.validation;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import it.unisa.diem.softeng.group23.exception.Field;
import it.unisa.diem.softeng.group23.exception.ValidationException;
import it.unisa.diem.softeng.group23.input.BookingRequest;
import it.unisa.diem.softeng.group23.model.ActivityType;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;

public class BookingValidatorTest
{
    private static final ZoneId ZONE = ZoneId.of("Europe/Rome");
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 14);      // lunedì: "adesso" per il validatore
    private static final LocalTime NOW = LocalTime.of(10, 0);
    private static final LocalDate DATE = LocalDate.of(2026, 12, 15);       // martedì
    private static final LocalDate SATURDAY = LocalDate.of(2026, 12, 19);
    private static final LocalDate SUNDAY = LocalDate.of(2026, 12, 20);
    private static final LocalTime START_TIME = LocalTime.of(9, 0);
    private static final LocalTime END_TIME = LocalTime.of(11, 0);

    private BookingValidator validator;

    @BeforeEach
    public void setup()
    {
        Clock clock = Clock.fixed(LocalDateTime.of(TODAY, NOW).atZone(ZONE).toInstant(), ZONE);
        validator = new BookingValidator(clock);
    }


    /*------------------validateSlot------------------*/


    /** @brief TC-BV-01: il sabato è un giorno prenotabile. Una fascia dalle 08:00 alle 20:00 rispetta apertura e chiusura */
    @Test
    public void testValidateSlot1()
    {
        assertDoesNotThrow(() -> validator.validateSlot(SATURDAY, LocalTime.of(8, 0), LocalTime.of(20, 0)));
    }

    /** @brief TC-BV-02: la domenica non è prenotabile */
    @Test
    public void testValidateSlot2()
    {
        ValidationException e = assertThrows(ValidationException.class, () -> validator.validateSlot(SUNDAY, START_TIME, END_TIME));

        assertTrue(e.hasError(Field.DATE));
    }

    /** @brief TC-BV-03: un inizio alle 07:30 precede l'apertura */
    @Test
    public void testValidateSlot3()
    {
        ValidationException e = assertThrows(ValidationException.class, () -> validator.validateSlot(DATE, LocalTime.of(7, 30), END_TIME));

        assertTrue(e.hasError(Field.START_TIME));
    }

    /** @brief TC-BV-04: una fine alle 20:30 segue la chiusura */
    @Test
    public void testValidateSlot4()
    {
        ValidationException e = assertThrows(ValidationException.class, () -> validator.validateSlot(DATE, START_TIME, LocalTime.of(20, 30)));

        assertTrue(e.hasError(Field.END_TIME));
    }

    /** @brief TC-BV-05: orari non multipli di 30 minuti non sono ammessi */
    @Test
    public void testValidateSlot5()
    {
        ValidationException e = assertThrows(ValidationException.class, () -> validator.validateSlot(DATE, LocalTime.of(9, 15), LocalTime.of(10, 45)));

        assertTrue(e.hasError(Field.START_TIME));
        assertTrue(e.hasError(Field.END_TIME));
    }

    /** @brief TC-BV-06: la fine deve essere strettamente successiva all'inizio */
    @Test
    public void testValidateSlot6()
    {
        ValidationException equal = assertThrows(ValidationException.class, () -> validator.validateSlot(DATE, START_TIME, START_TIME));
        ValidationException before = assertThrows(ValidationException.class, () -> validator.validateSlot(DATE, END_TIME, START_TIME));

        assertTrue(equal.hasError(Field.END_TIME));
        assertTrue(before.hasError(Field.END_TIME));
    }

    /** @brief TC-BV-07: una fascia di oggi già iniziata (09:00, ora sono le 10:00) non è ammessa */
    @Test
    public void testValidateSlot7()
    {
        ValidationException e = assertThrows(ValidationException.class, () -> validator.validateSlot(TODAY, START_TIME, END_TIME));

        assertTrue(e.hasError(Field.START_TIME));
    }

    /** @brief TC-BV-08: una fascia che inizia esattamente adesso è ammessa */
    @Test
    public void testValidateSlot8()
    {
        assertDoesNotThrow(() -> validator.validateSlot(TODAY, NOW, LocalTime.of(11, 0)));
    }

    /** @brief TC-BV-09: data e orari mancanti sono segnalati sui rispettivi campi */
    @Test
    public void testValidateSlot9()
    {
        ValidationException e = assertThrows(ValidationException.class, () -> validator.validateSlot(null, null, null));

        assertTrue(e.hasError(Field.DATE));
        assertTrue(e.hasError(Field.START_TIME));
        assertTrue(e.hasError(Field.END_TIME));
    }


    /*------------------validate------------------*/


    /** @brief TC-BV-10: una richiesta valida è restituita con gli stessi dati e gli spazi iniziali e finali della denominazione sono rimossi */
    @Test
    public void testValidate1() throws ValidationException
    {
        BookingRequest request = new BookingRequest("class1", "lect1", ActivityType.LECTURE, "   Analisi I   ", DATE, START_TIME, END_TIME);

        BookingRequest result = validator.validate(request);

        assertEquals("class1", result.getClassroomId());
        assertEquals("lect1", result.getLecturerId());
        assertEquals(ActivityType.LECTURE, result.getType());
        assertEquals("Analisi I", result.getTitle());
        assertEquals(DATE, result.getDate());
        assertEquals(START_TIME, result.getStartTime());
        assertEquals(END_TIME, result.getEndTime());
        assertFalse(result.isRecurring());
    }


    /** @brief TC-BV-11: aula, docente, tipo e denominazione mancanti sono segnalati tutti insieme */
    @Test
    public void testValidate2()
    {
        BookingRequest request = new BookingRequest("", null, null, "   ", DATE, START_TIME, END_TIME);

        ValidationException e = assertThrows(ValidationException.class, () -> validator.validate(request));

        assertTrue(e.hasError(Field.CLASSROOM));
        assertTrue(e.hasError(Field.LECTURER));
        assertTrue(e.hasError(Field.TYPE));
        assertTrue(e.hasError(Field.TITLE));
    }

    /** @brief TC-BV-12: una denominazione di 100 caratteri è valida, una di 101 no */
    @Test
    public void testValidate3() throws ValidationException
    {
        BookingRequest max = new BookingRequest("class1", "lect1", ActivityType.LECTURE, "a".repeat(100), DATE, START_TIME, END_TIME);
        BookingRequest tooLong = new BookingRequest("class1", "lect1", ActivityType.LECTURE, "a".repeat(101), DATE, START_TIME, END_TIME);

        assertEquals(100, validator.validate(max).getTitle().length());

        ValidationException e = assertThrows(ValidationException.class, () -> validator.validate(tooLong));
        assertTrue(e.hasError(Field.TITLE));
    }

    /** @brief TC-BV-13: il termine della serie può coincidere con la data ma non precederla */
    @Test
    public void testValidate4() throws ValidationException
    {
        BookingRequest sameDay = new BookingRequest("class1", "lect1", ActivityType.LECTURE, "Analisi I", DATE, START_TIME, END_TIME, DATE);
        BookingRequest before = new BookingRequest("class1", "lect1", ActivityType.LECTURE, "Analisi I", DATE, START_TIME, END_TIME, DATE.minusDays(1));

        assertEquals(DATE, validator.validate(sameDay).getSeriesEnd());

        ValidationException e = assertThrows(ValidationException.class, () -> validator.validate(before));
        assertTrue(e.hasError(Field.SERIES_END));
    }

    /** @brief TC-BV-14: gli errori sulla fascia sono segnalati insieme a quelli degli altri campi */
    @Test
    public void testValidate5()
    {
        BookingRequest request = new BookingRequest("class1", "lect1", ActivityType.LECTURE, "", SUNDAY, START_TIME, END_TIME);

        ValidationException e = assertThrows(ValidationException.class, () -> validator.validate(request));

        assertTrue(e.hasError(Field.TITLE));
        assertTrue(e.hasError(Field.DATE));
    }
}