/**
 * @file ValidationException.java
 * 
 * @brief Definizione dell'eccezione per la validazione dei dati
 */

package it.unisa.diem.softeng.group23.exception;
import java.util.Map;

/**
 * @class ValidationException
 * 
 * @brief Uno o più dati non rispettano i vincoli o sono duplicati
 * 
 * @see AppException
 * @see Field
 */
public class ValidationException extends AppException
{
    private final Map<Field, String> errors; ///< Mappa degli errori

    /**
     * @brief Costruttore
     * 
     * @param[in] errors Mappa campo → messaggio di errore
     */
    public ValidationException(Map<Field, String> errors)
    {
        super(null);
        throw new UnsupportedOperationException("Da implementare");
    }
    
    /**
     * @brief Restituisce la mappa degli errori
     * 
     * @return Mappa campo → messaggio di errore
     */
    public Map<Field, String> getErrors()
    {
        throw new UnsupportedOperationException("Da implementare");   
    }

    /**
     * @brief Verifica se è presente un errore per il campo indicato
     * 
     * @param[in] field Campo da controllare
     * 
     * @return `true` se esiste un errore associato al campo, `false` altrimenti
     */
    public boolean hasError(Field field)
    {
        throw new UnsupportedOperationException("Da implementare");
    }
}
