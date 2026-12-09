/**
 * @file ClassroomFormController.java
 * @brief Controller del modulo di inserimento e modifica di un'aula
 */

package it.unisa.diem.softeng.group23.controller;

import it.unisa.diem.softeng.group23.exception.AppException;
import it.unisa.diem.softeng.group23.exception.Field;
import it.unisa.diem.softeng.group23.exception.ValidationException;
import it.unisa.diem.softeng.group23.input.ClassroomInput;
import it.unisa.diem.softeng.group23.model.Classroom;
import it.unisa.diem.softeng.group23.service.ClassroomService;

import java.util.Map;
import java.util.EnumMap;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.stage.Window;


/**
 * @class ClassroomFormController
 * @brief Gestisce il modulo con cui l'operatore inserisce una nuova aula o ne modifica una esistente.
 *
 * Il modulo è aperto in una finestra modale da ClassroomController tramite
 * ViewLoader.openModal(). Se prima dell'apertura viene invocato setClassroom() il modulo è in
 * modalità di modifica altrimenti in modalità di inserimento.
 *
 * Gli errori, sia di formato sia sui vincoli sono mostrati sotto i
 * campi interessati e il modulo resta aperto finché i dati non sono corretti o l'operatore
 * non annulla.
 *
 * @see ClassroomService
 * @see ClassroomController
 */
public class ClassroomFormController
{
    private final ClassroomService classroomService;    ///< Servizio usato per inserire e modificare le aule
    private Map<Field, Label> errorLabels;              ///< Etichette di errore mostrate sotto i campi, associate al campo a cui si riferiscono
    private Classroom editing;                          ///< Aula in modifica. Vale null se il modulo è in modalità di inserimento

    @FXML private Label titleLabel;                     ///< Titolo del modulo: "Nuova aula" o "Modifica aula"
    @FXML private TextField codeField;                  ///< Campo del codice
    @FXML private TextField nameField;                  ///< Campo del nome
    @FXML private TextField buildingField;              ///< Campo dell'edificio
    @FXML private TextField floorField;                 ///< Campo del piano
    @FXML private TextField capacityField;              ///< Campo della capienza

    @FXML private Label codeError;                      ///< Errore sotto il codice
    @FXML private Label nameError;                      ///< Errore sotto il nome
    @FXML private Label buildingError;                  ///< Errore sotto l'edificio
    @FXML private Label floorError;                     ///< Errore sotto il piano
    @FXML private Label capacityError;                  ///< Errore sotto la capienza
    @FXML private Label generalError;                   ///< Errore non riferito a un campo specifico


    /**
     * @brief Crea il controller con le dipendenze necessarie
     * 
     * @param[in] classroomService Servizio delle aule
     * 
     * @throws IllegalArgumentException Se almeno uno dei parametri forniti vale `null`
     */
    public ClassroomFormController(ClassroomService classroomService) 
    {
        if(classroomService == null)
            throw new IllegalArgumentException("ClassroomFormController dependencies cannot be null");

        this.classroomService = classroomService;
    }

    /**
     * @brief Prepara il modulo dopo il caricamento del file FXML.
     *
     * Invocato automaticamente da FXMLLoader. Associa a ogni campo la relativa etichetta di
     * errore, recuperata tramite fx:id, e le nasconde. Il modulo parte in modalità di
     * inserimento con i campi vuoti.
     */
    @FXML
    public void initialize() 
    {
        titleLabel.setText("Nuova aula");

        errorLabels = Map.of(
            Field.CODE,     codeError,
            Field.NAME,     nameError,
            Field.BUILDING, buildingError,
            Field.FLOOR,    floorError,
            Field.CAPACITY, capacityError,
            Field.GENERAL,  generalError
        );

        for(Label label : errorLabels.values())
        {
            label.visibleProperty().bind(label.textProperty().isNotEmpty());
            label.managedProperty().bind(label.visibleProperty());
        }

        clearErrors();
    }

    /**
     * @brief Imposta il modulo in modalità di modifica dell'aula indicata
     *
     * Compila i campi con i dati attuali dell'aula, tutti restano modificabili, codice
     * compreso. Va invocato prima che la finestra sia mostrata, tramite il parametro init di
     * ViewLoader.openModal().
     *
     * @param[in] classroom Aula da modificare
     */
    public void setClassroom(Classroom classroom) 
    {
        this.editing = classroom;

        titleLabel.setText("Modifica aula");
        codeField.setText(classroom.getCode());
        nameField.setText(classroom.getName());
        buildingField.setText(classroom.getBuilding());
        floorField.setText(String.valueOf(classroom.getFloor()));
        capacityField.setText(String.valueOf(classroom.getCapacity()));
    }

    /**
     * @brief Salva i dati del modulo
     *
     * Costruisce l'input con buildInput() e invoca ClassroomService.add() in inserimento o
     * ClassroomService.update() in modifica. In caso di successo chiude la finestra: le tabelle
     * si aggiornano tramite la notifica di ArchiveStore.
     *
     * Se i dati non sono validi o il codice è già usato da un'altra aula, mostra gli errori
     * con showErrors() e lascia il modulo aperto. Se il salvataggio
     * dell'archivio fallisce, mostra l'errore con Dialogs.error() e lascia il modulo
     * aperto con i dati inseriti.
     */
    @FXML
    public void onSave()
    {
        clearErrors();

        try 
        {
            ClassroomInput input = buildInput();

            if(editing == null)
                classroomService.add(input);
            else
                classroomService.update(editing.getId(), input);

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
     * @brief Crea l'input dell'aula dai campi del modulo, convertendo piano e capienza in interi
     *
     * I testi sono passati così come sono inseriti: la verifica dei vincoli spetta a `ClassroomValidator`.
     * Per piano e capienza vengono rimossi solo gli spazi iniziali e finali, necessari alla conversione.
     *
     * @throws ValidationException Se piano o capienza sono vuoti o non sono numeri interi
    *
     * @return Input con i dati del modulo.
     */
    private ClassroomInput buildInput() throws ValidationException
    {
        Map<Field, String> errors = new EnumMap<>(Field.class);

        Integer floor = parseInteger(floorField, Field.FLOOR, "Il piano", errors);
        Integer capacity = parseInteger(capacityField, Field.CAPACITY, "La capienza", errors);

        if(!errors.isEmpty())
            throw new ValidationException(errors);

        return new ClassroomInput(codeField.getText(), nameField.getText(), buildingField.getText(), floor, capacity);
    }

    /**
     * @brief Converte in intero il testo di un campo, registrando l'errore se non è possibile
     *
     * @param[in] field     Campo da cui leggere il testo
     * @param[in] key       Campo a cui associare l'eventuale errore
     * @param[in] subject   Soggetto del messaggio di errore (es. "Il piano")
     * @param[inout] errors Mappa in cui registrare l'errore
     *
     * @return Il valore intero, `null` se il campo è vuoto o non numerico
     */
    private Integer parseInteger(TextField field, Field key, String subject, Map<Field, String> errors)
    {
        String text = field.getText().trim();

        if(text.isEmpty())
        {
            errors.put(key, subject + " è obbligatorio");
            return null;
        }

        try
        {
            return Integer.valueOf(text);
        }
        catch(NumberFormatException e)
        {
            errors.put(key, subject + " deve essere un numero intero");
            return null;
        }
    }

    /**
     * @brief Mostra gli errori di validazione sotto i campi interessati.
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
        return codeField.getScene().getWindow();
    }
}