/**
 * @file LecturerFormController.java
 * @brief Controller del modulo di inserimento e modifica di un docente
 */

package it.unisa.diem.softeng.group23.controller;

import it.unisa.diem.softeng.group23.exception.AppException;
import it.unisa.diem.softeng.group23.exception.Field;
import it.unisa.diem.softeng.group23.exception.ValidationException;
import it.unisa.diem.softeng.group23.input.LecturerInput;
import it.unisa.diem.softeng.group23.model.Lecturer;
import it.unisa.diem.softeng.group23.service.LecturerService;

import java.util.Map;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.stage.Window;


/**
 * @class LecturerFormController
 * @brief Gestisce il modulo con cui l'operatore inserisce un nuovo docente o ne modifica uno esistente.
 *
 * Il modulo è aperto in una finestra modale da LecturerController
 * Se prima dell'apertura viene invocato setLecturer() il modulo è in
 * modalità di modifica, altrimenti in modalità di inserimento.
 *
 * Gli errori sui vincoli sono mostrati sotto i
 * campi interessati e il modulo resta aperto finché i dati non sono corretti o l'operatore
 * non annulla.
 *
 * @see LecturerService
 * @see LecturerController
 */
public class LecturerFormController
{
    private final LecturerService lecturerService;  ///< Servizio usato per inserire e modificare i docenti
    private Map<Field, Label> errorLabels;          ///< Etichette di errore mostrate sotto i campi, associate al campo a cui si riferiscono
    private Lecturer editing;                       ///< Docente in modifica. Vale null se il modulo è in modalità di inserimento

    @FXML private Label titleLabel;                 ///< Titolo del modulo
    @FXML private TextField emailField;             ///< Campo dell'e-mail istituzionale
    @FXML private TextField firstNameField;         ///< Campo del nome
    @FXML private TextField lastNameField;          ///< Campo del cognome

    @FXML private Label emailError;                 ///< Etichetta di errore dell'e-mail
    @FXML private Label firstNameError;             ///< Etichetta di errore del nome
    @FXML private Label lastNameError;              ///< Etichetta di errore del cognome
    @FXML private Label generalError;               ///< Etichetta per gli errori non legati a un singolo campo

    /**
     * @brief Crea il controller con le dipendenze necessarie
     * 
     * @param[in] lecturerService Servizio dei docenti
     * 
     * @throws IllegalArgumentException Se almeno uno dei parametri forniti vale `null`
     */
    public LecturerFormController(LecturerService lecturerService)
    {
        if(lecturerService == null)
            throw new IllegalArgumentException("LecturerFormController dependencies cannot be null");   
    
        this.lecturerService = lecturerService;
    }

    /**
     * @brief Prepara il modulo dopo il caricamento del file FXML
     *
     * Invocato automaticamente da FXMLLoader. Associa a ogni campo la relativa etichetta di
     * errore e la collega al proprio testo, così che sia visibile solo quando contiene un messaggio.
     * Il modulo parte in modalità di inserimento con i campi vuoti.
     */
    @FXML
    public void initialize()
    {
        titleLabel.setText("Nuovo docente");

        errorLabels = Map.of(
            Field.EMAIL,      emailError,
            Field.FIRST_NAME, firstNameError,
            Field.LAST_NAME,  lastNameError,
            Field.GENERAL,    generalError
        );

        for(Label label : errorLabels.values())
        {
            label.visibleProperty().bind(label.textProperty().isNotEmpty());
            label.managedProperty().bind(label.visibleProperty());
        }

        clearErrors();
    }

    /**
     * @brief Imposta il modulo in modalità di modifica del docente indicato
     *
     * Compila i campi con i dati attuali del docente, tutti restano modificabili.
     * Va invocato prima che la finestra sia mostrata, tramite il parametro init di
     * ViewLoader.openModal().
     *
     * @param[in] lecturer Docente da modificare
     */
    public void setLecturer(Lecturer lecturer)
    {
        editing = lecturer;

        titleLabel.setText("Modifica docente");
        emailField.setText(lecturer.getEmail());
        firstNameField.setText(lecturer.getFirstName());
        lastNameField.setText(lecturer.getLastName());
    }

    /**
     * @brief Salva i dati del modulo
     *
     * Popola i campi con buildInput() e invoca l'add o l'update in base all'azione che si sta compiendo, e chiude la finestra.
     * Le tabelle vengono aggiornate tramite la notifica di ArchiveStore
     *
     * Se i dati non sono validi o l'e-mail appartiene a un altro docente, mostra gli errori
     * con showErrors() e lascia il modulo aperto. 
     * Se il salvataggio dell'archivio fallisce, mostra l'errore con Dialogs.error() e lascia 
     * il modulo aperto con i dati inseriti.
     */
    @FXML
    public void onSave()
    {
        clearErrors();

        try
        {
            LecturerInput input = buildInput();

            if(editing == null)
                lecturerService.add(input);
            else
                lecturerService.update(editing.getId(), input);

            onCancel();
        }
        catch (ValidationException e)
        {
            showErrors(e);
        }
        catch (AppException e)
        {
            Dialogs.error(window(), e.getMessage());
        }
    }

    /**
     * @brief Chiude il modulo senza salvare
     * 
     * L'archivio non viene modificato.
     */
    @FXML
    public void onCancel()
    {
        ((Stage) window()).close();
    }

    /**
     * @brief Crea l'input del docente dai campi del modulo.
     *
     * I campi sono tutti testuali, quindi non serve alcuna conversione: i testi sono passati
     * così come sono inseriti e la loro verifica spetta a `LecturerValidator`.
     *
     * @return Input con i dati del modulo.
     */
    private LecturerInput buildInput()
    {
        return new LecturerInput(emailField.getText(), firstNameField.getText(), lastNameField.getText());
    }

    /**
     * @brief Mostra gli errori di validazione sotto i campi interessati
     *
     * Gli errori con chiave `Field.GENERAL`, o riferiti a campi che il modulo non contiene,
     * sono mostrati nell'etichetta in fondo al modulo.
     *
     * @param[in] e Eccezione con gli errori da mostrare
     */
    private void showErrors(ValidationException e)
    {
        e.getErrors().forEach((field, text) -> errorLabels.getOrDefault(field, generalError).setText(text));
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
        return emailField.getScene().getWindow();
    }
}