/**
 * @file Dialogs.java
 * 
 * @brief Definizione della classe di utilità per le finestre di dialogo
 */

package it.unisa.diem.softeng.group23.controller;

import javafx.stage.Window;

public final class Dialogs
{
    /**
     * @brief Chiede conferma all'utente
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
     * @return La scelta effettuata dall'utente.
     */
    public static SeriesChoice chooseSeriesChoice(Window owner, String operation)
    {
        throw new UnsupportedOperationException("Da implementare");
    }
}
