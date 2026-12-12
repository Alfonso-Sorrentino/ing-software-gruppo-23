/**
 * @file LecturerController.java
 * @brief Definisce il controller della vista per la gestione dei docenti.
 */
package it.unisa.diem.softeng.group23.controller;

import java.util.List;

import it.unisa.diem.softeng.group23.exception.AppException;
import it.unisa.diem.softeng.group23.model.Lecturer;
import it.unisa.diem.softeng.group23.service.LecturerService;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Window;
import javafx.scene.input.KeyCode;
import javafx.beans.property.SimpleStringProperty;

/**
 * @class LecturerController
 * @brief Controller della vista per la gestione dei docenti, fornito di campo di ricerca
 * 
 * Coordina la visualizzazione della tabella dei docenti e la relativa ricerca testuale per cognome o email. 
 * Avvia l'inserimento, la modifica e la cancellazione dei docenti delegando i moduli a `LecturerFormController`.
 * 
 * Dopo un'operazione non aggiorna la tabella da sé: la modifica salvata viene notificata
 * a `MainController`, che invoca `refresh()` su tutte le aree.
 *
 * @see LecturerService
 * @see LecturerFormController
 * @see MainController
 */
public class LecturerController
{
    private final LecturerService lecturerService;                  ///< Servizio da cui si leggono, si cercano e si eliminano i docenti

    @FXML private TextField searchField;                            ///< Campo di testo per il filtraggio e la ricerca dei docenti
    @FXML private Label countLabel;                                 ///< Numero di docenti mostrati
    @FXML private Button editButton;                                ///< Pulsante di modifica
    @FXML private Button deleteButton;                              ///< Pulsante di cancellazione
    
    @FXML private TableView<Lecturer> table;                        ///< Tabella per la visualizzazione dell'elenco dei docenti registrati
    @FXML private TableColumn<Lecturer, String> lastNameColumn;     ///< Colonna del cognome
    @FXML private TableColumn<Lecturer, String> firstNameColumn;    ///< Colonna del nome
    @FXML private TableColumn<Lecturer, String> emailColumn;        ///< Colonna dell'e-mail 


    /**
     * @brief Crea il controller con le dipendenze necessarie
     * 
     * @param[in] lecturerService Servizio dei docenti
     * 
     * @throws IllegalArgumentException Se almeno uno dei parametri forniti vale `null`
     */
    public LecturerController(LecturerService lecturerService)
    {
        if(lecturerService == null)
            throw new IllegalArgumentException("LecturerController dependencies cannot be null");

        this.lecturerService = lecturerService;
    }


    /*------------------METHODS------------------*/


    /**
     * @brief Prepara la vista dopo il caricamento del file FXML
     *
     * Invocato automaticamente da `FXMLLoader`. Imposta le colonne della tabella, collega
     * il doppio clic alla modifica e il tasto Canc alla cancellazione, collega a `refresh()`
     * le modifiche del campo di ricerca e mostra l'elenco iniziale dei docenti.
     */
    @FXML
    public void initialize()
    {
        lastNameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getLastName()));
        firstNameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFirstName()));
        emailColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));

        table.setRowFactory(t -> {
            TableRow<Lecturer> row = new TableRow<>();
            row.setOnMouseClicked(e -> {
                if(e.getClickCount() == 2 && !row.isEmpty())
                    onEdit();
            });
            return row;
        });

        table.setOnKeyPressed(e -> {
            if(e.getCode() == KeyCode.DELETE)
                onDelete();
        });

        editButton.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        deleteButton.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        
        searchField.textProperty().addListener((obs, oldText, newText) -> refresh());

        refresh();
    }

    /**
     * @brief Ricarica la tabella dei docenti applicando la ricerca corrente
     *
     * Invocato da `MainController` dopo ogni modifica salvata dell'archivio e a ogni
     * modifica del campo di ricerca. 
     * Con il campo vuoto mostra tutti i docenti altrimenti mostra quelli il cui cognome o 
     * la cui e-mail contengono il testo inserito, senza distinguere maiuscole e minuscole.
     */
    public void refresh()
    {
        String text = searchField.getText();
        boolean filtering = text != null && !text.isBlank();

        List<Lecturer> lecturers = lecturerService.search(searchField.getText());

        table.setPlaceholder(new Label(filtering ? "Nessun docente corrisponde alla ricerca" : "Nessun docente registrato"));
        table.getItems().setAll(lecturers);

        countLabel.setText(lecturers.size() + (lecturers.size() == 1 ? " docente" : " docenti"));
    }

    /** @brief Apre il modulo di dialogo per l'inserimento di un nuovo docente. */
    @FXML
    public void onNew()
    {
        ViewLoader.<LecturerFormController>openModal("LecturerFormView.fxml", window(), c -> { });
    }

    /** @brief Apre il modulo di dialogo per la modifica del docente attualmente selezionato nella tabella. */
    @FXML
    public void onEdit()
    {
        Lecturer lecturer = table.getSelectionModel().getSelectedItem();
        if(lecturer == null)
            return;

        ViewLoader.<LecturerFormController>openModal("LecturerFormView.fxml", window(), c -> c.setLecturer(lecturer));
    }

    /** @brief Elimina il docente attualmente selezionato previa verifica dei vincoli d'integrità referenziale
     * 
     * Se il docente ha prenotazioni attive la cancellazione è rifiutata con un messaggio che ne
     * indica il numero. Altrimenti chiede conferma e, se l'operatore conferma, elimina il docente
     * insieme alle sue prenotazioni concluse. Gli errori del servizio sono mostrati in una
     * finestra di dialogo.
     */
    @FXML
    public void onDelete()
    {
        Lecturer lecturer = table.getSelectionModel().getSelectedItem();
        if(lecturer == null)
            return;

        int active = lecturerService.countActiveBookings(lecturer.getId());
        if(active > 0)
        {
            String errorMessage = "Il docente " + lecturer.getFullName() + " ha " + (active == 1 ? "1 prenotazione attiva" : active + " prenotazioni attive") + " e non può essere eliminato.";
            Dialogs.error(window(), errorMessage);
            return;
        }

        if(!Dialogs.confirmDeletion(window(), "Eliminare il docente " + lecturer.getFullName() + "?"))
            return;

        try
        {
            lecturerService.delete(lecturer.getId());
        }
        catch(AppException e)
        {
            Dialogs.error(window(), e.getMessage());
        }
    }

    /** @brief Azzera il contenuto del campo di ricerca e ripristina la visualizzazione completa dei docenti. */
    @FXML
    public void onClearSearch()
    {
        searchField.clear();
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