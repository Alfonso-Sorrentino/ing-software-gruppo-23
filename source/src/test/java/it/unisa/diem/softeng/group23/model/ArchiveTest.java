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

        archive = new Archive(new ArrayList<>(List.of(p3)),
                              new ArrayList<>(List.of(rossi)),
                              new ArrayList<>(List.of(analisi)));
    }


    /*------------------COSTRUTTORI------------------*/


    /** @brief TC-AR-01: il costruttore di default crea un archivio con liste vuote */
    @Test
    public void archiveEmpty()
    {
        Archive empty = new Archive();

        assertTrue(empty.getClassrooms().isEmpty());
        assertTrue(empty.getLecturers().isEmpty());
        assertTrue(empty.getBookings().isEmpty());
    }

    /** @brief TC-AR-02: con parametri null il costruttore crea liste vuote */
    @Test
    public void archiveNullLists()
    {
        Archive empty = new Archive(null, null, null);

        assertTrue(empty.getClassrooms().isEmpty());
        assertTrue(empty.getLecturers().isEmpty());
        assertTrue(empty.getBookings().isEmpty());
    }

    /** @brief TC-AR-03: le modifiche alle liste passate al costruttore non influiscono sull'archivio */
    @Test
    public void archiveCopiesLists()
    {
        List<Classroom> classrooms = new ArrayList<>(List.of(p3));
        Archive other = new Archive(classrooms, null, null);

        classrooms.add(new Classroom("c-2", "F1", "Aula F1", "Edificio F", 0, 60));

        assertEquals(1, other.getClassrooms().size());
    }


    /*------------------RICERCA PER IDENTIFICATIVO------------------*/


    /** @brief TC-AR-04: findClassroom restituisce l'aula con l'identificativo indicato */
    @Test
    public void findClassroomFound()
    {
        assertSame(p3, archive.findClassroom("c-1"));
    }

    /** @brief TC-AR-05: findClassroom restituisce null se nessuna aula ha l'identificativo indicato */
    @Test
    public void findClassroomNotFound()
    {
        assertNull(archive.findClassroom("c-99"));
    }

    /** @brief TC-AR-06: findClassroom restituisce null in un archivio vuoto */
    @Test
    public void findClassroomEmpty()
    {
        assertNull(new Archive().findClassroom("c-1"));
    }

    /** @brief TC-AR-07: findLecturer restituisce il docente con l'identificativo indicato */
    @Test
    public void findLecturerFound()
    {
        assertSame(rossi, archive.findLecturer("l-1"));
    }

    /** @brief TC-AR-08: findLecturer restituisce null se nessun docente ha l'identificativo indicato */
    @Test
    public void findLecturerNotFound()
    {
        assertNull(archive.findLecturer("l-99"));
    }

    /** @brief TC-AR-09: findBooking restituisce la prenotazione con l'identificativo indicato */
    @Test
    public void findBookingFound()
    {
        assertSame(analisi, archive.findBooking("b-1"));
    }

    /** @brief TC-AR-10: findBooking restituisce null se nessuna prenotazione ha l'identificativo indicato */
    @Test
    public void findBookingNotFound()
    {
        assertNull(archive.findBooking("b-99"));
    }


    /*------------------COPIA------------------*/


    /** @brief TC-AR-11: copy restituisce un nuovo archivio con gli stessi dati */
    @Test
    public void copySameData()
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

    /** @brief TC-AR-12: aggiungere o rimuovere elementi nell'originale non modifica la copia */
    @Test
    public void copyOriginalChanged()
    {
        Archive copy = archive.copy();

        archive.getClassrooms().add(new Classroom("c-2", "F1", "Aula F1", "Edificio F", 0, 60));
        archive.getLecturers().clear();

        assertEquals(1, copy.getClassrooms().size());
        assertEquals(1, copy.getLecturers().size());
    }

    /** @brief TC-AR-13: rimuovere elementi nella copia non modifica l'originale */
    @Test
    public void copyCopyChanged()
    {
        Archive copy = archive.copy();

        copy.getBookings().clear();

        assertEquals(1, archive.getBookings().size());
    }

    /** @brief TC-AR-14: modificare un'aula o un docente dell'originale non modifica la copia */
    @Test
    public void copyObjectsIndependent()
    {
        Archive copy = archive.copy();

        p3.setName("Aula Magna");
        rossi.setLastName("Bianchi");

        assertEquals("Aula P3", copy.findClassroom("c-1").getName());
        assertEquals("Rossi", copy.findLecturer("l-1").getLastName());
    }
}