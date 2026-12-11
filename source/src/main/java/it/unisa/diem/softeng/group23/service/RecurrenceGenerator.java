/**
 * @file RecurrenceGenerator.java
 * @brief Definisce il componente per la generazione delle occorrenze di prenotazioni ricorrenti
 */

package it.unisa.diem.softeng.group23.service;

import it.unisa.diem.softeng.group23.input.BookingRequest;
import it.unisa.diem.softeng.group23.model.Booking;
import it.unisa.diem.softeng.group23.validation.BookingValidator;

import java.util.UUID;
import java.util.List;
import java.util.ArrayList;
import java.time.LocalDate;

/**
 * @class RecurrenceGenerator
 * @brief Genera le occorrenze settimanali di una prenotazione
 * 
 * A partire dai dati di una BookingRequest, crea le prenotazioni della serie con cadenza
 * settimanale fissa, dalla data iniziale alla data di termine inclusa e sempre nella stessa fascia oraria. 
 *
 * Non verifica i dati in quanto spetta al BookingValidator.
 * Non verifica i conflitti con le prenotazioni esistenti in quanto spetta al ConflictChecker.
 * 
 * @see BookingRequest
 * @see BookingValidator
 * @see ConflictChecker
 */
public class RecurrenceGenerator
{
    /**
     * @brief Genera le prenotazioni di una serie su base settimanale
     * 
     * Ogni prenotazione riceve un nuovo identificativo e lo stesso seriesId.
     * L'ultima occorrenza è quella che cade alla data di termine o, se questa 
     * non è nello stesso giorno della settimana, l'ultima precedente.
     * 
     * @param[in] request   Dati della prenotazione
     * @param[in] seriesId  Identificativo della serie da assegnare ad ogni prenotazione generata. `null` per prenotazione singola
     * 
     * @throws IllegalArgumentException Se la richiesta di prenotazione fornita vale `null`
     * 
     * @return Lista delle prenotazioni generate, ordinate per data
     */
    public List<Booking> generate(BookingRequest request, String seriesId)
    {
        if(request == null)
            throw new IllegalArgumentException("Request cannot be null");

        List<Booking> recurrences = new ArrayList<>();
        LocalDate endDate = request.isRecurring() ? request.getSeriesEnd() : request.getDate();

        for(LocalDate date = request.getDate(); date.isBefore(endDate) || date.isEqual(endDate); date = date.plusWeeks(1))
            recurrences.add(new Booking(UUID.randomUUID().toString(), request.getClassroomId(), request.getLecturerId(), request.getType(), request.getTitle(), date, request.getStartTime(), request.getEndTime(), seriesId));

        return recurrences;
    }
}