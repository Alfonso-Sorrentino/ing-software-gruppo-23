/**
 * @file    ConflictException.java
 * @brief   Definizione dell'eccezione per la sovrapposizione tra prenotazioni.
 */

package it.unisa.diem.softeng.group23.exception;

import it.unisa.diem.softeng.group23.model.Booking;

/**
 * @class   ConflictException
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
    private final ConflictKind kind;    ///< Tipologia che genera il conflitto
    private final Booking existing;     ///< Prenotazione esistente che causa sovrapposizione


    /**
     * @brief Costruttore della classe
     * 
     * @param[in] kind  Tipologia che genera il conflitto
     * @param[in] existing Prenotazione esistente che causa sovrapposizione
     */
    public ConflictException(ConflictKind kind, Booking existing)
    {
        super(null);
        throw new UnsupportedOperationException("Da implementare");
    }


    /*------------------GETTER------------------*/


    /**
     * @brief Restituisce la tipologia di conflitto riscontrato
     * @return Tipologia di conflitto riscontrato
     */
    public ConflictKind getKind()
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la prenotazione preesistente in conflitto
     * @return Prenotazione preesistente in conflitto
     */
    public Booking getExisting()
    {
        throw new UnsupportedOperationException("Da implementare");
    }
}
