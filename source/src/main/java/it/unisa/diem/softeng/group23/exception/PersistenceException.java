/**
 * @file PersistenceException.java
 * @brief Definizione dell'eccezione per gli errori di accesso all'archivio.
 */
package it.unisa.diem.softeng.group23.exception;

/**
 * @class PersistenceException
 * @brief Errore durante le operazioni di lettura o scrittua del file dell'archivio.
 *
 * Viene sollevata quando il salvataggio dell'archivio fallisce: in questo
 * caso la modifica è annullata e lo stato precedente dell'archivio viene ripristinato.
 * Viene sollevata anche all'avvio qualora il file esiste ma non ppssa essere
 * letto o interpretato correttamente; in questo caso ne viene conservata una copia di backup.
 *
 * @see AppException
 */
public class PersistenceException extends AppException
{
    /**
     * @brief Costruttore della classe PersistenceException
     *
     * @param[in] message Messaggio descrittivo dell'errore.
     * @param[in] cause Eccezione che ha causato il fallimento.
     */
    public PersistenceException(String message, Throwable cause)
    {
        super(null);
        throw new UnsupportedOperationException("Da implementare");
    }
}