/**
 * @file    ConflictException.java
 * 
 * @brief   Definizione dell'eccezione per la sovrapposizione tra prenotazioni.
 */
package it.unisa.diem.softeng.group23.exception;
import it.unisa.diem.softeng.group23.model.Booking;

/**
 * @class   ConflictException
 *
 * @brief   Una prenotazione si sovrappone a una già esistente per aula o docente.
 *
 * Viene sollevata quando la prenotazione da inserire o modificare occupa,
 * nella stessa data e in una fascia oraria intersecante,
 * un'aula già occupata o un docente già impegnato. Indica il tipo di
 * conflitto e la prenotazione esistente con cui si sovrappone, così che
 * l'operatore sappia quale prenotazione blocca l'operazione.
 *
 * @see     AppException
 * @see     ConflictKind
 * @see     Booking
 */
public class ConflictException extends AppException
{
    private final ConflictKind kind;    ///< Risorsa contesa: aula o docente
    private final Booking existing;     ///< Prenotazione esistente in conflitto


    /**
     * @brief       Costruttore della classe
     * 
     * @param[in]   kind Parametro per l'inizializzazione e assegnazione dell'attributo privato kind
     * @param[in]   existing Parametro per l'inizializzazione e assegnazione dell'attributo privato existing
     */
    public ConflictException(ConflictKind kind, Booking existing)
    {
        super(null);
        throw new UnsupportedOperationException("Da implementare");
    }


    /**
     * @brief       Getter dell'attributo privato kind
     * 
     * @return      Ritorna il valore di kind
     */
    public ConflictKind getKind()
    {
        throw new UnsupportedOperationException("Da implementare");
    }


    /**
     * @brief       Getter dell'attributo privato existing
     * 
     * @return      Ritorna il valore di existing
     */
    public Booking getExisting()
    {
        throw new UnsupportedOperationException("Da implementare");
    }
}
