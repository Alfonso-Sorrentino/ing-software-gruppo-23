/**
 * @file AppException.java
 * 
 * @brief Definizione della superclasse astratta AppException
 */

package it.unisa.diem.softeng.group23.exception;

/**
 * @class AppException
 * 
 * @brief Superclasse astratta delle eccezioni controllate di sistema
 */
public abstract class AppException extends Exception
{

    /**
     * @brief Costruttore con solo messaggio
     * 
     * @param[in] message Messaggio descrittivo dell'errore
     */
    protected AppException(String message)
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Costruttore con messaggio e causa
     * 
     * @param[in] message Messaggio descrittivo dell'errore
     * @param[in] cause Causa originaria dell'errore
     */
    protected AppException(String message, Throwable cause)
    {
        throw new UnsupportedOperationException("Da implementare");

    }
}

