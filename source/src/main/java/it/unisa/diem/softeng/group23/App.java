/**
 * @file App.java
 * @brief Punto di ingresso dell'applicazione di prenotazione delle aule.
 */

package it.unisa.diem.softeng.group23;

import it.unisa.diem.softeng.group23.controller.AppContext;
import it.unisa.diem.softeng.group23.controller.ViewLoader;
import it.unisa.diem.softeng.group23.controller.Dialogs;
import it.unisa.diem.softeng.group23.exception.PersistenceException;
import it.unisa.diem.softeng.group23.model.Archive;
import it.unisa.diem.softeng.group23.persistence.ArchiveRepository;
import it.unisa.diem.softeng.group23.persistence.JsonArchiveRepository;
import it.unisa.diem.softeng.group23.service.ArchiveStore;
import it.unisa.diem.softeng.group23.service.BookingService;
import it.unisa.diem.softeng.group23.service.ClassroomService;
import it.unisa.diem.softeng.group23.service.LecturerService;
import it.unisa.diem.softeng.group23.service.ConflictChecker;
import it.unisa.diem.softeng.group23.service.RecurrenceGenerator;
import it.unisa.diem.softeng.group23.validation.BookingValidator;
import it.unisa.diem.softeng.group23.validation.ClassroomValidator;
import it.unisa.diem.softeng.group23.validation.LecturerValidator;

import java.time.Clock;
import java.nio.file.Path;

import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * @class App
 * @brief Classe principale JavaFX: carica l'archivio, compone gli oggetti e mostra la finestra principale.
 *
 * È l'unica classe che crea direttamente repository, archivio, validatori e servizi: tutti gli
 * altri oggetti ricevono le dipendenze dal costruttore.
 *
 * @see AppContext
 */
public class App extends Application
{
    private static final Path ARCHIVE_PATH = Path.of("data", "archive.json");    ///< Percorso del file che contiene l'archivio
    private static final String MAIN_VIEW = "MainView.fxml";                                    ///< Vista della finestra principale
    private static final String UNEXPECTED_ERROR = "Si è verificato un errore imprevisto";      ///< Messaggio per gli errori non previsti

    private AppContext context;                                                                 ///< Contesto con le istanze condivise dell'applicazione

    /**
     * @brief Avvia l'interfaccia grafica. Viene invocato da JavaFX dopo `launch()`.
     *
     * Esegue, in ordine:
     * 1. Crea il `JsonArchiveRepository` sul file data/archive.json e carica l'archivio:
     *    se il file non esiste parte con un archivio vuoto. Se è illeggibile, il repository
     *    ne salva una copia di backup, l'operatore è avvisato con `Dialogs.error()` e
     *    l'applicazione parte con un archivio vuoto
     * 2. Crea `ArchiveStore`, i validatori, `ConflictChecker`, `RecurrenceGenerator` e i servizi
     *    con l'orologio di sistema
     * 3. Crea `AppContext` passando anche il percorso del file ottenuto da `ArchiveRepository.getLocation()`
     * 4. Registra il gestore delle eccezioni non previste, che mostra un messaggio generico
     *    all'operatore invece di lasciare l'interfaccia in uno stato incoerente
     * 5. Carica MainView.fxml con `ViewLoader.load()` e mostra la finestra principale
     *
     * @param[in] stage Finestra principale fornita da JavaFX
     */
    @Override
    public void start(Stage stage)
    {
        Clock clock = Clock.systemDefaultZone();

        JsonArchiveRepository repository = new JsonArchiveRepository(ARCHIVE_PATH);
        Archive archive = loadArchive(repository);

        ArchiveStore store = new ArchiveStore(archive, repository, clock);
        ClassroomService classroomService = new ClassroomService(store, new ClassroomValidator(), clock);
        LecturerService lecturerService = new LecturerService(store, new LecturerValidator(), clock);
        BookingService bookingService = new BookingService(store, new BookingValidator(clock), new ConflictChecker(), new RecurrenceGenerator(), clock);

        context = new AppContext(store, classroomService, lecturerService, bookingService, repository.getLocation(), clock);

        Thread.currentThread().setUncaughtExceptionHandler((thread, e) -> {
            e.printStackTrace();
            Dialogs.error(stage, UNEXPECTED_ERROR);
        });

        Parent root = ViewLoader.load(MAIN_VIEW, context).getRoot();
        ViewLoader.applyStyle(root);

        stage.setTitle(ViewLoader.APP_TITLE);
        stage.setScene(new Scene(root));
        stage.show();
    }

    /**
     * @brief Carica l'archivio dal repository
     *
     * Se il file è illeggibile l'operatore è avvisato con il messaggio del repository che indica
     * dove è stata salvata la copia di backup. In questo caso l'applicazione parte con un archivio vuoto.
     *
     * @param[in] repository Repository da cui leggere l'archivio
     *
     * @return Archivio letto dal file oppure un archivio vuoto
     */
    private Archive loadArchive(ArchiveRepository repository)
    {
        try
        {
            return repository.load();
        } 
        catch(PersistenceException e)
        {
            Dialogs.error(null, e.getMessage() + "\nL'applicazione parte con un archivio vuoto.");
            return new Archive();
        }
    }

    /**
     * @brief Avvia l'applicazione
     * @param[in] args Argomenti della riga di comando
     */
    public static void main(String[] args)
    {
        launch(args);
    }
}