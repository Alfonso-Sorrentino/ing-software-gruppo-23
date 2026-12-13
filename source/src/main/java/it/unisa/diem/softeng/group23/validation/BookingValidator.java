/**
 * @file BookingValidator.java
 * @brief Validazione e normalizzazione dei dati di una prenotazione
 */

package it.unisa.diem.softeng.group23.validation;

import it.unisa.diem.softeng.group23.model.Constraints;
import it.unisa.diem.softeng.group23.input.BookingRequest;
import it.unisa.diem.softeng.group23.exception.Field;
import it.unisa.diem.softeng.group23.exception.ValidationException;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * @brief Verifica i vincoli sintattici e semantici sui dati di una prenotazione
 *
 * Controlla la presenza dei campi obbligatori, la lunghezza del titolo, i vincoli della fascia
 * oraria e, per le prenotazioni ricorrenti, la data di termine della serie.
 *
 * Il validatore rimuove gli spazi iniziali e finali dei testi e restituisce i dati normalizzati.
 * Se uno o più vincoli sono violati solleva una `ValidationException` che associa a ogni campo
 * errato il relativo messaggio di errore.
 *
 * Non verifica le regole che richiedono la lettura dell'archivio come l'esistenza di aula e docente 
 * ed eventuali conflitti, che invece spettano a `BookingService` e a `ConflictChecker`.
 * 
 * L'istante corrente è letto da un Clock passato al costruttore, per rendere i test riproducibili.
 *
 * @see it.unisa.diem.softeng.group23.service.BookingService
 * @see it.unisa.diem.softeng.group23.service.ConflictChecker
 * @see BookingRequest
 * @see Constraints
 */
public class BookingValidator 
{
    private final Clock clock;    ///< Riferimento temporale sull'istante corrente
    

    /**
     * @brief Crea un nuovo validatore delle prenotazioni
     * @param[in] clock Riferimento temporale da cui ricavare data e ora correnti
     */
    public BookingValidator(Clock clock)
    {
        this.clock = clock;
    }


    /*------------------METHODS------------------*/


    /**
     * @brief Verifica i vincoli di una richiesta di prenotazione e ne restituisce la versione normalizzata
     * 
     * Controlla la presenza di aula, docente e tipo di attività, la lunghezza del titolo,
     * i vincoli sulla fascia oraria e, per le prenotazioni ricorrenti, che la data di termine 
     * non preceda la data della prima occorrenza.
     * La richiesta è immutabile: la versione normalizzata è una nuova istanza.
     * 
     * @param[in] request Richiesta di prenotazione, singola o ricorrente, da verificare
     * 
     * @throws IllegalArgumentException Se il parametro fornito vale `null`
     * @throws ValidationException Se uno o più campi non rispettano i vincoli: l'eccezione associa ad ogni campo errato il relativo messaggio
     * 
     * @return Nuova richiesta con i dati normalizzati
     */
    public BookingRequest validate(BookingRequest request) throws ValidationException
    {
        if(request == null)
            throw new IllegalArgumentException("Booking request cannot be null");

        Map<Field, String> errors = new HashMap<>();

        if(isBlank(request.getClassroomId()))
            errors.put(Field.CLASSROOM, "Selezionare un'aula");

        if(isBlank(request.getLecturerId()))
            errors.put(Field.LECTURER, "Selezionare un docente");

        if(request.getType() == null)
            errors.put(Field.TYPE, "Selezionare il tipo di attività");

        if(isBlank(request.getTitle()))
            errors.put(Field.TITLE, "La denominazione è obbligatoria");
        else if(request.getTitle().trim().length() > Constraints.MAX_TITLE_LENGTH)
            errors.put(Field.TITLE, "La denominazione può avere al massimo " + Constraints.MAX_TITLE_LENGTH + " caratteri");

        checkSlot(request.getDate(), request.getStartTime(), request.getEndTime(), errors);

        if(request.isRecurring() && request.getDate() != null && request.getSeriesEnd().isBefore(request.getDate()))
            errors.put(Field.SERIES_END, "La data di termine non può precedere la data della prenotazione");

        if(!errors.isEmpty())
            throw new ValidationException(errors);

        return new BookingRequest(request.getClassroomId(), request.getLecturerId(), request.getType(), request.getTitle().trim(), request.getDate(), request.getStartTime(), request.getEndTime(), request.getSeriesEnd());
    }

    /**
     * @brief Verifica che una fascia oraria rispetti i vincoli di prenotazione
     *
     * Controlla che la data cada tra lunedì e sabato, che l'orario sia compreso tra 
     * le 08:00 e le 20:00 con passo di 30 minuti, che la fine sia successiva all'inizio 
     * e che l'inizio non sia anteriore al momento corrente.
     * La fascia è l'intervallo [start, end): chiuso a sinistra e aperto a destra.
     * 
     * @param[in] date   Giorno della fascia
     * @param[in] start  Ora di inizio della fascia - Inclusa
     * @param[in] end    Ora di fine della fascia - Esclusa
     * 
     * @throws ValidationException Se uno o più campi non rispettano i vincoli: l'eccezione associa ad ogni campo errato il relativo messaggio
     */
    public void validateSlot(LocalDate date, LocalTime start, LocalTime end) throws ValidationException
    {
        Map<Field, String> errors = new HashMap<>();

        checkSlot(date, start, end, errors);

        if(!errors.isEmpty())
            throw new ValidationException(errors);
    }

    /**
     * @brief Controlla data, inizio e fine di una fascia e aggiunge alla mappa gli errori trovati
     * 
     * È usato sia da validateSlot sia da validate, così le regole sulla fascia sono scritte una sola volta.
     * 
     * @param[in]  date    Giorno della fascia
     * @param[in]  start   Ora di inizio della fascia
     * @param[in]  end     Ora di fine della fascia
     * @param[out] errors  Mappa a cui aggiungere gli errori trovati
     */
    private void checkSlot(LocalDate date, LocalTime start, LocalTime end, Map<Field, String> errors)
    {
        // Data
        if(date == null)
            errors.put(Field.DATE, "La data è obbligatoria");
        else if(!Constraints.WORKING_DAYS.contains(date.getDayOfWeek()))
            errors.put(Field.DATE, "Si può prenotare solo dal lunedì al sabato");

        // Ora di inizio
        if(start == null)
            errors.put(Field.START_TIME, "L'ora di inizio è obbligatoria");
        else if(start.isBefore(Constraints.OPENING_TIME))
            errors.put(Field.START_TIME, "Non si può iniziare prima delle " + Constraints.OPENING_TIME);
        else if(start.getMinute() % Constraints.SLOT_MINUTES != 0)
            errors.put(Field.START_TIME, "L'ora di inizio deve essere un multiplo di " + Constraints.SLOT_MINUTES + " minuti");
        else if(date != null && LocalDateTime.of(date, start).isBefore(LocalDateTime.now(clock)))
            errors.put(Field.START_TIME, "Non si può prenotare nel passato");

        // Ora di fine
        if(end == null)
            errors.put(Field.END_TIME, "L'ora di fine è obbligatoria");
        else if(end.isAfter(Constraints.CLOSING_TIME))
            errors.put(Field.END_TIME, "Non si può finire dopo le " + Constraints.CLOSING_TIME);
        else if(end.getMinute() % Constraints.SLOT_MINUTES != 0)
            errors.put(Field.END_TIME, "L'ora di fine deve essere un multiplo di " + Constraints.SLOT_MINUTES + " minuti");
        else if(start != null && !end.isAfter(start))
            errors.put(Field.END_TIME, "L'ora di fine deve essere successiva all'ora di inizio");
    }

    /**
     * @brief Verifica se un testo è assente o contiene solo spazi
     * 
     * @param[in] text Testo da verificare
     * 
     * @return `true` se il testo è `null` o vuoto dopo aver tolto gli spazi, `false` altrimenti
     */
    private boolean isBlank(String text)
    {
        return text == null || text.trim().isEmpty();
    }
}