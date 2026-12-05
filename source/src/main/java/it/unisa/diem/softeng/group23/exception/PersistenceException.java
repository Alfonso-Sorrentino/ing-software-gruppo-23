/**
 * @file    PersistenceException.java
 *
 * @brief   Definizione dell'eccezione per gli errori di accesso all'archivio.
 */
package it.unisa.diem.softeng.group23.exception;

/**
 * @class   PersistenceException
 *
 * @brief   Errore nella lettura o nella scrittura del file dell'archivio.
 *
 * Viene sollevata quando il salvataggio dell'archivio fallisce: in questo
 * caso la modifica è annullata e lo stato precedente ripristinato.
 * Viene sollevata anche all'avvio, quando il file esiste ma non può essere
 * letto o interpretato: in questo caso ne viene conservata una copia di backup.
 *
 * @see     AppException
 */
public class PersistenceException extends AppException
{
    /**
     * @brief       Costruttore della classe
     *
     * @param[in]   message Messaggio descrittivo dell'errore.
     * @param[in]   cause Eccezione che ha causato l'errore (es. IOException).
     */
    public PersistenceException(String message, Throwable cause)
    {
        super(null);
        throw new UnsupportedOperationException("Da implementare");
    }
}