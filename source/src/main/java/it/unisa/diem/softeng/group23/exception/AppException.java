/**
 * @file AppException.java
 * @brief Definizione della superclasse astratta AppException
 */

package it.unisa.diem.softeng.group23.exception;

/**
 * @class AppException
 * @brief Superclasse astratta delle eccezioni controllate di sistema
 * 
 * Rappresenta gli errori comunicati allo strato di presentazione.
 * Essendo controllate, le sue sottoclassi obbligano i chiamanti a gestire l'errore o a dichiararlo.
 * Il messaggio è descrittivo e destinato all'operatore: i controller lo mostrano nelle finestre di dialogo
 * Le sottoclassi aggiungono i dati specifici dell'errore.
 *
 * Non è istanziabile direttamente.
 *
 * @see ValidationException
 * @see ConflictException
 * @see ReferentialIntegrityException
 * @see BookingStartedException
 * @see PersistenceException
 */
public abstract class AppException extends Exception
{
    /**
     * @brief Costruttore con solo messaggio
     * @param[in] message Messaggio descrittivo dell'errore
     */
    protected AppException(String message)
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Costruttore con messaggio e causa
     * 
     * @param[in] message  Messaggio descrittivo dell'errore
     * @param[in] cause    Eccezione di basso livello che ha causato l'errore 
     */
    protected AppException(String message, Throwable cause)
    {
        throw new UnsupportedOperationException("Da implementare");
    }
}