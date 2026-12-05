/**
 * @file ValidationException.java
 * @brief Definisce l'eccezione lanciata a seguito del fallimento della validazione dei dati.
 */

package it.unisa.diem.softeng.group23.exception;

import java.util.Map;

/**
 * @class ValidationException
 * @brief Eccezione sollevata quando uno o più dati di input violano i vincoli di dominio o risultano duplicati.
 * 
 * Raccoglie e organizza gli errori di validazione riscontrati sui singoli campi sotto forma di mappa, 
 * associando a ogni campo non valido il relativo messaggio di errore esplicativo per l'utente o l'interfaccia. 
 * 
 * @see AppException
 * @see Field
 */
public class ValidationException extends AppException
{
    private final Map<Field, String> errors; ///< Mappa degli errori

    /**
     * @brief Costruttore della classe ValidationException.
     * 
     * @param[in] errors Mappa che associa ciascun campo non valido (Field) al relativo messaggio descrittivo dell'errore.
     */
    public ValidationException(Map<Field, String> errors)
    {
        super(null);
        throw new UnsupportedOperationException("Da implementare");
    }


    /*------------------GETTER------------------*/
    
    
    /**
     * @brief Restituisce la mappa degli errori
     * @return Mappa contenente le associazioni tra i campi in errore e i relativi messaggi esplicativi.
     */
    public Map<Field, String> getErrors()
    {
        throw new UnsupportedOperationException("Da implementare");   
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
        throw new UnsupportedOperationException("Da implementare");
    }
}