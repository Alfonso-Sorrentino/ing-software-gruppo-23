package it.unisa.diem.softeng.group23.service;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import it.unisa.diem.softeng.group23.model.Archive;
import it.unisa.diem.softeng.group23.model.Classroom;
import it.unisa.diem.softeng.group23.persistence.ArchiveRepository;
import it.unisa.diem.softeng.group23.exception.PersistenceException;

import java.util.List;
import java.util.ArrayList;
import java.time.Clock;
import java.time.ZoneId;
import java.time.LocalDateTime;
import java.nio.file.Path;
import java.io.IOException;

public class ArchiveStoreTest
{
    private static final ZoneId ZONE = ZoneId.of("Europe/Rome");
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 14, 10, 0);
    private static final Clock CLOCK = Clock.fixed(NOW.atZone(ZONE).toInstant(), ZONE);

    private Archive archive;
    private FakeRepository repository;
    private ArchiveStore store;

    /** @brief Repository finto: registra i salvataggi e, se richiesto, simula un errore di scrittura */
    private static class FakeRepository implements ArchiveRepository
    {
        private Archive saved;
        private int saves;
        private boolean fail;

        @Override
        public Archive load()
        {
            return new Archive();
        }

        @Override
        public void save(Archive archive) throws PersistenceException
        {
            if(fail)
                throw new PersistenceException("Scrittura non riuscita", new IOException("Spazio insufficiente"));

            saved = archive;
            saves++;
        }

        @Override
        public Path getLocation()
        {
            return Path.of("archivio.json");
        }
    }

    /** @brief Listener finto: registra gli istanti delle notifiche ricevute */
    private static class FakeListener implements ArchiveListener
    {
        private final List<LocalDateTime> notifications = new ArrayList<>();

        @Override
        public void archiveChanged(LocalDateTime savedAt)
        {
            notifications.add(savedAt);
        }
    }

    @BeforeEach
    public void setup()
    {
        archive = new Archive(new ArrayList<>(List.of(new Classroom("cod1", "CLASS-01", "Aula B", "Edificio E2", 0, 200))), null, null);
        repository = new FakeRepository();
        store = new ArchiveStore(archive, repository, CLOCK);
    }

    /** @brief TC-AS-01: lo store parte dall'archivio ricevuto, senza alcun salvataggio */
    @Test
    public void testArchiveStore()
    {
        assertSame(archive, store.getArchive());
        assertNull(store.getLastSave());
    } 

    /** @brief TC-AS-02: archivio, repository o clock assenti sono un errore di programmazione */
    @Test
    public void testArchiveStoreNull()
    {
        assertThrows(IllegalArgumentException.class, () -> new ArchiveStore(null, repository, CLOCK));
        assertThrows(IllegalArgumentException.class, () -> new ArchiveStore(archive, null, CLOCK));
        assertThrows(IllegalArgumentException.class, () -> new ArchiveStore(archive, repository, null));
    }

     /** @brief TC-AS-03: commit applica la modifica, salva l'archivio e aggiorna l'ora dell'ultimo salvataggio */
    @Test
    public void testCommit() throws PersistenceException
    {
        store.commit(a -> a.getClassrooms().add(new Classroom("cod2", "CLASS-02", "Aula I", "Edificio E2", 1, 200)));

        assertEquals(store.getArchive(), repository.saved);
        assertEquals(2, store.getArchive().getClassrooms().size());
        assertEquals(1, repository.saves);
        assertEquals(NOW, store.getLastSave());
    }

     /** @brief TC-AS-04: dopo un commit riuscito ogni listener registrato riceve una notifica con l'istante del salvataggio */
    @Test
    public void testCommitNotifiesListeners() throws PersistenceException
    {
        FakeListener firstListener = new FakeListener();
        FakeListener secondListener = new FakeListener();
        store.addListener(firstListener);
        store.addListener(secondListener);

        store.commit(a -> a.findClassroom("cod1").setCapacity(300));

        assertEquals(List.of(NOW), firstListener.notifications);
        assertEquals(List.of(NOW), secondListener.notifications);
    }

    /** @brief TC-AS-05: se il salvataggio fallisce lo stato in memoria è ripristinato e nessun listener è notificato */
    @Test
    public void testCommitFailure()
    {
        FakeListener listener = new FakeListener();
        store.addListener(listener);
        repository.fail = true;

        assertThrows(PersistenceException.class, () -> store.commit(a -> {
            a.findClassroom("cod1").setCapacity(150);
            a.getClassrooms().add(new Classroom("cod2", "F1", "Aula F1", "Edificio F", 0, 60));
        }));

        assertEquals(1, store.getArchive().getClassrooms().size());
        assertEquals(200, store.getArchive().findClassroom("cod1").getCapacity());
        assertNull(store.getLastSave());
        assertTrue(listener.notifications.isEmpty());
    }

    /** @brief TC-AS-06: una modifica o un listener assenti sono un errore di programmazione */
    @Test
    public void testCommitAndAddListenerNull()
    {
        assertThrows(IllegalArgumentException.class, () -> store.commit(null));
        assertThrows(IllegalArgumentException.class, () -> store.addListener(null));
    }
}