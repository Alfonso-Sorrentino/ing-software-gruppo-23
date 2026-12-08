/**
 * @file Dialogs.java
 * @brief Finestre di dialogo standard dell'applicazione
 */

package it.unisa.diem.softeng.group23.controller;

import javafx.stage.Window;
import javafx.scene.layout.StackPane;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ButtonBar.ButtonData;

/**
 * @class Dialogs
 * @brief Classe di utilità per conferme, messaggi di errore e scelta dell'ambito sulle serie
 *
 * Tutti i controller usano questi metodi, così conferme ed errori hanno lo stesso aspetto
 * e lo stesso testo dei pulsanti in tutta l'applicazione. Le finestre sono
 * modali: il metodo restituisce il controllo solo dopo la risposta dell'operatore.
 *
 * Gli errori di validazione non passano da questa classe: sono mostrati sotto i campi
 * del modulo dal controller che lo gestisce.
 */
public final class Dialogs
{
    private static final String APP_TITLE = "Prenotazione Aule";                                                ///< Titolo delle finestre di dialogo
    private static final String STYLESHEET = "/view/style.css";                                                 ///< Foglio di stile usato se il dialogo non ha una finestra proprietaria
    private static final double ICON_SIZE = 22;                                                                 ///< Lato dell'icona dei dialoghi

    private static final ButtonType CONFIRM = new ButtonType("Conferma", ButtonData.OK_DONE);              ///< Pulsante di conferma
    private static final ButtonType DELETE = new ButtonType("Elimina", ButtonData.OK_DONE);                ///< Pulsante di conferma di una cancellazione
    private static final ButtonType CANCEL = new ButtonType("Annulla", ButtonData.CANCEL_CLOSE);           ///< Pulsante di annullamento
    private static final ButtonType CLOSE = new ButtonType("Chiudi", ButtonData.OK_DONE);                  ///< Pulsante dei messaggi di errore
    private static final ButtonType ONLY_THIS = new ButtonType("Solo questa", ButtonData.LEFT);            ///< Ambito: sola occorrenza
    private static final ButtonType FOLLOWING = new ButtonType("Anche le successive", ButtonData.LEFT);    ///< Ambito: occorrenza e successive


    /** @brief Costruttore privato: la classe non va istanziata */
    private Dialogs(){}


    /*------------------METHODS------------------*/


    /**
     * @brief Chiede conferma all'operatore prima di una modifica
     * 
     * Usato prima della modifica delle occorrenze successive di una serie.
     *
     * @param[in] owner    Finestra proprietaria del dialogo
     * @param[in] message  Messaggio da mostrare
     * 
     * @return `true` se l'utente conferma, `false` altrimenti
     */
    public static boolean confirm(Window owner, String message)
    {
        Alert alert = create(Alert.AlertType.CONFIRMATION, owner, message, CANCEL, CONFIRM);
        return alert.showAndWait().orElse(CANCEL) == CONFIRM;
    }

    /**
     * @brief Chiede conferma all'operatore prima di una cancellazione
     *
     * Il pulsante "Elimina" è evidenziato in rosso e non è predefinito,
     * così che premere Invio non cancelli nulla per errore.
     *
     * @param[in] owner   Finestra proprietaria del dialogo
     * @param[in] message Messaggio da mostrare
     *
     * @return `true` se l'operatore conferma la cancellazione, `false` se annulla o chiude la finestra
     */
    public static boolean confirmDeletion(Window owner, String message)
    {
        Alert alert = create(Alert.AlertType.CONFIRMATION, owner, message, CANCEL, DELETE);

        Button delete = (Button) alert.getDialogPane().lookupButton(DELETE);
        delete.getStyleClass().add("danger-filled");
        delete.setDefaultButton(false);

        return alert.showAndWait().orElse(CANCEL) == DELETE;
    }

    /**
     * @brief Mostra un messaggio di errore
     *
     * @param[in] owner    Finestra proprietaria del dialogo
     * @param[in] message  Messaggio di errore da mostrare
     */
    public static void error(Window owner, String message)
    {
        create(Alert.AlertType.ERROR, owner, message, CLOSE).showAndWait();
    }

    /**
     * @brief Chiede all'utente su quale parte di una serie applicare un'operazione
     *
     * @param[in] owner     Finestra proprietaria del dialogo
     * @param[in] operation Operazione da applicare
     * 
     * @return SeriesChoice.ONLY_THIS per la sola occorrenza selezionata
     * @return SeriesChoice.THIS_AND_FOLLOWING per l'occorrenza selezionata e le successive
     * @return SeriesChoice.CANCEL se l'operatore annulla o chiude la finestra
     */
    public static SeriesChoice chooseSeriesScope(Window owner, String operation)
    {
        String message = "La prenotazione fa parte di una serie ricorrente.\n" + "A quali occorrenze applicare la " + operation + "?\n" + "Le occorrenze precedenti non saranno coinvolte.";

        ButtonType result = create(Alert.AlertType.CONFIRMATION, owner, message, ONLY_THIS, FOLLOWING, CANCEL).showAndWait().orElse(CANCEL);

        if(result == ONLY_THIS)
            return SeriesChoice.ONLY_THIS;

        if(result == FOLLOWING)
            return SeriesChoice.THIS_AND_FOLLOWING;

        return SeriesChoice.CANCEL;
    }

    /**
     * @brief Crea una finestra di dialogo con l'aspetto comune dell'applicazione
     *
     * Intestazione e icona dipendono dal tipo di dialogo: "Errore" per i messaggi di errore,
     * "Conferma" per le richieste all'operatore. Il dialogo è una finestra separata, con una
     * propria scena: per questo riceve esplicitamente i fogli di stile della finestra proprietaria,
     * o quello predefinito se non ne ha una (ad esempio all'avvio).
     *
     * @param[in] type    Tipo di dialogo
     * @param[in] owner   Finestra proprietaria
     * @param[in] message Testo da mostrare
     * @param[in] buttons Pulsanti da mostrare
     *
     * @return Dialogo pronto per essere mostrato
     */
    private static Alert create(Alert.AlertType type, Window owner, String message, ButtonType... buttons)
    {
        boolean isError = type == Alert.AlertType.ERROR;

        Alert alert = new Alert(type, message, buttons);
        alert.setTitle(APP_TITLE);
        alert.setHeaderText(isError ? "Errore" : "Conferma");

        Icon icon = new Icon();
        icon.setName(isError ? "ALERT" : "HELP");
        icon.setSize(ICON_SIZE);

        StackPane tile = new StackPane(icon);
        tile.getStyleClass().add("icon-tile");
        alert.setGraphic(tile);

        if(owner != null && owner.getScene() != null)
        {
            alert.initOwner(owner);
            alert.getDialogPane().getStylesheets().addAll(owner.getScene().getStylesheets());
        }
        else
            alert.getDialogPane().getStylesheets().add(Dialogs.class.getResource(STYLESHEET).toExternalForm());

        return alert;
    }
}