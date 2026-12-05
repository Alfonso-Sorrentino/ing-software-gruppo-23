/**
 * @file Dialogs.java
 * 
 * @brief Finestre di dialogo standard dell'applicazione
 */

package it.unisa.diem.softeng.group23.controller;

import it.unisa.diem.softeng.group23.exception.AppException;

import javafx.stage.Window;

/**
 * @class Dialogs
 * @brief Classe di utilità per conferme, messaggi di errore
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

    private Dialogs() 
    {

    }

    /**
     * @brief Chiede conferma all'operatore
     * 
     * Usato prima delle calcellazioni 
     * e prima della modifica delel occorrenze successive di una serie
     *
     * @param[in] owner Finestra proprietaria del dialogo
     * @param[in] message Messaggio da mostrare
     * 
     * @return `true` se l'utente conferma, `false` altrimenti
     */
    public static boolean confirm(Window owner, String message)
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra un messaggio di errore.
     *
     * @param[in] owner Finestra proprietaria del dialogo.
     * @param[in] message Messaggio di errore da mostrare.
     */
    public static void error(Window owner, String message)
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra all'utente le informazioni di un'eccezione applicativa
     * 
     * Costruisce il testo in base al tipo di eccezione, ad esempio per una 
     * ConflictException indica se è occupata l'aula o il docente
     *
     * @param[in] owner Finestra proprietaria del dialogo
     * @param[in] e Eccezione applicativa da mostrare
     */
    public static void showException(Window owner, AppException e)
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Chiede all'utente su quale parte di una serie applicare un'operazione
     *
     * @param[in] owner Finestra proprietaria del dialogo
     * @param[in] operation Nome dell'operazione da applicare
     * 
     * @return SeriesChoice::ONLY_THIS per la sola occorrenza selezionata,
     *         SeriesChoice::THIS_AND_FOLLOWING per l'occorrenza e le successive,
     *         SeriesChoice::CANCEL se l'operatore annulla o chiude la finestra.
     */
    public static SeriesChoice chooseSeriesChoice(Window owner, String operation)
    {
        throw new UnsupportedOperationException("Da implementare");
    }
}
