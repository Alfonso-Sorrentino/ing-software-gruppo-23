/**
 * @file BookingController.java
 * @brief Definisce il controller della vista per la gestione delle prenotazioni
 */

package it.unisa.diem.softeng.group23.controller;

import it.unisa.diem.softeng.group23.exception.AppException;
import it.unisa.diem.softeng.group23.model.ActivityType;
import it.unisa.diem.softeng.group23.model.Booking;
import it.unisa.diem.softeng.group23.model.Classroom;
import it.unisa.diem.softeng.group23.model.Lecturer;
import it.unisa.diem.softeng.group23.service.BookingService;
import it.unisa.diem.softeng.group23.service.ClassroomService;
import it.unisa.diem.softeng.group23.service.LecturerService;

import java.util.Map;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.function.Function;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.input.KeyCode;
import javafx.stage.Window;
import javafx.util.StringConverter;
import javafx.css.PseudoClass;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.SimpleObjectProperty;

/**
 * @class BookingController
 * @brief Controller della vista per la gestione delle prenotazioni, con filtri per aula e docente
 * 
 * Coordina la visualizzazione della tabella delle prenotazioni, ordinate per data e ora di inizio, e 
 * il relativo filtraggio per aula e docente. 
 * Avvia la ricerca delle aule disponibili tramite `AvailabilityController` e l'inserimento, la modifica e 
 * la cancellazione delle prenotazioni singole e delle serie tramite `BookingFormController`.
 *
 * Dopo un'operazione non aggiorna l'elenco da sé: la modifica salvata viene notificata
 * a `MainController`, che invoca `refresh()` su tutte le aree.
 * 
 * @see BookingService
 * @see BookingFormController
 * @see AvailabilityController
 * @see MainController
 */
public class BookingController 
{
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");     ///< Formato delle date in tabella
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");          ///< Formato degli orari in tabella
    private static final PseudoClass CONCLUDED = PseudoClass.getPseudoClass("concluded");           ///< Stato CSS delle righe concluse, mostrate in grigio

    private final BookingService bookingService;                    ///< Servizio da cui si leggono, si filtrano e si eliminano le prenotazioni
    private final ClassroomService classroomService;                ///< Servizio da cui si leggono le aule proposte nel filtro
    private final LecturerService lecturerService;                  ///< Servizio da cui si leggono i docenti proposti nel filtro
    private final Clock clock;                                      ///< Riferimento temporale sull'istante corrente

    private Map<String, Classroom> classroomsById = Map.of();       ///< Aule indicizzate per identificativo, per mostrarne il codice in tabella
    private Map<String, Lecturer> lecturersById = Map.of();         ///< Docenti indicizzati per identificativo, per mostrarne il nome in tabella
    private boolean updatingFilters;                                ///< Vero mentre il codice modifica i filtri, per non innescare refresh() annidati

    @FXML private TableView<Booking> table;                         ///< Tabella per la visualizzazione dell'elenco delle prenotazioni registrate
    @FXML private ComboBox<Classroom> classroomFilter;              ///< Menu a discesa per il filtraggio delle prenotazioni in base all'aula selezionata
    @FXML private ComboBox<Lecturer> lecturerFilter;                ///< Menu a discesa per il filtraggio delle prenotazioni in base al docente selezionato
    @FXML private Label countLabel;                                 ///< Numero di prenotazioni mostrate
    @FXML private Button editButton;                                ///< Pulsante di modifica, abilitato solo con una riga selezionata
    @FXML private Button deleteButton;                              ///< Pulsante di cancellazione, abilitato solo con una riga selezionata

    @FXML private TableColumn<Booking, String> dateColumn;          ///< Colonna della data
    @FXML private TableColumn<Booking, String> startColumn;         ///< Colonna dell'ora di inizio
    @FXML private TableColumn<Booking, String> endColumn;           ///< Colonna dell'ora di fine
    @FXML private TableColumn<Booking, String> classroomColumn;     ///< Colonna del codice dell'aula
    @FXML private TableColumn<Booking, String> lecturerColumn;      ///< Colonna del docente responsabile
    @FXML private TableColumn<Booking, ActivityType> typeColumn;    ///< Colonna del tipo di attività
    @FXML private TableColumn<Booking, String> titleColumn;         ///< Colonna della denominazione
    @FXML private TableColumn<Booking, Boolean> seriesColumn;       ///< Colonna che indica l'appartenenza a una serie


    /**
     * @brief Crea il controller con le dipendenze necessarie
     *
     * @param[in] bookingService    Servizio delle prenotazioni
     * @param[in] classroomService  Servizio delle aule
     * @param[in] lecturerService   Servizio dei docenti
     * @param[in] clock             Riferimento temporale da cui ricavare data e ora correnti
     * 
     * @throws IllegalArgumentException Se almeno uno dei parametri forniti vale `null`
     */
    public BookingController(BookingService bookingService, ClassroomService classroomService, LecturerService lecturerService, Clock clock)
    {
        if(bookingService == null || classroomService == null || lecturerService == null || clock == null)
            throw new IllegalArgumentException("BookingController dependencies cannot be null");

        this.bookingService = bookingService;
        this.classroomService = classroomService;
        this.lecturerService = lecturerService;
        this.clock = clock;
    }


    /*------------------METHODS------------------*/


    /**
     * @brief Prepara la vista dopo il caricamento del file FXML
     *
     * Invocato automaticamente da `FXMLLoader`. Imposta le colonne della tabella e l'aspetto delle voci dei filtri,
     * collega a `refresh()` la scelta dei filtri, il doppio clic alla modifica e il tasto Canc alla cancellazione, e mostra l'elenco iniziale.
     */
    @FXML
    public void initialize()
    {
        classroomFilter.setConverter(new StringConverter<Classroom>()
        {
            @Override
            public String toString(Classroom classroom)
            {
                return classroom == null ? "Tutte le aule" : classroom.getCode() + " – " + classroom.getName();
            }

            @Override
            public Classroom fromString(String text)
            {
                throw new UnsupportedOperationException("Classroom filter is not editable");
            }
        });

        lecturerFilter.setConverter(new StringConverter<Lecturer>()
        {
            @Override
            public String toString(Lecturer lecturer)
            {
                return lecturer == null ? "Tutti i docenti" : lecturer.getFullName() + " – " + lecturer.getEmail();
            }

            @Override
            public Lecturer fromString(String string)
            {
                throw new UnsupportedOperationException("Lecturer filter is not editable");
            }
        });

        classroomFilter.valueProperty().addListener((obs, oldValue, newValue) -> {
            if(!updatingFilters)
                refresh();
        });

        lecturerFilter.valueProperty().addListener((obs, oldValue, newValue) -> {
            if(!updatingFilters)
                refresh();
        });

        dateColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDate().format(DATE_FORMAT)));
        startColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStartTime().format(TIME_FORMAT)));
        endColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEndTime().format(TIME_FORMAT)));
        classroomColumn.setCellValueFactory(c -> new SimpleStringProperty(classroomsById.get(c.getValue().getClassroomId()).getCode()));
        lecturerColumn.setCellValueFactory(c -> new SimpleStringProperty(lecturersById.get(c.getValue().getLecturerId()).getFullName()));
        typeColumn.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getType()));
        typeColumn.setCellFactory(column -> new TableCell<>()
        {
            @Override
            protected void updateItem(ActivityType type, boolean empty)
            {
                super.updateItem(type, empty);
                setText(null);
                setGraphic(empty || type == null ? null : createTypeChip(type));
            }
        });

        titleColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitle()));
        
        seriesColumn.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().isRecurring()));
        seriesColumn.setCellFactory(column -> new TableCell<>()
        {
            @Override
            protected void updateItem(Boolean recurring, boolean empty)
            {
                super.updateItem(recurring, empty);
                setText(null);
                setGraphic(empty || recurring == null || recurring == false ? null : createSeriesChip());
            }
        });

        table.setRowFactory(t ->{

            TableRow<Booking> row = new TableRow<>()
            {
                @Override
                protected void updateItem(Booking booking, boolean empty)
                {
                    super.updateItem(booking, empty);
                    pseudoClassStateChanged(CONCLUDED, !empty && booking != null && booking.isConcluded(LocalDateTime.now(clock)));
                }
            };

            row.setOnMouseClicked(e -> {

                if (e.getClickCount() == 2 && !row.isEmpty())
                    onEdit();
            });

            return row;
        });

        table.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.DELETE)
                onDelete();
        });

        editButton.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        deleteButton.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());

        refresh();
    }

    /**
     * @brief Ricarica le opzioni dei filtri e l'elenco delle prenotazioni
     *
     * Ogni filtro inizia con una voce vuota, mostrata come "Tutte le aule" o "Tutti i docenti",
     * che corrisponde a nessun filtro. I due filtri si combinano: con entrambi impostati sono
     * mostrate le prenotazioni dell'aula tenute dal docente. La scelta corrente è mantenuta
     * se l'aula o il docente esistono ancora.
     * 
     * Invocato da `MainController` dopo ogni modifica salvata dell'archivio e a ogni
     * cambio di filtro da parte dell'operatore.
     */
    public void refresh()
    {
        List<Classroom> classrooms = classroomService.getAll();
        List<Lecturer> lecturers = lecturerService.getAll();
        classroomsById = classrooms.stream().collect(Collectors.toMap(Classroom::getId, Function.identity()));
        lecturersById = lecturers.stream().collect(Collectors.toMap(Lecturer::getId, Function.identity()));

        Classroom selectedClassroom = classroomFilter.getValue();
        Lecturer selectedLecturer = lecturerFilter.getValue();

        List<Classroom> classroomOptions = new ArrayList<>();
        classroomOptions.add(null);
        classroomOptions.addAll(classrooms);

        List<Lecturer> lecturerOptions = new ArrayList<>();
        lecturerOptions.add(null);
        lecturerOptions.addAll(lecturers);

        updatingFilters = true;
        classroomFilter.getItems().setAll(classroomOptions);
        lecturerFilter.getItems().setAll(lecturerOptions);
        classroomFilter.setValue(selectedClassroom == null ? null : classroomsById.get(selectedClassroom.getId()));
        lecturerFilter.setValue(selectedLecturer == null ? null : lecturersById.get(selectedLecturer.getId()));
        updatingFilters = false;

        String classroomId = classroomFilter.getValue() == null ? null : classroomFilter.getValue().getId();
        String lecturerId = lecturerFilter.getValue() == null ? null : lecturerFilter.getValue().getId();
        boolean filtering = classroomId != null || lecturerId != null;

        List<Booking> bookings = bookingService.filter(classroomId, lecturerId).stream().sorted(Comparator.reverseOrder()).toList();

        table.setPlaceholder(new Label(filtering ? "Nessuna prenotazione corrisponde ai filtri" : "Nessuna prenotazione registrata"));
        table.getItems().setAll(bookings);
        countLabel.setText(bookings.size() + (bookings.size() == 1 ? " prenotazione" : " prenotazioni"));
    }

    /** @brief Apre il modulo di dialogo per l'inserimento di una nuova prenotazione */
    @FXML
    public void onNew()
    {
        if(lecturerService.getAll().isEmpty())
        {
            Dialogs.error(window(), "Nessun docente registrato: inserire almeno un docente prima di prenotare un'aula");
            return;
        }

        ViewLoader.<BookingFormController>openModal("BookingFormView.fxml", window(), c -> { });
    }

    /**
     * @brief Apre il modulo di dialogo per la modifica della prenotazione attualmente selezionata nella tabella
     *
     * Una prenotazione già iniziata o conclusa non è modificabile. Per una serie viene prima
     * chiesto l'ambito della modifica
     */
    @FXML
    public void onEdit()
    {
        Booking booking = table.getSelectionModel().getSelectedItem();
        if (booking == null)
            return;

        if (booking.hasStarted(LocalDateTime.now(clock)))
        {
            Dialogs.error(window(), "Prenotazione già iniziata: modifica non consentita");
            return;
        }

        SeriesChoice scope = SeriesChoice.ONLY_THIS;
        if (booking.isRecurring())
        {
            scope = Dialogs.chooseSeriesScope(window(), "modifica");
            if (scope == SeriesChoice.CANCEL)
                return;
        }

        SeriesChoice chosen = scope;
        ViewLoader.<BookingFormController>openModal("BookingFormView.fxml", window(), c -> c.setBooking(booking, chosen));
    }

    /** @brief Apre la vista di ricerca per individuare le aule disponibili in una determinata fascia oraria */
    @FXML
    public void onFindAvailable()
    {
        ViewLoader.<AvailabilityController>openModal("AvailabilityView.fxml", window(), c -> { });
    }

    /** @brief Rimuove i filtri di selezione per aula e docente, ripristinando la visualizzazione completa delle prenotazioni */
    @FXML
    public void onRemoveFilter()
    {
        updatingFilters = true;
        classroomFilter.setValue(null);
        lecturerFilter.setValue(null);
        updatingFilters = false;
        refresh();
    }

    /**
     * @brief Elimina la prenotazione attualmente selezionata dalla tabella
     *
     * Una prenotazione già iniziata o conclusa non è cancellabile. Per una serie viene chiesto
     * se cancellare solo l'occorrenza selezionata o anche le successive
     */
    @FXML
    public void onDelete()
    {
        Booking booking = table.getSelectionModel().getSelectedItem();
        if (booking == null)
            return;

        if (booking.hasStarted(LocalDateTime.now(clock)))
        {
            Dialogs.error(window(), "Prenotazione già iniziata: cancellazione non consentita");
            return;
        }

        try
        {
            if (!booking.isRecurring())
            {
                if (Dialogs.confirmDeletion(window(), "Cancellare la prenotazione?"))
                    bookingService.delete(booking.getId());
                return;
            }

            SeriesChoice scope = Dialogs.chooseSeriesScope(window(), "cancellazione");

            if (scope == SeriesChoice.ONLY_THIS)
            {
                bookingService.delete(booking.getId());
            }
            else if (scope == SeriesChoice.THIS_AND_FOLLOWING)
            {
                int count = bookingService.countFollowing(booking.getId());

                if(count <= 1)
                {
                    if(Dialogs.confirmDeletion(window(), "La prenotazinoe verrà cancellata"))
                        bookingService.delete(booking.getId());
                } 
                else if(Dialogs.confirmDeletion(window(), "Verranno cancellate " + count + " occorrenze"))
                    bookingService.deleteFollowing(booking.getId());
            }
        }
        catch (AppException e)
        {
            Dialogs.error(window(), e.getMessage());
        }
    }

     /**
     * @brief Crea la chip colorata con il nome del tipo di attività
     *
     * @param[in] type Tipo di attività
     *
     * @return Etichetta con le classi di stile
     */
    private static Label createTypeChip(ActivityType type)
    {
        Label chip = new Label(type.getLabel());
        chip.getStyleClass().addAll("chip", "chip-" + type.name().toLowerCase(Locale.ROOT));
        return chip;
    }

    /**
     * @brief Crea la chip che segnala una prenotazione appartenente a una serie
     * @return Etichetta "Serie" con l'icona della ripetizione e la relativa classe di stile
     */
    private static Label createSeriesChip()
    {
        Icon icon = new Icon();
        icon.setName("REPEAT");
        icon.setSize(12);

        Label chip = new Label("Serie", icon);
        chip.getStyleClass().addAll("chip", "chip-series");
        return chip;
    }

    /**
     * @brief Restituisce la finestra principale, proprietaria dei moduli e delle finestre di dialogo
     * @return Finestra principale
     */
    private Window window()
    {
        return table.getScene().getWindow();
    }
}