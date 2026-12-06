/**
 * @file PersistenceException.java
 * @brief Definizione dell'eccezione per gli errori di accesso all'archivio
 */

package it.unisa.diem.softeng.group23.exception;

/**
 * @class PersistenceException
 * @brief Errore durante le operazioni di lettura o scrittua del file dell'archivio
 *
 * Viene sollevata in due casi:
 * - il salvataggio dell'archivio fallisce: la modifica è annullata, lo stato in memoria è ripristinato, 
 *   il file precedente resta intatto e l'errore è mostrato in una finestra di dialogo
 * - all'avvio il file esiste ma non può essere letto o è incoerente: il repository ne conserva
 *   una copia di backup, l'operatore è avvisato e l'applicazione parte con un archivio vuoto,
 *   senza perdere il file originale
 *
 * Il messaggio descrive l'errore e la causa riporta l'eccezione di basso livello come un errore di I/O 
 * o di interpretazione del file.
 *
 * @see AppException
 */
public class PersistenceException extends AppException
{
    /**
     * @brief Costruttore della classe
     *
     * @param[in] message  Messaggio descrittivo dell'errore
     * @param[in] cause    Eccezione di basso livello che ha causato l'errore
     */
    public PersistenceException(String message, Throwable cause)
    {
        super(null);
        throw new UnsupportedOperationException("Da implementare");
    }
}