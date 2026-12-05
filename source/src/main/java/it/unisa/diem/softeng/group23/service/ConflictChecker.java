/**
 * @file ConflictChecker.java
 * 
 * @brief Controllo delle sovrapposizioni tra prenotazioni
 */

package it.unisa.diem.softeng.group23.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

import it.unisa.diem.softeng.group23.model.Booking;
import it.unisa.diem.softeng.group23.exceptions.ConflictExceptio;

/**
 * @class ConflictChecker
 * 
 * @brief Verifica che una prenotazione non si sovrapponga ad oltre per aula o per docente
 * 
 * Due prenotazioni si sovrappongono se cadono nello stesso giorno e i loro intervalli
 * orari si intersecano. Gli intervalli sono semiaperti [inizio, fine): quindi una prenotazione 
 * che termina alle 10:00 non è in conflitto con una che inizia alle 10:00
 * 
 * Sono considerate le prenotazioni attive, ossia non ancora iniziate rispetto al giorno e all'ora
 * corrente. La classe non ha stato, e quindi la data e l'ora corrente sono passati come parametro
 * in modo da poter avere anche dei test riproducibili
 * 
 * @see BookingService 
 * @see ConflictException
 */
public class ConflictChecker {
    
    /**
     * @brief Crea un controllore di conflitti
     */
    public ConflictChecker()
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @beirf Verifica che una nuova prenotazione non sia in conflitto con quelle esistenti
     * 
     * @param[in] candicate Prenotazione da verificare, non ancora prensente nell'archivio
     * @param[in] existing  Prenotazioni presenti nell'arcivio
     * @param[in] now       Data e ora corrente
     * 
     * @throws ConflictException se candidate si sovrappone a una prenotazione attiva:
     *                           con tipo ConflictKind::CLASSROOM se l'aula è occupata,
     *                           ConflictKind::LECTURER se il docente è impegnato. L'eccezione
     *                           contiene la prenotazione esistente in conflitto.
     */
    public void check(Booking candicate, List<Booking> existing, LocalDateTime now) throws ConflictException
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Verifica che una prenotazione non sia in conflitto con quelle esistenti,
     *        escludendo quelle indicate
     *
     * Le prenotazioni escluse sono quelle che candidate sostituisce: senza esclusione
     * una prenotazione modificata risulterebbe in conflitto con la propria versione
     * precedente
     *
     * I conflitti per aula sono verificati prima di quelli per docente
     * Il controllo si interrompe al primo conflitto.
     *
     * @param[in] candidate   Prenotazione da verificare
     * @param[in] existing    Prenotazioni presenti nell'archivio, eventualmente vuota.
     * @param[in] excludedIds Identificativi delle prenotazioni da ignorare, eventualmente vuoto.
     * @param[in] now         Data e ora corrente, usato per ignorare le prenotazioni concluse
     *
     * @throws ConflictException se candidate si sovrappone a una prenotazione attiva non
     *                           esclusa: con tipo ConflictKind::CLASSROOM se l'aula è occupata,
     *                           ConflictKind::LECTURER se il docente è impegnato. L'eccezione
     *                           contiene la prenotazione esistente in conflitto.
     */
    public void check(Booking candidate, List<Booking> existing, Set<String> excludedIds, LocalDateTime now) throws ConflictException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Indica se un'aula è libera in una fascia oraria
     *
     * Non verifica la validità della fascia, che è responsabilità di {@ref BookingValidator}
     *
     * @param[in] classroomId Identificativo dell'aula
     * @param[in] date        Giorno della fascia
     * @param[in] start       Ora di inizio della fascia
     * @param[in] end         Ora di fine della fascia, successiva a start
     * @param[in] existing    Prenotazioni presenti nell'archivio, eventualmente vuota.
     * @param[in] now         Momento corrente, usato per ignorare le prenotazioni concluse
     *
     * @return true se nessuna prenotazione attiva dell'aula si sovrappone alla fascia,
     *         false altrimenti.
     */
    public boolean isFree(String classroomId, LocalDate date, LocalTime start, LocalTime end,
                          List<Booking> existing, LocalDateTime now) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
