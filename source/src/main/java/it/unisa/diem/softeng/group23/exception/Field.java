/**
 * @file Field.java
 * @brief Campi dei moduli a cui può essere associato un errore di validazione
 */

package it.unisa.diem.softeng.group23.exception;

/**
 * @class Field
 * @brief Identifica il campo del modulo a cui si riferisce un errore
 * 
 * I valori sono le chiavi della mappa di `ValidationException`: i controller dei moduli li
 * associano ai campi dell'interfaccia per mostrare il messaggio sotto il campo corretto.
 * Sono raggruppati per modulo: aula, docente e prenotazione.
 *
 * @see ValidationException
 */
public enum Field
{
    CODE,           ///< Codice dell'aula
    NAME,           ///< Nome dell'aula
    BUILDING,       ///< Edificio dell'aula
    FLOOR,          ///< Piano dell'aula
    CAPACITY,       ///< Capienza dell'aula
    EMAIL,          ///< Email istituzionale del docente
    FIRST_NAME,     ///< Nome del docente
    LAST_NAME,      ///< Cognome del docente
    CLASSROOM,      ///< Aula della prenotazione
    LECTURER,       ///< Docente della prenotazione
    TYPE,           ///< Tipo di attività
    TITLE,          ///< Denominazione dell'attività
    DATE,           ///< Data della prenotazione. Della prima occorrenza, se ricorrente
    START_TIME,     ///< Ora di inizio
    END_TIME,       ///< Ora di fine
    SERIES_END,     ///< Data di termine della ricorrenza
    GENERAL         ///< Errore non riferito a un campo specifico
}