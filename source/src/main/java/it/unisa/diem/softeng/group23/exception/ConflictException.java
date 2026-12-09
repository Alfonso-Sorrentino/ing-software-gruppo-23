/**
 * @file ConflictException.java
 * @brief Definizione dell'eccezione per la sovrapposizione tra prenotazioni.
 */

package it.unisa.diem.softeng.group23.exception;

import it.unisa.diem.softeng.group23.model.Booking;

/**
 * @class ConflictException
 * @brief Una prenotazione si sovrappone a una già esistente per aula o per docente
 *
 * Viene sollevata da `ConflictChecker` quando la prenotazione da inserire o modificare cade nella stessa
 * data e in una fascia oraria che interseca quella di una prenotazione attiva (programmata o in
 * corso) che occupa la stessa aula o impegna lo stesso docente. 
 * Le fasce sono intervalli [inizio, fine): due fasce adiacenti non sono in conflitto.
 *
 * Indica il tipo di conflitto e la prenotazione esistente con cui si sovrappone, così che
 * l'operatore sappia quale prenotazione blocca l'operazione. Per una serie segnala la prima
 * occorrenza in conflitto e nessuna occorrenza è registrata o modificata.
 * L'operazione è annullata senza modifiche all'archivio e l'errore è mostrato in una finestra di dialogo.
 *
 * @see AppException
 * @see ConflictKind
 * @see Booking
 */
public class ConflictException extends AppException
{
    private final ConflictKind kind;    ///< Risorsa in conflitto
    private final Booking existing;     ///< Prenotazione esistente con cui si sovrappone la prenotazione verificata


    /**
     * @brief Costruttore della classe
     * 
     * Il messaggio dell'eccezione dipende dalla risorsa in conflitto
     * 
     * @param[in] kind      Risorsa in conflitto
     * @param[in] existing  Prenotazione esistente con cui si sovrappone la prenotazione verificata
     * 
     * @throws IlllegalArgumentException Se la risorsa o la prenotazione esistente sono nulle
     */
    public ConflictException(ConflictKind kind, Booking existing)
    {
        super(describe(kind, existing));
        this.kind = kind;
        this.existing = existing;
    }


    /*------------------GETTER------------------*/


    /**
     * @brief Restituisce la risorsa in conflitto che è stata riscontrata
     * @return Risorsa in conflitto
     */
    public ConflictKind getKind()
    {
        return kind;
    }

    /**
     * @brief Restituisce la prenotazione esistente con cui si sovrappone la prenotazione verificata
     * @return Prenotazione esistente causa del conflitto
     */
    public Booking getExisting()
    {
        return existing;
    }


    /*------------------METHODS------------------*/


    private static String describe(ConflictKind kind, Booking existing)
    {
        if(kind == null || existing == null)
            throw new IllegalArgumentException("Conflict Kind and Existing Booking cannot be null");

        return kind == ConflictKind.CLASSROOM ? "L'aula è già occupata nella fascia richiesta" : "Il docente è già occupato nella fascia richiesta";
    }
}