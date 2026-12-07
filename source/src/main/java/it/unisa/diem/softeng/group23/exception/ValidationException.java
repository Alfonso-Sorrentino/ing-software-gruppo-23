/**
 * @file ValidationException.java
 * @brief Definisce l'eccezione lanciata a seguito del fallimento della validazione dei dati
 */

package it.unisa.diem.softeng.group23.exception;

import java.util.*;

/**
 * @class ValidationException
 * @brief Eccezione sollevata quando uno o più dati di input violano i vincoli di dominio o risultano duplicati
 * 
 * Raccoglie gli errori riscontrati sui singoli campi in una mappa che associa a ogni campo errato
 * il relativo messaggio per l'operatore. 
 * È sollevata dai validatori, per i vincoli sui dati, e dai servizi, per i vincoli che richiedono l'archivio 
 * come ad esempio l'unicità del codice di un'aula o dell'e-mail di un docente.
 *
 * I controller mostrano ogni messaggio sotto il campo corrispondente e il modulo resta aperto.
 * Gli errori non riferiti a un campo specifico hanno come chiave Field.GENERAL.
 * 
 * @see AppException
 * @see Field
 */
public class ValidationException extends AppException
{
    private final Map<Field, String> errors;        ///< Messaggio di errore associato a ciascun campo errato


    /**
     * @brief Costruttore della classe
     * @param[in] errors Mappa che associa ciascun campo errato al relativo messaggio di errore
     */
    public ValidationException(Map<Field, String> errors)
    {
        super("Dati non validi: " + String.join("; ", errors.values()));

        if (errors.isEmpty())
        {
            throw new IllegalArgumentException("La mappa degli errori deve contenere almeno un errore");
        }

        this.errors = Map.copyOf(errors);
    }


    /*------------------GETTER------------------*/
    
    
    /**
     * @brief Restituisce la mappa degli errori
     * @return Mappa contenente le associazioni tra i campi in errore e i relativi messaggi
     */
    public Map<Field, String> getErrors()
    {
        return errors;   
    }


    /*------------------METHODS------------------*/
    
    
    /**
     * @brief Verifica se è presente un errore per il campo indicato
     * 
     * @param[in] field Campo di cui verificare la presenza di un errore.
     * 
     * @return `true` se esiste un errore associato al campo, `false` altrimenti
     */
    public boolean hasError(Field field)
    {
        return errors.containsKey(field);
    }
}