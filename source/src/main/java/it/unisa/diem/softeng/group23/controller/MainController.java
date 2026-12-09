/**
 * @file MainController.java
 * @brief Definisce il controller della finestra principale dell'applicazione
 */

package it.unisa.diem.softeng.group23.controller;

import it.unisa.diem.softeng.group23.service.ArchiveListener;
import it.unisa.diem.softeng.group23.service.ArchiveStore;
import it.unisa.diem.softeng.group23.service.BookingService;
import it.unisa.diem.softeng.group23.service.ClassroomService;
import it.unisa.diem.softeng.group23.service.LecturerService;

import java.util.Map;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.shape.Circle;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.Label;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.util.Duration;

/**
 * @class MainController
 * @brief Controller della vista principale, gestisce la navigazione tra le sezioni e i contatori riepilogativi.
 *
 * Coordina il passaggio tra le diverse viste dell'applicazione (prenotazioni, aule, docenti e calendario),
 * monitora la barra di stato con le informazioni sull'archivio corrente e gestisce i contatori sintetici dei dati.
 *
 * @see AppContext
 * @see CalendarController
 * @see ClassroomController
 * @see LecturerController
 * @see BookingController
 */
public class MainController implements ArchiveListener
{
    private static final DateTimeFormatter SAVE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");       ///< Formato dell'ora dell'ultimo salvataggio
    private static final String SAVED_CAPTION = "Ultimo salvataggio";                                                   ///< Didascalia mostrata dopo almeno un salvataggio
    private static final String NOT_SAVED_CAPTION = "Archivio non ancora modificato";                                   ///< Didascalia mostrata prima del primo salvataggio
    private static final Duration PULSE_DURATION = Duration.seconds(1.5);                                               ///< Durata di un ciclo dell'animazione dell'indicatore di stato

    private final ArchiveStore store;                               ///< Archivio corrente da cui vengono letti i dati per i contatori
    private final ClassroomService classroomService;                ///< Servizio da cui leggere il numero di aule
    private final LecturerService lecturerService;                  ///< Servizio da cui leggere il numero di docenti
    private final BookingService bookingService;                    ///< Servizio da cui leggere il numero di prenotazioni
    private final Path archiveLocation;                             ///< Percorso del file dell'archivio mostrato all'operatore
    
    private Map<Toggle, Node> tabs;                                 ///< Mapping tra un pulsante di navigazione ed il relativo pannello

    @FXML private ToggleGroup navGroup;                             ///< Gruppo dei pulsanti di navigazione
    @FXML private ToggleButton navCalendar;                         ///< Pulsante per la scheda Calendario
    @FXML private ToggleButton navBookings;                         ///< Pulsante per la scheda Prenotazioni
    @FXML private ToggleButton navClassrooms;                       ///< Pulsante per la scheda Aule
    @FXML private ToggleButton navLecturers;                        ///< Pulsante per la scheda Docenti
    
    @FXML private Label bookingCount;                               ///< Contatore delle prenotazioni registrate
    @FXML private Label classroomCount;                             ///< Contatore delle aule registrate
    @FXML private Label lecturerCount;                              ///< Contatore dei docenti registrati
    
    @FXML private Circle statusPulse;                               ///< Alone animato dell'indicatore di stato
    @FXML private Label saveCaption;                                ///< Didascalia che accompagna l'ora dell'ultimo salvataggio
    @FXML private Label saveTime;                                   ///< Etichetta con data e ora dell'ultimo salvataggio 
    @FXML private Label archivePathLabel;                           ///< Etichetta con il percorso del file di archivio attualmente caricato
    
    @FXML private Node calendarTab;                                 ///< Pannello dell'area Calendario
    @FXML private Node bookingTab;                                  ///< Pannello dell'area Prenotazioni
    @FXML private Node classroomTab;                                ///< Pannello dell'area Aule
    @FXML private Node lecturerTab;                                 ///< Pannello dell'area Docenti

    @FXML private CalendarController calendarTabController;         ///< Controller dell'area Calendario
    @FXML private BookingController bookingTabController;           ///< Controller dell'area Prenotazioni
    @FXML private ClassroomController classroomTabController;       ///< Controller dell'area Aule
    @FXML private LecturerController lecturerTabController;         ///< Controller dell'area Docenti


    /**
     * @brief Crea il controller con le dipendenze necessarie
     * 
     * @param[in] store             Archivio corrente, usato per ricevere le notifiche di modifica e l'ora dell'ultimo salvataggio
     * @param[in] classroomService  Servizio delle aule
     * @param[in] lecturerService   Servizio dei docenti
     * @param[in] bookingService    Servizio delle prenotazioni
     * @param[in] archiveLocation   Percorso del file dell'archivio
     * 
     * @throws IllegalArgumentException Se almeno uno dei parametri forniti vale `null`
     */
    public MainController(ArchiveStore store, ClassroomService classroomService, LecturerService lecturerService, BookingService bookingService, Path archiveLocation)
    {
        if(store == null || classroomService == null || lecturerService == null || bookingService == null || archiveLocation == null)
            throw new IllegalArgumentException("Main Controller dependencies cannot be null");

        this.store = store;
        this.classroomService = classroomService;
        this.lecturerService = lecturerService;
        this.bookingService = bookingService;
        this.archiveLocation = archiveLocation;
    }


    /*------------------METHODS------------------*/


    /**
     * @brief Inizializza le schede. Viene invocato dal FXMLLoader in seguito al caricamento dei campi FXML
     * 
     * Associa ogni pulsante di navigazione al proprio pannello, mostra l'area selezionata, visualizza lo stato 
     * iniziale dell'archivio e si registra presso ArchiveStore per ricevere le notifiche di modifica.
     */
    @FXML
    public void initialize()
    {
        tabs = Map.of(
            navCalendar,   calendarTab,
            navBookings,   bookingTab,
            navClassrooms, classroomTab,
            navLecturers,  lecturerTab
        );

        navGroup.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            if(newToggle == null)
                navGroup.selectToggle(oldToggle);
            else
                showTab(newToggle);
        });

        showTab(navGroup.getSelectedToggle());      // Default Tab: Calendar

        startStatusPulse();
        showSaveStatus(store.getLastSave());
        archivePathLabel.setText(archiveLocation.toString());

        updateCounts();
        store.addListener(this);
    }

    /**
     * @brief Aggiorna l'intera finestra dopo una modifica salvata dell'archivio
     * 
     * Viene invocato da ArchiveStore al termine di ogni `commit()` riuscito: aggiorna
     * l'ora dell'ultimo salvataggio e i contatori, poi aggiorna le quattro aree.
     * 
     * @param[in] savedAt Data e ora dell'ultimo salvataggio eseguito con successo
     */
    @Override
    public void archiveChanged(LocalDateTime savedAt)
    {
        showSaveStatus(savedAt);
        updateCounts();
        refreshTabs();
    }

    /**
     * @brief Mostra il pannello associato al pulsante selezionato e nasconde gli altri
     * @param[in] selected Pulsante di navigazione attualmente selezionato
     */
    private void showTab(Toggle selected)
    {
        tabs.forEach((toggle, tab) -> {
            boolean visible = toggle == selected;
            tab.setVisible(visible);
            tab.setManaged(visible);
        });
    }

    /** @brief Aggiorna le quattro aree con i dati correnti dell'archivio */
    private void refreshTabs()
    {
        calendarTabController.refresh();
        bookingTabController.refresh();
        classroomTabController.refresh();
        lecturerTabController.refresh();
    }

    /** @brief Aggiorna i contatori della barra di navigazione con il numero di elementi in archivio */
    private void updateCounts()
    {
        bookingCount.setText(String.valueOf(bookingService.getAll().size()));
        classroomCount.setText(String.valueOf(classroomService.getAll().size()));
        lecturerCount.setText(String.valueOf(lecturerService.getAll().size()));
    }

    /** @brief Avvia l'animazione continua dell'indicatore di stato */
    private void startStatusPulse()
    {
        ScaleTransition grow = new ScaleTransition(PULSE_DURATION, statusPulse);
        grow.setFromX(1.0);
        grow.setFromY(1.0);
        grow.setToX(2.5);
        grow.setToY(2.5);

        FadeTransition fade = new FadeTransition(PULSE_DURATION, statusPulse);
        fade.setFromValue(1.0);
        fade.setToValue(0.0);

        ParallelTransition pulse = new ParallelTransition(grow, fade);
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.play();
    }

    /**
     * @brief Mostra la data e l'ora dell'ultimo salvataggio
     * @param[in] savedAt Data e ora dell'ultimo salvataggio. Vale `null` se nella sessione non è ancora avvenuto un salvataggio
     */
    private void showSaveStatus(LocalDateTime savedAt)
    {
        if(savedAt == null)
        {
            saveCaption.setText(NOT_SAVED_CAPTION);
            saveTime.setText("");
        }
        else
        {
            saveCaption.setText(SAVED_CAPTION);
            saveTime.setText(savedAt.format(SAVE_FORMAT));
        }
    }
}