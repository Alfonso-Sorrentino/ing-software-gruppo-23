/**
 * @file BookingFormController.java
 * @brief Definisce il controller del modulo per l'inserimento e la modifica delle prenotazioni
 */
package it.unisa.diem.softeng.group23.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import it.unisa.diem.softeng.group23.exception.AppException;
import it.unisa.diem.softeng.group23.exception.ConflictException;
import it.unisa.diem.softeng.group23.exception.ConflictKind;
import it.unisa.diem.softeng.group23.exception.Field;
import it.unisa.diem.softeng.group23.exception.ValidationException;
import it.unisa.diem.softeng.group23.input.BookingRequest;
import it.unisa.diem.softeng.group23.model.ActivityType;
import it.unisa.diem.softeng.group23.model.Booking;
import it.unisa.diem.softeng.group23.model.Classroom;
import it.unisa.diem.softeng.group23.model.Lecturer;
import it.unisa.diem.softeng.group23.service.BookingService;
import it.unisa.diem.softeng.group23.service.ClassroomService;
import it.unisa.diem.softeng.group23.service.LecturerService;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.StringConverter;

/**
 * @brief Modulo per l'inserimento e la modifica di una prenotazione singola o ricorrente
 */
public class BookingFormController
{
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy"); ///< Formato delle date nei messaggi
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");      ///< Formato degli orari nei messaggi

    private final BookingService bookingService;             ///< Servizio per inserimento, modifica e anteprima delle prenotazioni
    private final ClassroomService classroomService;         ///< Servizio da cui ottenere l'elenco delle aule
    private final LecturerService lecturerService;           ///< Servizio da cui ottenere l'elenco dei docenti

    private final ToggleGroup typeGroup = new ToggleGroup(); ///< Gruppo delle card del tipo di attività

    private Map<Field, Label> errorLabels;                   ///< Mappa associativa tra i campi del modulo e le relative etichette per la visualizzazione degli errori
    private Booking editing;                                 ///< Istanza della prenotazione oggetto di modifica, oppure null in caso di nuova creazione
    private SeriesChoice scope;                              ///< Ambito della modifica da applicare alla serie, oppure null se non riguarda una serie
    private ActivityType selectedType;                       ///< Tipo di attività selezionato mediante le card, oppure null
         
    @FXML private Label formTitle;                           ///< Titolo del modulo (Nuova prenotazione / Modifica prenotazione)
    @FXML private ComboBox<Classroom> classroomBox;          ///< Menu a discesa per la selezione dell'aula
    @FXML private ComboBox<Lecturer> lecturerBox;            ///< Menu a discesa per la selezione del docente responsabile
    @FXML private HBox typeCards;                            ///< Contenitore delle card per la selezione del tipo di attività
    @FXML private TextField titleField;                      ///< Campo di testo per la denominazione della prenotazione
    @FXML private DatePicker datePicker;                     ///< Componente per la selezione della data della prenotazione
    @FXML private TimeRangePicker timePicker;                ///< Componente per la selezione della fascia oraria (inizio e fine)
    @FXML private CheckBox recurringCheck;                   ///< Casella di spunta per indicare se la prenotazione è ricorrente
    @FXML private DatePicker seriesEndPicker;                ///< Componente per la selezione della data di termine della serie
    @FXML private Button confirmButton;                      ///< Pulsante di conferma del modulo
         
    @FXML private Label classroomError;                      ///< Etichetta di errore del campo aula
    @FXML private Label lecturerError;                       ///< Etichetta di errore del campo docente
    @FXML private Label typeError;                           ///< Etichetta di errore del tipo di attività
    @FXML private Label titleError;                          ///< Etichetta di errore della denominazione
    @FXML private Label dateError;                           ///< Etichetta di errore della data
    @FXML private Label startError;                          ///< Etichetta di errore dell'ora di inizio
    @FXML private Label endError;                            ///< Etichetta di errore dell'ora di fine
    @FXML private Label seriesEndError;                      ///< Etichetta di errore della data di termine
    @FXML private Label generalError;                        ///< Etichetta per gli errori non legati a un singolo campo


    /**
     * @brief Crea il controller con i servizi necessari al modulo
     *
     * @param[in] bookingService Servizio delle prenotazioni
     * @param[in] classroomService Servizio delle aule, usato per popolare il menu delle aule
     * @param[in] lecturerService Servizio dei docenti, usato per popolare il menu dei docenti
     */
    public BookingFormController(BookingService bookingService, ClassroomService classroomService,
                                 LecturerService lecturerService)
    {
        this.bookingService = bookingService;
        this.classroomService = classroomService;
        this.lecturerService = lecturerService;
    }

    /**
     * @brief Inizializza i componenti del modulo dopo il caricamento del file FXML
     *
     * Popola i menu e le card del tipo di attività, collega la ricorrenza alla data di termine
     * e prepara le etichette di errore
     */
    @FXML
    public void initialize()
    {
        classroomBox.getItems().setAll(classroomService.getAll());

        lecturerBox.getItems().setAll(lecturerService.getAll());
        lecturerBox.setConverter(new StringConverter<Lecturer>()
        {
            @Override
            public String toString(Lecturer l)
            {
                return l == null ? "" : l.getFullName() + " (" + l.getEmail() + ")";
            }

            @Override
            public Lecturer fromString(String string)
            {
                return null;
            }
        });

        buildTypeCards();

        seriesEndPicker.disableProperty().bind(recurringCheck.selectedProperty().not());
        recurringCheck.selectedProperty().addListener((obs, oldValue, newValue) ->
        {
            if (!newValue)
                seriesEndPicker.setValue(null);
        });

        errorLabels = new EnumMap<>(Field.class);
        errorLabels.put(Field.CLASSROOM, classroomError);
        errorLabels.put(Field.LECTURER, lecturerError);
        errorLabels.put(Field.TYPE, typeError);
        errorLabels.put(Field.TITLE, titleError);
        errorLabels.put(Field.DATE, dateError);
        errorLabels.put(Field.START_TIME, startError);
        errorLabels.put(Field.END_TIME, endError);
        errorLabels.put(Field.SERIES_END, seriesEndError);
        errorLabels.put(Field.GENERAL, generalError);
        clearErrors();
    }

    /**
     * @brief Precompila i campi del modulo con i dati dell'aula, della data e della fascia oraria specificate
     * 
     * Utilizzato principalmente quando si crea una prenotazione a partire dalla ricerca di disponibilità delle aule
     * 
     * @param[in] classroom L'aula da impostare inizialmente nel menu a discesa
     * @param[in] date La data da impostare nel selettore temporale
     * @param[in] startTime L'orario di inizio della prenotazione
     * @param[in] endTime L'orario di fine della prenotazione
     */
    public void prefill(Classroom classroom, LocalDate date, LocalTime startTime, LocalTime endTime)
    {
        if (classroom != null)
            classroomBox.getItems().stream()
                        .filter(c -> c.getId().equals(classroom.getId()))
                        .findFirst()
                        .ifPresent(classroomBox::setValue);

        datePicker.setValue(date);
        timePicker.startTimeProperty().set(startTime);
        timePicker.endTimeProperty().set(endTime);
    }

    /**
     * @brief Imposta la prenotazione esistente da modificare e il relativo ambito di intervento sulla serie
     * 
     * Con ambito THIS_AND_FOLLOWING la ricorrenza resta attiva e la data di termine è
     * precompilata con l'ultima occorrenza della serie. Negli altri casi la ricorrenza
     * non è modificabile
     * 
     * @param[in] booking Istanza della prenotazione da sottoporre a modifica
     * @param[in] scope L'ambito della modifica da applicare sulla serie ricorrente (es. sola istanza o tutta la serie)
     */
    public void setBooking(Booking booking, SeriesChoice scope)
    {
        this.editing = booking;
        this.scope = scope;

        formTitle.setText("Modifica prenotazione");
        confirmButton.setText("Salva modifiche");

        classroomBox.getItems().stream()
                    .filter(c -> c.getId().equals(booking.getClassroomId()))
                    .findFirst()
                    .ifPresent(classroomBox::setValue);

        lecturerBox.getItems().stream()
                   .filter(l -> l.getId().equals(booking.getLecturerId()))
                   .findFirst()
                   .ifPresent(lecturerBox::setValue);

        typeGroup.getToggles().stream()
                 .filter(t -> t.getUserData() == booking.getType())
                 .findFirst()
                 .ifPresent(typeGroup::selectToggle);

        titleField.setText(booking.getTitle());
        datePicker.setValue(booking.getDate());
        timePicker.startTimeProperty().set(booking.getStartTime());
        timePicker.endTimeProperty().set(booking.getEndTime());

        if (scope == SeriesChoice.THIS_AND_FOLLOWING && booking.isRecurring())
        {
            recurringCheck.setSelected(true);
            seriesEndPicker.setValue(lastOccurrenceDate(booking));
        }
        else
        {
            recurringCheck.setSelected(false);
        }
        recurringCheck.setDisable(true);
    }

    /** @brief Valida e conferma i dati inseriti nel modulo per procedere al salvataggio della prenotazione */
    @FXML
    public void onConfirm()
    {
        clearErrors();

        try
        {
            BookingRequest request = buildRequest();

            if (editing == null)
            {
                if (request.isRecurring())
                    bookingService.addRecurring(request);
                else
                    bookingService.addSingle(request);
            }
            else if (scope == SeriesChoice.THIS_AND_FOLLOWING)
            {
                List<Booking> preview = bookingService.previewFollowing(editing.getId(), request);
                int replaced = bookingService.countFollowing(editing.getId());

                String message = "Verranno sostituite " + replaced + " occorrenze con "
                        + preview.size() + " nuove occorrenze.\nConfermare la modifica?";
                if (!Dialogs.confirm(window(), message))
                    return;

                bookingService.updateFollowing(editing.getId(), request);
            }
            else
            {
                bookingService.update(editing.getId(), request);
            }

            close();
        }
        catch (ValidationException e)
        {
            showErrors(e);
        }
        catch (ConflictException e)
        {
            showConflict(e);
        }
        catch (AppException e)
        {
            Dialogs.error(window(), e.getMessage());
        }
    }

    /** @brief Annulla l'operazione corrente di inserimento o modifica e chiude la finestra del modulo */
    @FXML
    public void onCancel()
    {
        close();
    }

    /**
     * @brief Costruisce un oggetto valore BookingRequest a partire dai valori attualmente inseriti nei campi del modulo
     * 
     * Una data non convertibile, o una data di termine mancante con la ricorrenza attiva,
     * è segnalata senza invocare il servizio
     * 
     * @return Una nuova istanza di BookingRequest popolata con i dati raccolti dall'interfaccia
     * @throws ValidationException Se una data non è convertibile o manca la data di termine della serie
     */
    private BookingRequest buildRequest() throws ValidationException
    {
        Map<Field, String> errors = new EnumMap<>(Field.class);

        LocalDate date = readDate(datePicker, Field.DATE, errors);

        LocalDate seriesEnd = null;
        if (recurringCheck.isSelected())
        {
            seriesEnd = readDate(seriesEndPicker, Field.SERIES_END, errors);
            if (seriesEnd == null && !errors.containsKey(Field.SERIES_END))
                errors.put(Field.SERIES_END, "Indicare la data di termine della serie");
        }

        if (!errors.isEmpty())
            throw new ValidationException(errors);

        Classroom classroom = classroomBox.getValue();
        Lecturer lecturer = lecturerBox.getValue();

        String classroomId = classroom == null ? null : classroom.getId();
        String lecturerId = lecturer == null ? null : lecturer.getId();
        String title = titleField.getText();
        LocalTime startTime = timePicker.startTimeProperty().get();
        LocalTime endTime = timePicker.endTimeProperty().get();

        if (seriesEnd == null)
            return new BookingRequest(classroomId, lecturerId, selectedType, title, date, startTime, endTime);

        return new BookingRequest(classroomId, lecturerId, selectedType, title, date, startTime, endTime, seriesEnd);
    }

    /**
     * @brief Mostra visivamente gli errori di validazione accanto ai rispettivi campi del modulo
     * 
     * Gli errori senza un'etichetta nel modulo sono mostrati in una finestra di dialogo
     * 
     * @param[in] e L'eccezione ValidationException contenente la mappa degli errori riscontrati
     */
    private void showErrors(ValidationException e)
    {
        Map<Label, String> texts = new LinkedHashMap<>();
        StringBuilder unplaced = new StringBuilder();

        for (Map.Entry<Field, String> entry : e.getErrors().entrySet())
        {
            Label label = errorLabels.get(entry.getKey());
            if (label != null)
                texts.merge(label, entry.getValue(), (a, b) -> a + "\n" + b);
            else
                unplaced.append(unplaced.length() > 0 ? "\n" : "").append(entry.getValue());
        }

        texts.forEach((label, text) ->
        {
            label.setText(text);
            label.setVisible(true);
            label.setManaged(true);
        });

        if (unplaced.length() > 0)
            Dialogs.error(window(), unplaced.toString());
    }

    /**
     * @brief Evidenzia e mostra all'utente il dettaglio del conflitto di aula o docente rilevato dal sistema
     * 
     * @param[in] e L'eccezione ConflictException contenente le informazioni sulla risorsa contesa e sulla prenotazione preesistente
     */
    private void showConflict(ConflictException e)
    {
        boolean classroomConflict = e.getKind() == ConflictKind.CLASSROOM;
        String reason = classroomConflict ? "Aula occupata" : "Docente impegnato";

        Label label = classroomConflict ? classroomError : lecturerError;
        label.setText(reason + " nella fascia indicata");
        label.setVisible(true);
        label.setManaged(true);

        Booking existing = e.getExisting();
        StringBuilder message = new StringBuilder("Prenotazione non registrata.\n\nConflitto rilevato:\n");
        message.append("Data: ").append(existing.getDate().format(DATE_FORMAT)).append('\n');
        message.append("Orario: ").append(existing.getStartTime().format(TIME_FORMAT));
        message.append("–").append(existing.getEndTime().format(TIME_FORMAT)).append('\n');
        message.append("Conflitto: ").append(reason).append('\n');
        message.append("Attività esistente: ").append(existing.getTitle()).append('\n');
        message.append("Aula: ").append(classroomCode(existing.getClassroomId())).append('\n');
        message.append("Docente: ").append(lecturerName(existing.getLecturerId()));

        if (recurringCheck.isSelected())
            message.append("\n\nNessuna occorrenza della serie è stata salvata.");

        Dialogs.error(window(), message.toString());
    }

    /** @brief Crea nel contenitore typeCards una card selezionabile per ogni tipo di attività */
    private void buildTypeCards()
    {
        for (ActivityType type : ActivityType.values())
        {
            ToggleButton card = new ToggleButton(type.getLabel());
            card.setUserData(type);
            card.setToggleGroup(typeGroup);
            card.getStyleClass().add("type-card");
            typeCards.getChildren().add(card);
        }

        typeGroup.selectedToggleProperty().addListener((obs, oldToggle, newToggle) ->
            selectedType = newToggle == null ? null : (ActivityType) newToggle.getUserData());
    }

    /** @brief Svuota e nasconde tutte le etichette di errore del modulo */
    private void clearErrors()
    {
        for (Label label : errorLabels.values())
        {
            label.setText("");
            label.setVisible(false);
            label.setManaged(false);
        }
    }

    /**
     * @brief Legge la data scritta in un DatePicker, segnalando i valori non convertibili
     *
     * @param[in] picker Il selettore da cui leggere la data
     * @param[in] field Il campo a cui associare l'eventuale errore
     * 
     * @param[inout] errors La mappa in cui registrare l'errore di conversione
     * 
     * @return La data letta, oppure null se il campo è vuoto o non convertibile
     */
    private LocalDate readDate(DatePicker picker, Field field, Map<Field, String> errors)
    {
        String text = picker.getEditor().getText();
        if (text == null || text.isBlank())
            return null;

        try
        {
            LocalDate date = picker.getConverter().fromString(text.trim());
            picker.setValue(date);
            return date;
        }
        catch (DateTimeParseException ex)
        {
            errors.put(field, "Data non valida: usare il formato GG/MM/AAAA");
            return null;
        }
    }

    /**
     * @brief Restituisce la data dell'ultima occorrenza della serie a cui appartiene la prenotazione
     *
     * @param[in] booking Una prenotazione appartenente a una serie
     * @return La data dell'ultima occorrenza
     */
    private LocalDate lastOccurrenceDate(Booking booking)
    {
        return bookingService.getAll().stream().filter(b -> booking.getSeriesId().equals(b.getSeriesId())).map(Booking::getDate).max(Comparator.naturalOrder()).orElse(booking.getDate());
    }

    /**
     * @brief Restituisce il codice dell'aula con l'identificativo indicato
     *
     * @param[in] classroomId Identificativo interno dell'aula
     * @return Il codice dell'aula, oppure l'identificativo se l'aula non è nell'elenco
     */
    private String classroomCode(String classroomId)
    {
        return classroomBox.getItems().stream().filter(c -> c.getId().equals(classroomId)).map(Classroom::getCode).findFirst().orElse(classroomId);
    }

    /**
     * @brief Restituisce cognome e nome del docente con l'identificativo indicato
     *
     * @param[in] lecturerId Identificativo interno del docente
     * @return Il nome completo del docente, oppure l'identificativo se il docente non è nell'elenco
     */
    private String lecturerName(String lecturerId)
    {
        return lecturerBox.getItems().stream().filter(l -> l.getId().equals(lecturerId)).map(Lecturer::getFullName).findFirst().orElse(lecturerId);
    }

    /**
     * @brief Restituisce la finestra del modulo, usata come proprietaria delle finestre di dialogo
     *
     * @return La finestra che contiene il modulo
     */
    private Window window()
    {
        return titleField.getScene().getWindow();
    }

    /** @brief Chiude la finestra del modulo */
    private void close()
    {
        ((Stage) window()).close();
    }
}