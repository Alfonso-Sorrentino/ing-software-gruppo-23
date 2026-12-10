package it.unisa.diem.softeng.group23.service;

import it.unisa.diem.softeng.group23.exception.ConflictException;
import it.unisa.diem.softeng.group23.exception.ConflictKind;
import it.unisa.diem.softeng.group23.model.ActivityType;
import it.unisa.diem.softeng.group23.model.Booking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class ConflictCheckerTest
{
    private static final LocalDate DATE = LocalDate.of(2026, 12, 14);         
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 10, 10, 0);    

    private ConflictChecker checker;
    private Booking existing;

    @BeforeEach
    public void setup()
    {
        checker = new ConflictChecker();
        existing = booking("B1", "C1", "L1", 9, 11);
    }

    /** @brief Crea una prenotazione nel giorno di prova con la fascia indicata in ore intere */
    private Booking booking(String id, String classroomId, String lecturerId, int start, int end)
    {
        return new Booking(id, classroomId, lecturerId, ActivityType.LECTURE, "Prova", DATE, LocalTime.of(start, 0), LocalTime.of(end, 0));
    }


    /*------------------CHECK------------------*/


    /** @brief TC-CC-01: check lancia ConflictException di tipo CLASSROOM, con la prenotazione esistente, se l'aula è occupata in una fascia sovrapposta */
    @Test
    public void checkClassroomConflict()
    {
        Booking candidate = booking("B2", "C1", "L2", 10, 12);

        ConflictException e = assertThrows(ConflictException.class, () -> checker.check(candidate, List.of(existing), NOW));

        assertEquals(ConflictKind.CLASSROOM, e.getKind());
        assertEquals("B1", e.getExisting().getId());
    }

    /** @brief TC-CC-02: check lancia ConflictException di tipo LECTURER se il docente è impegnato in un'altra aula in una fascia sovrapposta */
    @Test
    public void checkLecturerConflict()
    {
        Booking candidate = booking("B2", "C2", "L1", 10, 12);

        ConflictException e = assertThrows(ConflictException.class, () -> checker.check(candidate, List.of(existing), NOW));

        assertEquals(ConflictKind.LECTURER, e.getKind());
    }

    /** @brief TC-CC-03: check non segnala conflitti se aula e docente sono diversi, anche con la stessa fascia */
    @Test
    public void checkNoConflict()
    {
        Booking candidate = booking("B2", "C2", "L2", 9, 11);

        assertDoesNotThrow(() -> checker.check(candidate, List.of(existing), NOW));
    }

    /** @brief TC-CC-04: check ignora le prenotazioni concluse, che non sono più attive */
    @Test
    public void checkIgnoresConcluded()
    {
        Booking candidate = booking("B2", "C1", "L1", 10, 12);
        LocalDateTime afterEnd = LocalDateTime.of(DATE, LocalTime.of(11, 30));

        assertDoesNotThrow(() -> checker.check(candidate, List.of(existing), afterEnd));
    }

    /** @brief TC-CC-05: check ignora le prenotazioni escluse, cioè quelle che il candidato sostituisce */
    @Test
    public void checkIgnoresExcluded()
    {
        Booking candidate = booking("B1", "C1", "L1", 10, 12);

        assertDoesNotThrow(() -> checker.check(candidate, List.of(existing), Set.of("B1"), NOW));
    }


    /*------------------IS FREE------------------*/


    /** @brief TC-CC-06: isFree considera solo l'aula: falso per l'aula occupata, vero per un'altra aula nella stessa fascia */
    @Test
    public void isFree()
    {
        assertFalse(checker.isFree("C1", DATE, LocalTime.of(10, 0), LocalTime.of(12, 0), List.of(existing), NOW));
        assertTrue(checker.isFree("C2", DATE, LocalTime.of(10, 0), LocalTime.of(12, 0), List.of(existing), NOW));
    }
}