/**
 * @file    BookingValidator.java
 * @brief   La classe controlla i vincoli che deve rispettare un'occorrenza
 */

package it.unisa.diem.softeng.group23.validation;

import it.unisa.diem.softeng.group23.exception.ValidationException;
import it.unisa.diem.softeng.group23.service.BookingRequest;
import java.time.*;

public class BookingValidator 
{
    Clock clock;    ///< Riferimento temporale per il controllo
    

    /**
     * @brief   Costruttore della classe
     * @param[in]   clock utilizzato per l'inizializzazione e l'assegnazione dell'attributo privato clock
     */
    public BookingValidator(Clock clock)
    {
        throw new UnsupportedOperationException("Da implementare");
    }


    /**
     * @brief   Il metodo controlla i vincoli che deve rispettare l'occorrenza, e nel caso non li rispetta, la normalizza
     * 
     * Controlla la presenza di aula, docente e tipo di attività, la lunghezza
     * della denominazione, i vincoli sulla fascia oraria (come validateSlot)
     * e, per le prenotazioni ricorrenti, che la data di termine non preceda
     * la data della prima occorrenza.
     * 
     * @param[in]   request è l'occorrenza da validare
     * 
     * @throws ValidationException se uno o più campi non rispettano i vincoli; l'eccezione associa a ogni campo errato il relativo messaggio
     * 
     * @return  Ritorna l'occorrenza normalizzata
     */
    public BookingRequest validate(BookingRequest request) throws ValidationException
    {
        throw new UnsupportedOperationException("Da implementare");
    }


    /**
     * @brief   Verifica che una fascia oraria rispetti i vincoli di prenotazione.
     *
     * Controlla che la data cada tra lunedì e sabato, che l'orario sia compreso
     * tra 08:00 e 20:00 con passo di 30 minuti, che la fine sia successiva
     * all'inizio e che l'inizio non sia anteriore al momento corrente.
     * 
     * @param[in]   date
     * @param[in]   start
     * @param[in]   end
     * 
     * @throws  ValidationException se uno o più campi non rispettano i vincoli; l'eccezione associa a ogni campo errato il relativo messaggio
     */
    public void validateSlot(LocalDate date, LocalTime start, LocalTime end) throws ValidationException
    {
        throw new UnsupportedOperationException("Da implementare");
    }
}