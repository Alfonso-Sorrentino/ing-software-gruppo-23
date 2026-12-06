/**
 * @file SeriesChoice.java
 * @brief Ambito di un'operazione su una prenotazione che appartiene a una serie.
 */

package it.unisa.diem.softeng.group23.controller;


/**
 * @enum SeriesChoice
 * @brief Risposta dell'operatore alla domanda su quali occorrenze di una serie coinvolgere.
 *
 * @see Dialogs
 * @see BookingFormController
 */
public enum SeriesChoice {

    ONLY_THIS,              ///< Solo l'occorrenza selezionata
    THIS_AND_FOLLOWING,     ///< L'occorrenza selezionata e tutte le successive della stessa serie.
    CANCEL                  ///< Nessuna operazione.
}