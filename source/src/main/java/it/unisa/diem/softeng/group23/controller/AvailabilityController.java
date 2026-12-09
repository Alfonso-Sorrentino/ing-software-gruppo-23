/**
 * @file AvailabilityController.java
 * @brief Controller del modulo per la ricerca delle aule disponibili
 */

package it.unisa.diem.softeng.group23.controller;

import it.unisa.diem.softeng.group23.exception.Field;
import it.unisa.diem.softeng.group23.exception.ValidationException;
import it.unisa.diem.softeng.group23.model.Classroom;
import it.unisa.diem.softeng.group23.model.Constraints;
import it.unisa.diem.softeng.group23.service.BookingService;
import it.unisa.diem.softeng.group23.service.LecturerService;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.converter.LocalDateStringConverter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.Map;

/**
 * @class AvailabilityController
 * @brief Controller del modulo "Cerca aule disponibili"
 *
 * È una finestra di dialogo aperta da `BookingController`.
 * L'operatore sceglie la data e la fascia oraria e avvia esplicitamente la ricerca. Il controller invoca
 * `BookingService.findAvailableClassrooms()` e mostra in tabella le aule libere, ordinate per codice.
 * Un elenco vuoto è accompagnato da un messaggio. La ricerca considera solo l'aula, non il docente.
 *
 * Selezionata un'aula, il comando "Prenota l'aula selezionata" apre il modulo di prenotazione
 * con aula, data e fascia già proposte. I dati proposti restano modificabili e il controllo dei 
 * conflitti è comunque eseguito alla conferma della prenotazione.
 *
 * Gli errori sulla fascia oraria sono mostrati sotto il campo interessato e il modulo resta aperto.
 *
 * @see BookingService
 * @see BookingFormController
 * @see BookingController
 */
public class AvailabilityController
{
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");   ///< Formato della data nel campo

    private final BookingService bookingService;                    ///< Servizio per la ricerca delle aule disponibili
    private final LecturerService lecturerService;                  ///< Servizio per verificare che sia registrato almeno un docente
    private Map<Field, Label> errorLabels;                          ///< Etichette di errore, associate al campo a cui si riferiscono
    
    @FXML private DatePicker datePicker;                            ///< Selettore della data
    @FXML private ComboBox<LocalTime> startBox;                     ///< Lista degli orari di inizio ammessi
    @FXML private ComboBox<LocalTime> endBox;                       ///< Lista degli orari di fine ammessi
    
    @FXML private TableView<Classroom> table;                       ///< Tabella delle aule libere nella fascia cercata
    @FXML private TableColumn<Classroom, String> codeColumn;        ///< Colonna del codice
    @FXML private TableColumn<Classroom, String> nameColumn;        ///< Colonna del nome
    @FXML private TableColumn<Classroom, String> buildingColumn;    ///< Colonna dell'edificio
    @FXML private TableColumn<Classroom, String> floorColumn;       ///< Colonna del piano
    @FXML private TableColumn<Classroom, String> capacityColumn;    ///< Colonna della capienza

    @FXML private Button bookButton;                                ///< Tasto per la prenotazione rapida dell'aula

    @FXML private Label dateError;                                  ///< Etichetta di errore della data
    @FXML private Label startError;                                 ///< Etichetta di errore dell'ora di inizio
    @FXML private Label endError;                                   ///< Etichetta di errore dell'ora di fine


    /**
     * @brief Crea un nuovo controllore di disponibilità
     *
     * @param[in] bookingService  Servizio per la ricerca delle aule disponibili
     * @param[in] lecturerService Servizio per verificare che sia registrato almeno un docente
     * 
     * @throws IllegalArgumentException Se almeno uno dei parametri forniti vale `null`
     */
    public AvailabilityController(BookingService bookingService, LecturerService lecturerService)
    {
        if(bookingService == null || lecturerService == null)
            throw new IllegalArgumentException("AvailabilityController dependencies cannot be null");

        this.bookingService = bookingService;
        this.lecturerService = lecturerService;
    }


    /*------------------METHODS------------------*/


    /**
     * @brief Prepara il modulo dopo il caricamento del file FXML
     *
     * Riempie le liste degli orari di inizio e di fine con le fasce da `Constraints.OPENING_TIME`
     * a `Constraints.CLOSING_TIME`, con passi di `Constraints.SLOT_MINUTES`, e collega le colonne 
     * della tabella ai dati delle aule. 
     * Il comando "Prenota l'aula selezionata" è abilitato solo in presenza di una riga selezionata.
     */
    @FXML
    public void initialize()
    {
        datePicker.setConverter(new LocalDateStringConverter(DATE, DATE));
        datePicker.setEditable(false);

        for(LocalTime time = Constraints.OPENING_TIME; time.isBefore(Constraints.CLOSING_TIME); time = time.plusMinutes(Constraints.SLOT_MINUTES))
        {
            startBox.getItems().add(time);
            endBox.getItems().add(time.plusMinutes(Constraints.SLOT_MINUTES));
        }

        codeColumn.setCellValueFactory(row -> new SimpleStringProperty(row.getValue().getCode()));
        nameColumn.setCellValueFactory(row -> new SimpleStringProperty(row.getValue().getName()));
        buildingColumn.setCellValueFactory(row -> new SimpleStringProperty(row.getValue().getBuilding()));
        floorColumn.setCellValueFactory(row -> new SimpleStringProperty(String.valueOf(row.getValue().getFloor())));
        capacityColumn.setCellValueFactory(row -> new SimpleStringProperty(String.valueOf(row.getValue().getCapacity())));

        table.setPlaceholder(new Label("Scegli data e fascia oraria e premi \"Cerca\""));
        bookButton.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());

        errorLabels = Map.of(
            Field.DATE,        dateError,
            Field.START_TIME,  startError,
            Field.END_TIME,    endError
        );

        for(Label label : errorLabels.values())
        {
            label.visibleProperty().bind(label.textProperty().isNotEmpty());
            label.managedProperty().bind(label.visibleProperty());
        }

        clearErrors();
    }

    /**
     * @brief Cerca le aule libere nella fascia indicata
     *
     * Legge data, ora di inizio e ora di fine. Se un valore manca lo segnala sotto il campo,
     * senza invocare il servizio. Altrimenti invoca `BookingService.findAvailableClassrooms()` e
     * mostra in tabella le aule libere, ordinate per codice, oppure un messaggio se non ce ne sono.
     * Se la fascia non rispetta i vincoli l'errore è mostrato sul campo interessato e il modulo resta aperto.
     */
    @FXML
    public void onSearch()
    {
        clearErrors();
        table.getItems().clear();

        LocalDate date = datePicker.getValue();
        LocalTime startTime = startBox.getValue();
        LocalTime endTime = endBox.getValue();

        Map<Field, String> errors = new EnumMap<>(Field.class);
        if(date == null)
            errors.put(Field.DATE, "Scegliere la data");

        if(startTime == null)
            errors.put(Field.START_TIME, "Scegliere l'ora di inizio");
        
        if(endTime == null)
            errors.put(Field.END_TIME, "Scegliere l'ora di fine");

        try
        {
            if(!errors.isEmpty())
                throw new ValidationException(errors);

            table.getItems().setAll(bookingService.findAvailableClassrooms(date, startTime, endTime));
            table.setPlaceholder(new Label("Nessuna aula libera nella fascia indicata"));
        }
        catch(ValidationException e)
        {
            showErrors(e);
        }
    }

    /**
     * @brief Apre il modulo di prenotazione per l'aula selezionata
     *
     * Se non è registrato alcun docente mostra un errore e non apre il modulo.
     * Altrimenti apre `BookingFormView` con `ViewLoader.openModal()` e invoca
     * `BookingFormController.prefill()` con l'aula selezionata e la data e la fascia cercate.
     */
    @FXML
    public void onBook()
    {
        if(lecturerService.getAll().isEmpty())
        {
            Dialogs.error(window(), "Nessun docente registrato: inserire almeno un docente prima di prenotare un'aula.");
            return;
        }

        Classroom classroom = table.getSelectionModel().getSelectedItem();
        ViewLoader.<BookingFormController>openModal("BookingFormView.fxml", window(), bookingForm -> bookingForm.prefill(classroom, datePicker.getValue(), startBox.getValue(), endBox.getValue()));
        
        onSearch();
    }

    /**
     * @brief Chiude il modulo senza altre azioni
     */
    @FXML
    public void onClose()
    {
        ((Stage) window()).close();
    }

    /**
     * @brief Mostra gli errori di validazione sotto il campo corrispondente
     *
     * Un errore non riferito a data, inizio o fine è mostrato in una finestra di dialogo,
     * perché il modulo non ha un'etichetta per gli errori generali.
     *
     * @param[in] e Eccezione con gli errori da mostrare
     */
    private void showErrors(ValidationException e)
    {
        e.getErrors().forEach((field, text) -> {
            Label label = errorLabels.get(field);
    
            if(label != null)
                label.setText(text);
            else
                Dialogs.error(window(), text);
        });
    }

    /** @brief Nasconde tutte le etichette di errore */
    private void clearErrors()
    {
        errorLabels.values().forEach(label -> label.setText(""));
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