package it.unisa.diem.softeng.group23.persistence;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.io.TempDir;

import it.unisa.diem.softeng.group23.exception.PersistenceException;
import it.unisa.diem.softeng.group23.model.ActivityType;
import it.unisa.diem.softeng.group23.model.Archive;
import it.unisa.diem.softeng.group23.model.Booking;
import it.unisa.diem.softeng.group23.model.Classroom;
import it.unisa.diem.softeng.group23.model.Lecturer;

import java.util.List;
import java.util.stream.Stream;
import java.nio.file.Path;
import java.nio.file.Files;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;

public class JsonArchiveRepositoryTest
{
    @TempDir
    public Path folder;             // Cartella temporanea creata da JUnit per ogni test e poi cancellata

    private Path file;
    private Archive archive;
    private JsonArchiveRepository repository;

    @BeforeEach
    public void setup()
    {
        file = folder.resolve("archivio.json");
        repository = new JsonArchiveRepository(file);

        Classroom classroom = new Classroom("c-1", "P3", "Aula P3", "Edificio E", 2, 120);
        Lecturer lecturer = new Lecturer("l-1", "mario.rossi@unisa.it", "Mario", "Rossi");
        Booking booking = new Booking("b-1", "c-1", "l-1", ActivityType.LECTURE, "Analisi I", LocalDate.of(2026, 12, 15), LocalTime.of(9, 0), LocalTime.of(11, 0), "s-1");

        archive = new Archive(List.of(classroom), List.of(lecturer), List.of(booking));
    }

    /** @brief Restituisce i nomi dei file presenti nella cartella del test */
    private List<String> filesInFolder() throws IOException
    {
        try(Stream<Path> files = Files.list(folder))
        {
            return files.map(p -> p.getFileName().toString()).sorted().toList();
        }
    }


    /*------------------getLocation------------------*/


    /** @brief TC-JR-01: getLocation restituisce il percorso del file indicato alla creazione */
    @Test
    public void testGetLocation()
    {
        assertEquals(file, repository.getLocation());
    }


    /*------------------load------------------*/


    /** @brief TC-JR-02: se il file non esiste è restituito un archivio vuoto */
    @Test
    public void testLoad1() throws PersistenceException
    {
        Archive loaded = repository.load();

        assertTrue(loaded.getClassrooms().isEmpty());
        assertTrue(loaded.getLecturers().isEmpty());
        assertTrue(loaded.getBookings().isEmpty());
    }

    /** @brief TC-JR-03: un file illeggibile è segnalato e ne resta una copia di backup con il contenuto originale */
    @Test
    public void testLoad2() throws IOException
    {
        Files.writeString(file, "{ questo non è JSON");

        assertThrows(PersistenceException.class, () -> repository.load());

        List<String> files = filesInFolder();
        assertEquals(2, files.size());

        Path backup = folder.resolve(files.get(0).equals("archivio.json") ? files.get(1) : files.get(0));
        assertEquals("{ questo non è JSON", Files.readString(backup));
    }


    /*------------------save------------------*/


    /** @brief TC-JR-04: l'archivio salvato è riletto con gli stessi dati, comprese date e orari */
    @Test
    public void testSave1() throws PersistenceException
    {
        repository.save(archive);

        Archive loaded = repository.load();
        Classroom classroom = loaded.findClassroom("c-1");
        Lecturer lecturer = loaded.findLecturer("l-1");
        Booking booking = loaded.findBooking("b-1");

        assertEquals("P3", classroom.getCode());
        assertEquals("Aula P3", classroom.getName());
        assertEquals("Edificio E", classroom.getBuilding());
        assertEquals(2, classroom.getFloor());
        assertEquals(120, classroom.getCapacity());

        assertEquals("mario.rossi@unisa.it", lecturer.getEmail());
        assertEquals("Mario", lecturer.getFirstName());
        assertEquals("Rossi", lecturer.getLastName());

        assertEquals("c-1", booking.getClassroomId());
        assertEquals("l-1", booking.getLecturerId());
        assertEquals(ActivityType.LECTURE, booking.getType());
        assertEquals("Analisi I", booking.getTitle());
        assertEquals(LocalDate.of(2026, 12, 15), booking.getDate());
        assertEquals(LocalTime.of(9, 0), booking.getStartTime());
        assertEquals(LocalTime.of(11, 0), booking.getEndTime());
        assertEquals("s-1", booking.getSeriesId());
    }

    /** @brief TC-JR-05: un nuovo salvataggio sostituisce il contenuto precedente senza lasciare file temporanei */
    @Test
    public void testSave2() throws PersistenceException, IOException
    {
        repository.save(archive);
        repository.save(new Archive());

        assertTrue(repository.load().getClassrooms().isEmpty());
        assertEquals(List.of("archivio.json"), filesInFolder());
    }

    /** @brief TC-JR-06: se il salvataggio fallisce è segnalato, la destinazione resta intatta e il file temporaneo è eliminato */
    @Test
    public void testSave3() throws IOException
    {
        Files.createDirectory(file);          // La destinazione è una cartella non vuota: in questo modo lo spostamento finale non può riuscire
        Files.writeString(file.resolve("dati.txt"), "contenuto");

        assertThrows(PersistenceException.class, () -> repository.save(archive));

        assertEquals("contenuto", Files.readString(file.resolve("dati.txt")));
        assertEquals(List.of("archivio.json"), filesInFolder());
    }
}