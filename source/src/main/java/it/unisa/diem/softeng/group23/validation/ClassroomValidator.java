/**
 * @file ClassroomValidator.java
 * @brief Validazione e normalizzazione dei dati di un'aula
 */

package it.unisa.diem.softeng.group23.validation;

import it.unisa.diem.softeng.group23.exception.ValidationException;
import it.unisa.diem.softeng.group23.service.ClassroomInput;
import it.unisa.diem.softeng.group23.service.ClassroomService;

/**
 * @brief Verifica i vincoli sintattici e semantici sui dati di un'aula
 *
 * Controlla il formato e la lunghezza del codice, la lunghezza di nome ed edificio, 
 * il piano e la capienza massima.
 * Il validatore rimuove gli spazi iniziali e finali di ogni campo, converte il codice in maiuscolo
 * e restituisce i dati normalizzati.
 * Se uno o più vincoli sono violati solleva una `ValidationException` che associa a ogni campo 
 * errato il relativo messaggio di errore.
 *
 * Non verifica l'unicità del codice, che richiede invece la lettura dell'archivio e spetta al `ClassroomService`.
 *
 * @see ClassroomService
 * @see ClassroomInput
 * @see Constraints
 */
public class ClassroomValidator 
{
    /** @brief Crea un nuovo validatore delle aule */
    public ClassroomValidator()
    {
        throw new UnsupportedOperationException("Da implementare");
    }


    /*------------------METHODS------------------*/


    /**
     * @brief Verifica i vincoli dei dati di un'aula e ne restituisce la versione normalizzata
     * 
     * @param[in] input I dati dell'aula, così come inseriti nel modulo, da verificare
     * 
     * @throws ValidationException Se uno o più campi non rispettano i vincoli: l'eccezione associa ad ogni campo errato il relativo messaggio
     *          
     * @return Nuovi dati con valori normalizzati: spazi iniziali e finali rimossi e codice in maiuscolo
     */
    public ClassroomInput validate(ClassroomInput input) throws ValidationException
    {
        throw new UnsupportedOperationException("Da implementare");
    }
}
