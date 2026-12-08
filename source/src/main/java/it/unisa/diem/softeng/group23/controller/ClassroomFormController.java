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
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.util.EnumMap;
import java.util.Map;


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
public class ClassroomFormController {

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
    
    private TextField[] fields;                         ///< Campi del modulo, nell'ordine: [0] codice, [1] nome, [2] edificio, [3] piano, [4] capienza.
    private final ClassroomService classroomService;    ///< Servizio usato per inserire e modificare le aule.
    private Map<Field, Label> errorLabels;              ///< Etichette di errore mostrate sotto i campi, associate al campo a cui si riferiscono.
    private Classroom editing;                          ///< Aula in modifica; null se il modulo è in modalità di inserimento.

    /**
     * @brief Crea il controller con le dipendenze necessarie, è invocato da AppContext.
     *
     * @param[in] classroomService Servizio delle aule
     */
    public ClassroomFormController(ClassroomService classroomService) 
    {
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
        fields = new TextField[] { codeField, nameField, buildingField, floorField, capacityField };

        errorLabels = new EnumMap<>(Field.class);
        errorLabels.put(Field.CODE, codeError);
        errorLabels.put(Field.NAME, nameError);
        errorLabels.put(Field.BUILDING, buildingError);
        errorLabels.put(Field.FLOOR, floorError);
        errorLabels.put(Field.CAPACITY, capacityError);
        errorLabels.put(Field.GENERAL, generalError);

        for (Label label : errorLabels.values()) {
            label.setVisible(false);
            label.setManaged(false);    // l'etichetta nascosta non occupa spazio
        }

        titleLabel.setText("Nuova aula");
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

        fields[0].setText(classroom.getCode());
        fields[1].setText(classroom.getName());
        fields[2].setText(classroom.getBuilding());
        fields[3].setText(String.valueOf(classroom.getFloor()));
        fields[4].setText(String.valueOf(classroom.getCapacity()));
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
        Stage stage = (Stage) codeField.getScene().getWindow();

        try {
            ClassroomInput input = buildInput();

            if (editing == null) {
                classroomService.add(input);
            } else {
                classroomService.update(editing.getId(), input);
            }

            stage.close();
        }
        catch (ValidationException e) 
        {
            showErrors(e);
        }
        catch (AppException e) 
        {
            Dialogs.error(stage, e.getMessage());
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
        Stage stage = (Stage) codeField.getScene().getWindow();
        stage.close();
    }

    /**
     * @brief Crea l'input dell'aula dai campi del modulo, convertendo piano e capienza in interi.
     *
     * I testi sono passati così come sono inseriti: rimozione degli spazi e verifica dei
     * vincoli spettano a ClassroomValidator. Per piano e capienza vengono rimossi solo gli
     * spazi iniziali e finali, necessari alla conversione in intero.
     *
     * @return L'input con i dati del modulo.
     *
     * @throws ValidationException se piano o capienza sono vuoti o non sono numeri interi;
     *                             l'eccezione indica i campi Field::FLOOR e Field::CAPACITY
     *                             interessati.
     */
    private ClassroomInput buildInput() throws ValidationException
    {
        Map<Field, String> errors = new EnumMap<>(Field.class);
        int floor = 0;
        int capacity = 0;

        String floorText = floorField.getText().trim();
        if (floorText.isEmpty()) {
            errors.put(Field.FLOOR, "Il piano è obbligatorio");
        }else 
        {
            try 
            {
                floor = Integer.parseInt(floorText);
            }catch (NumberFormatException e) 
            {
                errors.put(Field.FLOOR, "Il piano deve essere un numero intero");
            }
        }

        String capacityText = capacityField.getText().trim();
        if (capacityText.isEmpty()) {
            errors.put(Field.CAPACITY, "La capienza è obbligatoria");
        } else {
            try {
                capacity = Integer.parseInt(capacityText);
            } catch (NumberFormatException e) {
                errors.put(Field.CAPACITY, "La capienza deve essere un numero intero");
            }
        }

        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }

        return new ClassroomInput(codeField.getText(), nameField.getText(), buildingField.getText(), floor, capacity);
    }

    /**
     * @brief Mostra gli errori di validazione sotto i campi interessati.
     *
     * Nasconde prima gli errori mostrati in precedenza, poi visualizza il messaggio di ogni
     * campo presente nell'eccezione.
     *
     * @param[in] e Eccezione con gli errori da mostrare; non null.
     */
    private void showErrors(ValidationException e) 
    {
        for (Label label : errorLabels.values()) {
            label.setText("");
            label.setVisible(false);
            label.setManaged(false);
        }

        Map<Field, String> errors = e.getErrors();

        for (Field field : errors.keySet()) 
        {
            Label label = errorLabels.get(field);
            if (label == null) {
                label = generalError;
            }
            label.setText(errors.get(field));
            label.setVisible(true);
            label.setManaged(true);
        }
    }
}
