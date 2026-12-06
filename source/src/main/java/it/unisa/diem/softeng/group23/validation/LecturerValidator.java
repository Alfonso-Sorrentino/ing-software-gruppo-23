/**
 * @file LecturerValidator.java
 * @brief Validazione e normalizzazione dei dati di un docente
 */

package it.unisa.diem.softeng.group23.validation;

import it.unisa.diem.softeng.group23.exception.ValidationException;
import it.unisa.diem.softeng.group23.service.LecturerInput;
import it.unisa.diem.softeng.group23.service.LecturerService;

/**
 * @brief Verifica i vincoli sintattici e semantici sui dati di un docente
 *
 * Controlla il formato e il dominio dell'e-mail e la lunghezza di nome e cognome.
 * Il validatore rimuove gli spazi iniziali e finali di ogni campo, converte l'e-mail in minuscolo
 * e restituisce i dati normalizzati.
 * Se uno o più vincoli sono violati solleva una `ValidationException` che associa a ogni campo 
 * errato il relativo messaggio di errore.
 *
 * Non verifica l'unicità dell'e-mail, che richiede invece la lettura dell'archivio e spetta al `LecturerService`.
 *
 * @see LecturerService
 * @see LecturerInput
 * @see Constraints
 */
public class LecturerValidator 
{
    /** @brief Crea un nuovo validatore dei docenti */
    public LecturerValidator()
    {
        throw new UnsupportedOperationException("Da implementare");
    }


    /*------------------METHODS------------------*/


    /**
     * @brief Verifica i vincoli dei dati di un docente e ne restituisce la versione normalizzata
     * 
     * @param[in] input I dati del docente, così come inseriti nel modulo, da verificare
     * 
     * @throws ValidationException Se uno o più campi non rispettano i vincoli: l'eccezione associa ad ogni campo errato il relativo messaggio
     * 
     * @return Nuovi dati con i valori normalizzati: spazi iniziali e finali rimossi ed email in minuscolo
     */
    public LecturerInput validate(LecturerInput input) throws ValidationException
    {
        throw new UnsupportedOperationException("Da implementare");
    }
}