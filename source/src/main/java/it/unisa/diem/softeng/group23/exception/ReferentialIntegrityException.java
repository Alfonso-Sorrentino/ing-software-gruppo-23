/**
 * @file    ReferentialIntegrityException.java
 *
 * @brief   Definizione dell'eccezione per la violazione dell'integrità referenziale.
 */
package it.unisa.diem.softeng.group23.exception;

/**
 * @class   ReferentialIntegrityException
 *
 * @brief   Un'aula o un docente non può essere cancellato perché ha prenotazioni attive.
 *
 * Viene sollevata quando si tenta di cancellare un'aula o un docente
 * associato ad almeno una prenotazione non ancora conclusa. Indica il
 * numero di prenotazioni attive, così che l'operatore sappia quante
 * devono essere cancellate prima di poter procedere.
 *
 * @see     AppException
 */
public class ReferentialIntegrityException extends AppException
{
    private final int activeBookings;   ///< Numero di prenotazioni attive

    /**
     * @brief       Costruttore della classe
     *
     * @param[in]   activeBookings  Numero di prenotazioni attive associate all'aula o al docente.
     */
    public ReferentialIntegrityException(int activeBookings)
    {
        super(null);
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief       Getter dell'attributo privato activeBookings
     *
     * @return      Numero di prenotazioni attive che impediscono la cancellazione.
     */
    public int getActiveBookings()
    {
        throw new UnsupportedOperationException("Da implementare");
    }
}