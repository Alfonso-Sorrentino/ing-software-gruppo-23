/**
 * @file ClassroomController.java
 * @brief Definisce il controller della vista per la gestione delle aule.
 */

package it.unisa.diem.softeng.group23.controller;

import it.unisa.diem.softeng.group23.exception.AppException;
import it.unisa.diem.softeng.group23.exception.Field;
import it.unisa.diem.softeng.group23.exception.ValidationException;
import it.unisa.diem.softeng.group23.model.Classroom;
import it.unisa.diem.softeng.group23.service.ClassroomService;

import java.util.List;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.stage.Window;

import javafx.beans.property.SimpleStringProperty;

/**
 * @class ClassroomController
 * @brief Controller della vista per la gestione delle aule, fornito di filtri di ricerca
 * 
 * Coordina la visualizzazione della tabella delle aule e la relativa ricerca tramite filtri per nome,
 * codice e capienza minima. Avvia l'inserimento, la modifica e la cancellazione delle aule delegando i
 * moduli a `ClassroomFormController`.
 *
 * Dopo un'operazione non aggiorna la tabella da sé: la modifica salvata viene notificata
 * a `MainController`, che invoca `refresh()` su tutte le aree.
 * 
 * @see ClassroomService
 * @see ClassroomFormController
 * @see MainController
 */
public class ClassroomController
{
    private final ClassroomService classroomService;                ///< Servizio da cui si leggono, si cercano e si eliminano le aule
    
    @FXML private TableView<Classroom> table;                       ///< Tabella per la visualizzazione dell'elenco delle aule registrate
    @FXML private TextField nameFilter;                             ///< Campo di testo per il filtraggio delle aule in base al nome
    @FXML private TextField codeFilter;                             ///< Campo di testo per il filtraggio delle aule in base al codice
    @FXML private TextField minCapacityFilter;                      ///< Campo di testo per il filtraggio delle aule in base alla capienza minima
    @FXML private Label filterError;                                ///< Messaggio di errore sui filtri, nascosto se i filtri sono validi
    @FXML private Label countLabel;                                 ///< Numero di aule mostrate
    @FXML private Button editButton;                                ///< Pulsante di modifica, abilitato solo con una riga selezionata
    @FXML private Button deleteButton;                              ///< Pulsante di cancellazione, abilitato solo con una riga selezionata

    @FXML private TableColumn<Classroom, String> codeColumn;        ///< Colonna del codice
    @FXML private TableColumn<Classroom, String> nameColumn;        ///< Colonna del nome
    @FXML private TableColumn<Classroom, String> buildingColumn;    ///< Colonna dell'edificio
    @FXML private TableColumn<Classroom, String> floorColumn;       ///< Colonna del piano
    @FXML private TableColumn<Classroom, String> capacityColumn;    ///< Colonna della capienza
    

    /**
     * @brief Crea il controller con le dipendenze necessarie
     * 
     * @param[in] classroomService Servizio delle aule
     * 
     * @throws IllegalArgumentException Se almeno uno dei parametri forniti vale `null`
     */
    public ClassroomController(ClassroomService classroomService)
    {
        if (classroomService == null)
            throw new IllegalArgumentException("ClassroomController dependencies cannot be null");

        this.classroomService = classroomService;
    }


    /*------------------METHODS------------------*/


    /**
     * @brief Prepara la vista dopo il caricamento del file FXML
     *
     * Invocato automaticamente da FXMLLoader. Imposta le colonne della tabella, collega
     * il doppio clic alla modifica e il tasto Canc alla cancellazione, collega a `refresh()`
     * le modifiche dei filtri e mostra l'elenco iniziale delle aule.
     */
    @FXML
    public void initialize()
    {
        codeColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCode()));
        nameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        buildingColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBuilding()));
        floorColumn.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getFloor())));
        capacityColumn.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getCapacity())));

        table.setRowFactory(t -> {
            TableRow<Classroom> row = new TableRow<>();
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

        filterError.visibleProperty().bind(filterError.textProperty().isNotEmpty());
        filterError.managedProperty().bind(filterError.visibleProperty());

        nameFilter.textProperty().addListener((obs, oldValue, newValue) -> refresh());
        codeFilter.textProperty().addListener((obs, oldValue, newValue) -> refresh());
        minCapacityFilter.textProperty().addListener((obs, oldValue, newValue) -> refresh());

        refresh();
    }

    /**
     * @brief Ricarica la tabella delle aule applicando i filtri correnti
     *
     * Invocato da `MainController` dopo ogni modifica salvata dell'archivio e a ogni
     * modifica dei filtri da parte dell'operatore. 
     * Senza filtri mostra tutte le aule ordinate per codice (UC-04), altrimenti quelle che
     * soddisfano tutti i criteri inseriti (UC-05).
     * Con una capienza minima non valida segnala l'errore e non esegue la ricerca: la tabella
     * resta quella precedente.
     */
    public void refresh()
    {
        filterError.setText("");

        String name = nameFilter.getText().trim();
        String code = codeFilter.getText().trim();

        Integer minCapacity;
        try
        {
            minCapacity = parseMinCapacity();
        }
        catch(NumberFormatException e)
        {
            filterError.setText("La capienza minima deve essere un numero intero");
            return;
        }

        boolean filtering = !name.isEmpty() || !code.isEmpty() || minCapacity != null;
        List<Classroom> classrooms;

        if(!filtering) 
            classrooms = classroomService.getAll();
        else
        {
            try
            {
                classrooms = classroomService.search(name, code, minCapacity);
            }
            catch(ValidationException e)
            {
                filterError.setText(e.getErrors().getOrDefault(Field.CAPACITY, e.getMessage()));
                return;
            }
        }

        table.setPlaceholder(new Label(filtering ? "Nessuna aula corrisponde ai criteri di ricerca" : "Nessuna aula registrata: usa «Nuova aula» per inserirne una"));
        table.getItems().setAll(classrooms);

        countLabel.setText(classrooms.size() + (classrooms.size() == 1 ? " aula" : " aule"));
    }

    /** @brief Apre il modulo di dialogo per l'inserimento di una nuova aula. */
    @FXML
    public void onNew()
    {
        ViewLoader.<ClassroomFormController>openModal("ClassroomFormView.fxml", window(), c -> { });
    }

    /** @brief Apre il modulo di dialogo per la modifica dell'aula attualmente selezionata nella tabella. */
    @FXML
    public void onEdit()
    {
        Classroom classroom = table.getSelectionModel().getSelectedItem();
        if(classroom == null)
            return;

        ViewLoader.<ClassroomFormController>openModal("ClassroomFormView.fxml", window(), c -> c.setClassroom(classroom));
    }

    /**
     * @brief Elimina l'aula attualmente selezionata previa verifica dei vincoli d'integrità.
     *
     * Se l'aula ha prenotazioni attive la cancellazione è rifiutata con un messaggio che ne
     * indica il numero. Altrimenti chiede conferma e, se l'operatore conferma, elimina l'aula
     * insieme alle sue prenotazioni concluse. Gli errori del servizio sono mostrati in una
     * finestra di dialogo.
     */
    @FXML
    public void onDelete()
    {
        Classroom classroom = table.getSelectionModel().getSelectedItem();
        if(classroom == null)
            return;

        int active = classroomService.countActiveBookings(classroom.getId());
        if(active > 0)
        {
            String errorMessage = "L'aula " + classroom.getCode() + " ha " + (active == 1 ? "1 prenotazione attiva" : active + " prenotazioni attive") + " e non può essere eliminata.";
            Dialogs.error(window(), errorMessage);
            return;
        }

        if(!Dialogs.confirmDeletion(window(), "Eliminare l'aula " + classroom.getCode() + "? Verranno eliminate anche le sue prenotazioni concluse."))
            return;

        try
        {
            classroomService.delete(classroom.getId());
        }
        catch(AppException e)
        {
            Dialogs.error(window(), e.getMessage());
        }
    }

    /** @brief Azzera il contenuto di tutti i campi dei filtri di ricerca e ripristina la vista completa. */
    @FXML
    public void onClearFilters()
    {
        minCapacityFilter.clear();
        nameFilter.clear();
        codeFilter.clear();
    }

    /**
     * @brief Legge e converte il valore numerico della capienza minima inserito nel relativo filtro
     * 
     * @throws NumberFormatException Se il campo non contiene un numero intero
     * 
     * @return Il valore intero della capienza minima come Integer, oppure null se il campo è vuoto.
     */
    private Integer parseMinCapacity()
    {
        String text = minCapacityFilter.getText().trim();
        if (text.isEmpty())
            return null;

        return Integer.valueOf(text);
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