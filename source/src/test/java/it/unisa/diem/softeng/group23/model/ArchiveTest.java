package it.unisa.diem.softeng.group23.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class ArchiveTest
{
    private Classroom p3;
    private Lecturer rossi;
    private Booking analisi;
    private Archive archive;

    @BeforeEach
    public void setup()
    {
        p3 = new Classroom("c-1", "P3", "Aula P3", "Edificio E", 2, 120);
        rossi = new Lecturer("l-1", "m.rossi@unisa.it", "Mario", "Rossi");
        analisi = new Booking("b-1", "c-1", "l-1", ActivityType.LECTURE, "Analisi I",
                              LocalDate.of(2026, 12, 10), LocalTime.of(9, 0), LocalTime.of(11, 0));

        archive = new Archive(new ArrayList<>(List.of(p3)), new ArrayList<>(List.of(rossi)), new ArrayList<>(List.of(analisi)));
    }


    /*------------------COSTRUTTORI------------------*/


    /** @brief TC-AR-01: il costruttore di default crea un archivio con liste vuote */
    @Test
    public void archive1()
    {
        Archive empty = new Archive();

        assertTrue(empty.getClassrooms().isEmpty());
        assertTrue(empty.getLecturers().isEmpty());
        assertTrue(empty.getBookings().isEmpty());
    }

    /** @brief TC-AR-02: con parametri null il costruttore crea liste vuote */
    @Test
    public void archive2()
    {
        Archive empty = new Archive(null, null, null);

        assertTrue(empty.getClassrooms().isEmpty());
        assertTrue(empty.getLecturers().isEmpty());
        assertTrue(empty.getBookings().isEmpty());
    }

    /** @brief TC-AR-03: le modifiche alle liste passate al costruttore non influiscono sull'archivio */
    @Test
    public void archive3()
    {
        List<Classroom> classrooms = new ArrayList<>(List.of(p3));
        Archive other = new Archive(classrooms, null, null);

        classrooms.add(new Classroom("c-2", "F1", "Aula F1", "Edificio F", 0, 60));

        assertEquals(1, other.getClassrooms().size());
    }


    /*------------------RICERCA PER IDENTIFICATIVO------------------*/


    /** @brief TC-AR-04: findClassroom restituisce l'aula con l'identificativo indicato */
    @Test
    public void findClassroom1()
    {
        assertSame(p3, archive.findClassroom("c-1"));
    }

    /** @brief TC-AR-05: findClassroom restituisce null se nessuna aula ha l'identificativo indicato */
    @Test
    public void findClassroom2()
    {
        assertNull(archive.findClassroom("c-99"));
    }

    /** @brief TC-AR-06: findLecturer restituisce il docente con l'identificativo indicato */
    @Test
    public void findLecturer1()
    {
        assertSame(rossi, archive.findLecturer("l-1"));
    }

    /** @brief TC-AR-07: findLecturer restituisce null se nessun docente ha l'identificativo indicato */
    @Test
    public void findLecturer2()
    {
        assertNull(archive.findLecturer("l-99"));
    }

    /** @brief TC-AR-08: findBooking restituisce la prenotazione con l'identificativo indicato */
    @Test
    public void findBooking1()
    {
        assertSame(analisi, archive.findBooking("b-1"));
    }

    /** @brief TC-AR-09: findBooking restituisce null se nessuna prenotazione ha l'identificativo indicato */
    @Test
    public void findBooking2()
    {
        assertNull(archive.findBooking("b-99"));
    }


    /*------------------COPIA------------------*/


    /** @brief TC-AR-10: copy restituisce un nuovo archivio con gli stessi dati */
    @Test
    public void copy1()
    {
        Archive copy = archive.copy();

        assertNotSame(archive, copy);
        assertEquals(1, copy.getClassrooms().size());
        assertEquals(1, copy.getLecturers().size());
        assertEquals(1, copy.getBookings().size());
        assertEquals("P3", copy.findClassroom("c-1").getCode());
        assertEquals("Rossi", copy.findLecturer("l-1").getLastName());
        assertEquals("Analisi I", copy.findBooking("b-1").getTitle());
    }

    /** @brief TC-AR-11: aggiungere o rimuovere elementi nell'originale non modifica la copia */
    @Test
    public void copy2()
    {
        Archive copy = archive.copy();

        archive.getClassrooms().add(new Classroom("c-2", "F1", "Aula F1", "Edificio F", 0, 60));
        archive.getLecturers().clear();
        archive.getBookings().clear();

        assertEquals(1, copy.getClassrooms().size());
        assertEquals(1, copy.getLecturers().size());
        assertEquals(1, copy.getBookings().size());
    }

    /** @brief TC-AR-12: modificare un'aula o un docente dell'originale non modifica la copia */
    @Test
    public void copy3()
    {
        Archive copy = archive.copy();

        p3.setName("Aula Magna");
        rossi.setLastName("Bianchi");

        assertEquals("Aula P3", copy.findClassroom("c-1").getName());
        assertEquals("Rossi", copy.findLecturer("l-1").getLastName());
    }
}