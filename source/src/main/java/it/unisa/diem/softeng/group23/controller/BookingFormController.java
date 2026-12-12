/**
 * @file BookingFormController.java
 * @brief Definisce il controller del modulo per l'inserimento e la modifica delle prenotazioni
 */

package it.unisa.diem.softeng.group23.controller;

import it.unisa.diem.softeng.group23.exception.AppException;
import it.unisa.diem.softeng.group23.exception.ConflictException;
import it.unisa.diem.softeng.group23.exception.ValidationException;
import it.unisa.diem.softeng.group23.exception.Field;
import it.unisa.diem.softeng.group23.model.Booking;
import it.unisa.diem.softeng.group23.model.Classroom;
import it.unisa.diem.softeng.group23.model.Lecturer;
import it.unisa.diem.softeng.group23.model.ActivityType;
import it.unisa.diem.softeng.group23.service.BookingService;
import it.unisa.diem.softeng.group23.service.ClassroomService;
import it.unisa.diem.softeng.group23.service.LecturerService;
import it.unisa.diem.softeng.group23.input.BookingRequest;

import java.util.Map;
import java.util.List;
import java.util.Locale;
import java.util.Comparator;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import javafx.fxml.FXML;
import javafx.stage.Window;
import javafx.stage.Stage;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.DatePicker;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;

import javafx.util.StringConverter;
import javafx.util.converter.LocalDateStringConverter;

/**
 * @class BookingFormController
 * @brief Modulo per l'inserimento e la modifica di una prenotazione singola o ricorrente
 *
 * È aperto da `BookingController`, nel caso di una nuova prenotazione o modifica, e da `AvailabilityController`,
 * per la prenotazione di un'aula libera con i campi precompilati. 
 * Gli errori di validazione sono mostrati sotto i campi mentre i conflitti in un modale dedicato.
 *
 * @see BookingService
 * @see TimeRangePicker
 */
public class BookingFormController
{
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");     ///< Formato delle date nei messaggi
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");          ///< Formato degli orari nei messaggi

    private final BookingService bookingService;                ///< Servizio per inserimento, modifica e anteprima delle prenotazioni
    private final ClassroomService classroomService;            ///< Servizio da cui leggere l'elenco delle aule
    private final LecturerService lecturerService;              ///< Servizio da cui leggere l'elenco dei docenti
    private final Clock clock;                                  ///< Riferimento temporale sull'istante corrente

    private final ToggleGroup typeGroup = new ToggleGroup();    ///< Gruppo delle card del tipo di attività
    
    private Map<Field, Label> errorLabels;                      ///< Etichetta di errore di ciascun campo del modulo
    private Booking editing;                                    ///< Prenotazione in modifica. Vale `null` per un nuovo inserimento
    private SeriesChoice scope;                                 ///< Ambito della modifica sulla serie. Vale `null` per un nuovo inserimento
            
    @FXML private Label formTitle;                              ///< Titolo del modulo
    @FXML private ComboBox<Classroom> classroomBox;             ///< Menu a discesa per la selezione dell'aula
    @FXML private ComboBox<Lecturer> lecturerBox;               ///< Menu a discesa per la selezione del docente

    @FXML private HBox typeCards;                               ///< Contenitore delle card del tipo di attività
    @FXML private TextField titleField;                         ///< Denominazione dell'attività
    @FXML private DatePicker datePicker;                        ///< Selettore per la data della prenotazione
    @FXML private TimeRangePicker timePicker;                   ///< Selettore della fascia oraria
    @FXML private CheckBox recurringCheck;                      ///< Flag di prenotazione ricorrente
    @FXML private DatePicker seriesEndPicker;                   ///< Selettore della data di termine della serie
    @FXML private Button confirmButton;                         ///< Pulsante di conferma
            
    @FXML private Label classroomError;                         ///< Etichetta di errore dell'aula
    @FXML private Label lecturerError;                          ///< Etichetta di errore del docente
    @FXML private Label typeError;                              ///< Etichetta di errore del tipo di attività
    @FXML private Label titleError;                             ///< Etichetta di errore della denominazione
    @FXML private Label dateError;                              ///< Etichetta di errore della data
    @FXML private Label startError;                             ///< Etichetta di errore dell'ora di inizio
    @FXML private Label endError;                               ///< Etichetta di errore dell'ora di fine
    @FXML private Label seriesEndError;                         ///< Etichetta di errore della data di termine della serie
    @FXML private Label generalError;                           ///< Etichetta per gli errori non legati a un singolo campo


    /**
     * @brief Crea il controller con i servizi necessari al modulo
     *
     * @param[in] bookingService    Servizio delle prenotazioni
     * @param[in] classroomService  Servizio delle aule, usato per popolare il menu delle aule
     * @param[in] lecturerService   Servizio dei docenti, usato per popolare il menu dei docenti
     * @param[in] clock             Riferimento temporale da cui ricavare data e ora correnti
     * 
     * @throws IllegalArgumentException Se almeno uno dei parametri forniti vale `null`
     */
    public BookingFormController(BookingService bookingService, ClassroomService classroomService, LecturerService lecturerService, Clock clock)
    {
        if(bookingService == null || classroomService == null || lecturerService == null || clock == null)
            throw new IllegalArgumentException("BookingFormController dependecies cannot be null");

        this.bookingService = bookingService;
        this.classroomService = classroomService;
        this.lecturerService = lecturerService;
        this.clock = clock;
    }


    /*------------------METHODS------------------*/


    /**
     * @brief Inizializza i componenti del modulo dopo il caricamento del file FXML
     *
     * Popola i menu e le card del tipo di attività, imposta il formato delle date, collega la ricorrenza 
     * alla data di termine e aggiorna le fasce occupate al cambio di aula, docente o di data.
     */
    @FXML
    public void initialize()
    {
        classroomBox.getItems().setAll(classroomService.getAll());
        lecturerBox.getItems().setAll(lecturerService.getAll());

        classroomBox.setConverter(new StringConverter<Classroom>() {
            @Override
            public String toString(Classroom classroom)
            {
                return classroom == null ? "" : classroom.getCode() + " – " + classroom.getName();
            }

            @Override
            public Classroom fromString(String text)
            {
                throw new UnsupportedOperationException("Classroom box is not editable");
            }
        });

        lecturerBox.setConverter(new StringConverter<Lecturer>() {
            @Override
            public String toString(Lecturer lecturer)
            {
                return lecturer == null ? "" : lecturer.getFullName() + " (" + lecturer.getEmail() + ")";
            }

            @Override
            public Lecturer fromString(String text)
            {
                throw new UnsupportedOperationException("Lecturer box is not editable");
            }
        });

        LocalDateStringConverter dateConverter = new LocalDateStringConverter(DATE, DATE);
        datePicker.setConverter(dateConverter);
        datePicker.setEditable(false);
        seriesEndPicker.setConverter(dateConverter);
        seriesEndPicker.setEditable(false);
        
        buildTypeCards();

        seriesEndPicker.disableProperty().bind(recurringCheck.selectedProperty().not());
        recurringCheck.selectedProperty().addListener((obs, wasSelected, selected) -> {
            if(!selected)
                seriesEndPicker.setValue(null);
        });

        classroomBox.valueProperty().addListener((obs, oldRoom, newRoom) -> updateBusySlots());
        lecturerBox.valueProperty().addListener((obs, oldLecturer, newLecturer) -> updateBusySlots());
        datePicker.valueProperty().addListener((obs, oldDate, newDate) -> updateBusySlots());

        errorLabels = Map.of(
            Field.CLASSROOM,    classroomError,
            Field.LECTURER,     lecturerError,
            Field.TYPE,         typeError,
            Field.TITLE,        titleError,
            Field.DATE,         dateError,
            Field.START_TIME,   startError,
            Field.END_TIME,     endError,
            Field.SERIES_END,   seriesEndError,
            Field.GENERAL,      generalError
        );

        for(Label label : errorLabels.values())
        {
            label.visibleProperty().bind(label.textProperty().isNotEmpty());
            label.managedProperty().bind(label.visibleProperty());
        }

        clearErrors();
    }

    /**
     * @brief Precompila i campi di aula, data e fascia oraria di una nuova prenotazione
     * 
     * Usato quando la prenotazione nasce dalla ricerca delle aule disponibili.
     * 
     * @param[in] classroom  Aula da impostare nel menu
     * @param[in] date       Data da impostare nel selettore
     * @param[in] startTime  Orario di inizio della prenotazione
     * @param[in] endTime    Orario di fine della prenotazione
     */
    public void prefill(Classroom classroom, LocalDate date, LocalTime startTime, LocalTime endTime)
    {
        if(classroom != null)
            classroomBox.getItems().stream().filter(c -> c.getId().equals(classroom.getId())).findFirst().ifPresent(classroomBox::setValue);

        datePicker.setValue(date);
        timePicker.startTimeProperty().set(startTime);
        timePicker.endTimeProperty().set(endTime);
    }

    /**
     * @brief Imposta la prenotazione esistente da modificare e l'ambito di modifica sulla serie
     * 
     * Con ambito THIS_AND_FOLLOWING la ricorrenza resta attiva e la data di termine è
     * precompilata con l'ultima occorrenza della serie.
     * 
     * @param[in] booking  Prenotazione da modificare
     * @param[in] scope    Ambito della modifica sulla serie
     */
    public void setBooking(Booking booking, SeriesChoice scope)
    {
        this.editing = booking;
        this.scope = scope;

        formTitle.setText("Modifica prenotazione");
        confirmButton.setText("Salva modifiche");

        classroomBox.getItems().stream().filter(c -> c.getId().equals(booking.getClassroomId())).findFirst().ifPresent(classroomBox::setValue);
        lecturerBox.getItems().stream().filter(l -> l.getId().equals(booking.getLecturerId())).findFirst().ifPresent(lecturerBox::setValue);
        
        typeGroup.getToggles().stream().filter(t -> t.getUserData() == booking.getType()).findFirst().ifPresent(typeGroup::selectToggle);

        titleField.setText(booking.getTitle());
        datePicker.setValue(booking.getDate());
        timePicker.startTimeProperty().set(booking.getStartTime());
        timePicker.endTimeProperty().set(booking.getEndTime());

        boolean following = scope == SeriesChoice.THIS_AND_FOLLOWING && booking.isRecurring();
        
        recurringCheck.setSelected(following);
        if(following)
            seriesEndPicker.setValue(lastOccurrenceDate(booking));

        recurringCheck.setDisable(true);
    }

    /**
     * @brief Registra la prenotazione o applica la modifica
     *
     * Per la modifica delle occorrenze successive mostra prima il numero di occorrenze sostituite e 
     * di quelle risultanti e chiede conferma. 
     * Se l'operazione riesce chiude il modulo, altrimenti mostra l'errore e il modulo resta aperto:
     * - `ValidationException`: messaggi sotto i campi
     * - `ConflictException`: dialogo con la prenotazione in conflitto
     * - `BookingStartedException` o `PersistenceException`: dialogo con il messaggio dell'eccezione
     */
    @FXML
    public void onConfirm()
    {
        clearErrors();

        try
        {
            BookingRequest request = buildRequest();

            if(editing == null)
            {
                if(request.isRecurring())
                    bookingService.addRecurring(request);
                else
                    bookingService.addSingle(request);
            }
            else if(scope == SeriesChoice.THIS_AND_FOLLOWING)
            {
                int replaced = bookingService.countFollowing(editing.getId());
                int created = bookingService.previewFollowing(editing.getId(), request).size();

                String message = "Verranno sostituite " + replaced + " occorrenze con " + created + " nuove occorrenze.\nConfermare la modifica?";

                if(!Dialogs.confirm(window(), message))
                    return;

                bookingService.updateFollowing(editing.getId(), request);
            }
            else
                bookingService.update(editing.getId(), request);

            onCancel();
        }
        catch(ValidationException e)
        {
            showErrors(e);
        }
        catch(ConflictException e)
        {
            showConflict(e);
        }
        catch(AppException e)
        {
            Dialogs.error(window(), e.getMessage());
        }
    }

    /** @brief Chiude il modulo senza modificare l'archivio */
    @FXML
    public void onCancel()
    {
        ((Stage) window()).close();
    }

    /**
     * @brief Raccoglie i dati del modulo in una richiesta di prenotazione
     * 
     * @throws ValidationException Se manca la data di termine della serie
     * 
     * @return Richiesta con i dati inseriti
     */
    private BookingRequest buildRequest() throws ValidationException
    {
        LocalDate seriesEnd = recurringCheck.isSelected() ? seriesEndPicker.getValue() : null;

        if(recurringCheck.isSelected() && seriesEnd == null)
            throw new ValidationException(Map.of(Field.SERIES_END, "Indicare la data di termine della serie"));

        Classroom classroom = classroomBox.getValue();
        Lecturer lecturer = lecturerBox.getValue();
        Toggle card = typeGroup.getSelectedToggle();

        String classroomId = classroom == null ? null : classroom.getId();
        String lecturerId = lecturer == null ? null : lecturer.getId();
        ActivityType type = card == null ? null : (ActivityType) card.getUserData();

        String title = titleField.getText();
        LocalDate date = datePicker.getValue();
        LocalTime startTime = timePicker.startTimeProperty().get();
        LocalTime endTime = timePicker.endTimeProperty().get();

        if(seriesEnd == null)
            return new BookingRequest(classroomId, lecturerId, type, title, date, startTime, endTime);

        return new BookingRequest(classroomId, lecturerId, type, title, date, startTime, endTime, seriesEnd);
    }

    /**
     * @brief Mostra gli errori di validazione sotto il campo corrispondente
     * 
     * Gli errori con chiave `Field.GENERAL`, o riferiti a campi che il modulo non contiene,
     * sono mostrati nell'etichetta in fondo al modulo.
     * 
     * @param[in] e Eccezione contenente la mappa degli errori riscontrati
     */
    private void showErrors(ValidationException e)
    {
        e.getErrors().forEach((field, text) -> errorLabels.getOrDefault(field, generalError).setText(text));
        ViewLoader.fitWindow(generalError);
    }

    /**
     * @brief Mostra in un dialogo il conflitto rilevato e la prenotazione esistente che lo causa
     * @param[in] e Eccezione con il motivo del conflitto e la prenotazione esistente
     */
    private void showConflict(ConflictException e)
    {
        Booking existing = e.getExisting();
        String description = editing == null ? "Nessuna prenotazione è stata registrata." : "Nessuna modifica è stata applicata.";

        StringBuilder message = new StringBuilder(description);
        message.append("\nData: ").append(existing.getDate().format(DATE));
        message.append("\nOrario: ").append(existing.getStartTime().format(TIME)).append(" – ").append(existing.getEndTime().format(TIME));
        message.append("\nConflitto: ").append(e.getMessage());
        message.append("\nAttività esistente: ").append(existing.getTitle());
        message.append("\nAula: ").append(classroomCode(existing.getClassroomId()));
        message.append("\nDocente: ").append(lecturerName(existing.getLecturerId()));

        Dialogs.error(window(), message.toString());
    }

    /** @brief Crea una card selezionabile per ogni tipo di attività, colorata secondo il tipo */
    private void buildTypeCards()
    {
        for(ActivityType type : ActivityType.values())
        {
            Region swatch = new Region();
            swatch.getStyleClass().add("type-swatch");

            Label name = new Label(type.getLabel());
            name.getStyleClass().add("type-name");

            HBox header = new HBox(swatch, name);
            header.getStyleClass().add("type-header");

            Label description = new Label(describe(type));
            description.getStyleClass().add("type-description");

            VBox content = new VBox(header, description);
            content.getStyleClass().add("type-content");

            ToggleButton card = new ToggleButton();
            card.setGraphic(content);
            card.setUserData(type);
            card.setToggleGroup(typeGroup);
            card.setMaxWidth(Double.MAX_VALUE);
            card.getStyleClass().addAll("type-card", "type-" + type.name().toLowerCase(Locale.ROOT));
            HBox.setHgrow(card, Priority.ALWAYS);

            typeCards.getChildren().add(card);
        }
    }

    /**
     * @brief Restituisce la descrizione breve di un tipo di attività, mostrata sotto il nome nella card
     *
     * @param[in] type Tipo di attività
     *
     * @return Descrizione del tipo
     */
    private static String describe(ActivityType type)
    {
        return switch(type)
        {
            case LECTURE -> "Corso o esercitazione";
            case EXAM    -> "Prova scritta o orale";
            case SEMINAR -> "Incontro o conferenza";
            case LAB     -> "Attività pratica";
            case OTHER   -> "Riunioni e altro";
        };
    }

    /**
     * @brief Mostra nel selettore degli orari le fasce già occupate dall'aula o dal docente nella data scelta
     * 
     * Una fascia è occupata se una prenotazione attiva, cioè non ancora conclusa, impegna l'aula o il docente scelti:
     * sono gli stessi criteri usati da `ConflictChecker` alla conferma.
     * In modifica la prenotazione stessa è esclusa, altrimenti la sua fascia risulterebbe occupata.
     * Senza data, o senza né aula né docente, non è segnalata alcuna fascia.
     */
    private void updateBusySlots()
    {
        Classroom classroom = classroomBox.getValue();
        Lecturer lecturer = lecturerBox.getValue();
        LocalDate date = datePicker.getValue();

        if(date == null || (classroom == null && lecturer == null))
        {
            timePicker.setBusySlots(List.of());
            return;
        }

        LocalDateTime now = LocalDateTime.now(clock);

        timePicker.setBusySlots(bookingService.getBetween(date, date).stream()
            .filter(booking -> editing == null || !booking.getId().equals(editing.getId()))
            .filter(booking -> !booking.isConcluded(now))
            .filter(booking -> (classroom != null && booking.getClassroomId().equals(classroom.getId())) || (lecturer != null && booking.getLecturerId().equals(lecturer.getId())))
            .toList());
    }


    /** @brief Svuota e nasconde tutte le etichette di errore del modulo */
    private void clearErrors()
    {
        errorLabels.values().forEach(label -> label.setText(""));
        ViewLoader.fitWindow(generalError);
    }

    /**
     * @brief Restituisce la data dell'ultima occorrenza della serie di una prenotazione
     *
     * @param[in] booking Prenotazione appartenente a una serie
     * 
     * @return Data dell'ultima occorrenza
     */
    private LocalDate lastOccurrenceDate(Booking booking)
    {
        return bookingService.getAll().stream().filter(other -> booking.getSeriesId().equals(other.getSeriesId())).map(Booking::getDate).max(Comparator.naturalOrder()).orElse(booking.getDate());
    }

    /**
     * @brief Restituisce il codice dell'aula con l'identificativo indicato
     *
     * @param[in] classroomId Identificativo interno dell'aula
     * 
     * @return Codice dell'aula oppure l'identificativo se l'aula non è nell'elenco
     */
    private String classroomCode(String classroomId)
    {
        return classroomBox.getItems().stream().filter(classroom -> classroom.getId().equals(classroomId)).map(Classroom::getCode).findFirst().orElse(classroomId);
    }

    /**
     * @brief Restituisce cognome e nome del docente con l'identificativo indicato
     *
     * @param[in] lecturerId Identificativo interno del docente
     * 
     * @return Il nome completo del docente oppure l'identificativo se il docente non è nell'elenco
     */
    private String lecturerName(String lecturerId)
    {
        return lecturerBox.getItems().stream().filter(lecturer -> lecturer.getId().equals(lecturerId)).map(Lecturer::getFullName).findFirst().orElse(lecturerId);
    }

    /**
     * @brief Restituisce la finestra del modulo, proprietaria del dialogo
     * @return Finestra del modulo
     */
    private Window window()
    {
        return titleField.getScene().getWindow();
    }
}