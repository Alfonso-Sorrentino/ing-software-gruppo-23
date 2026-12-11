/**
 * @file ValidationException.java
 * @brief Definisce l'eccezione per i dati che non rispettano i vincoli
 */

package it.unisa.diem.softeng.group23.exception;

import java.util.Map;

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
     * 
     * @param[in] errors Mappa che associa ciascun campo errato al relativo messaggio di errore
     * 
     * @throws IlllegalArgumentException Se la mappa è nulla o è vuota
     */
    public ValidationException(Map<Field, String> errors)
    {
        super(describe(errors));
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

    /**
     * @brief Verifica la mappa degli errori e compone il messaggio dell'eccezione
     * 
     * @param[in] errors Mappa degli errori da verificare
     * 
     * @throws IlllegalArgumentException Se la mappa è nulla o è vuota
     * 
     * @return Il messaggio con l'elenco dei messaggi di errore
     */
    private static String describe(Map<Field, String> errors)
    {
        if(errors == null || errors.isEmpty())
            throw new IllegalArgumentException("Validation errors cannot be null or empty");

        return "Dati non validi: " + String.join("; ", errors.values());
    }
}