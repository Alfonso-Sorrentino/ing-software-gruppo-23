/**
 * @file ConflictChecker.java
 * @brief Controllo delle sovrapposizioni tra prenotazioni
 */

package it.unisa.diem.softeng.group23.service;

import it.unisa.diem.softeng.group23.model.Booking;
import it.unisa.diem.softeng.group23.exception.ConflictException;
import it.unisa.diem.softeng.group23.exception.ConflictKind;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

/**
 * @class ConflictChecker
 * @brief Verifica che una prenotazione non si sovrapponga ad oltre per aula o per docente
 * 
 * Due prenotazioni si sovrappongono se:
 * - hanno la stessa aula
 * - hanno lo steso docente
 * - cadono nello stesso giorno
 * - le loro fasce orarie si intersecano
 * 
 * Gli intervalli orari sono semiaperti [inizio, fine): quindi una prenotazione che termina 
 * alle 10:00 non è in conflitto con una che inizia alle 10:00
 * 
 * Sono considerate solo le prenotazioni attive, cioè programmate o in corso: quelle già concluse 
 * rispetto alla data e all'ora corrente sono ignorate.
 * La classe non ha stato quindi la data e l'ora corrente sono passati come parametro, in modo da 
 * poter avere anche dei test riproducibili
 * 
 * @see BookingService 
 * @see ConflictException
 */
public class ConflictChecker
{ 


    /*------------------METHODS------------------*/

    
    /**
     * @brief Verifica che una nuova prenotazione non sia in conflitto con quelle esistenti
     * 
     * @param[in] candidate  Prenotazione da verificare, non ancora prensente nell'archivio
     * @param[in] existing   Prenotazioni presenti nell'arcivio
     * @param[in] now        Data e ora corrente
     * 
     * @throws ConflictException Se `candidate` si sovrappone a una prenotazione attiva e trasporta:
     *                           - `ConflictKind.CLASSROOM` se l'aula è occupata
     *                           - `ConflictKind.LECTURER` se il docente è impegnato
     */
    public void check(Booking candidate, List<Booking> existing, LocalDateTime now) throws ConflictException
    {
        check(candidate, existing, Set.of(), now);
    }

    /**
     * @brief Verifica che una prenotazione non sia in conflitto con quelle esistenti, escludendo quelle indicate
     *
     * Le prenotazioni escluse sono quelle che `candidate` sostituisce: senza esclusione una prenotazione 
     * modificata risulterebbe in conflitto con la propria versione precedente.
     * Il controllo si interrompe al primo conflitto.
     *
     * @param[in] candidate     Prenotazione da verificare
     * @param[in] existing      Prenotazioni presenti nell'archivio
     * @param[in] excludedIds   Identificativi delle prenotazioni da ignorare
     * @param[in] now           Data e ora corrente
     *
     * @throws ConflictException Se `candidate` si sovrappone a una prenotazione attiva e trasporta:
     *                           - `ConflictKind.CLASSROOM` se l'aula è occupata
     *                           - `ConflictKind.LECTURER` se il docente è impegnato
     */
    public void check(Booking candidate, List<Booking> existing, Set<String> excludedIds, LocalDateTime now) throws ConflictException
    {
        for(Booking other : existing)
        {
            if(!excludedIds.contains(other.getId()) && !other.isConcluded(now) && other.overlaps(candidate.getDate(), candidate.getStartTime(), candidate.getEndTime()))
            {
                if(other.getClassroomId().equals(candidate.getClassroomId()))
                    throw new ConflictException(ConflictKind.CLASSROOM, other);

                if(other.getLecturerId().equals(candidate.getLecturerId()))
                    throw new ConflictException(ConflictKind.LECTURER, other);
            }
        }
    }

    /**
     * @brief Indica se un'aula è libera in una fascia oraria
     *
     * Considera solo l'aula, non il docente. 
     * Non verifica la validità della fascia, che è responsabilità di BookingValidator
     *
     * @param[in] classroomId   Identificativo dell'aula
     * @param[in] date          Giorno della fascia
     * @param[in] startTime     Ora di inizio della fascia
     * @param[in] endTime       Ora di fine della fascia
     * @param[in] existing      Prenotazioni presenti nell'archivio
     * @param[in] now           Data e ora corrente
     *
     * @return `true` se nessuna prenotazione attiva dell'aula si sovrappone alla fascia, `false` altrimenti
     */
    public boolean isFree(String classroomId, LocalDate date, LocalTime startTime, LocalTime endTime, List<Booking> existing, LocalDateTime now)
    {
        List<Booking> classBooking = existing.stream().filter(b -> b.getClassroomId().equals(classroomId)).toList();

        for(Booking booking : classBooking)
        {
            if(!booking.isConcluded(now) && booking.overlaps(date, startTime, endTime))
                return false;
        }

        return true;
    }
}