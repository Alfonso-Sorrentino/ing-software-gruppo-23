/**
 * @file TimeRangePicker.java
 * @brief Controllo grafico riutilizzabile per la scelta di una fascia oraria
 */

package it.unisa.diem.softeng.group23.controller;

import it.unisa.diem.softeng.group23.model.Booking;

import javafx.beans.property.ObjectProperty;
import javafx.scene.layout.HBox;

import java.util.List;
import java.time.LocalTime;

/**
 * @brief Controllo grafico per scegliere l'ora di inizio e l'ora di fine di una prenotazione
 *
 * Mostra due liste di orari, "Dalle" e "Alle", con fasce orarie che vanno da `Constraints.OPENING_TIME` 
 * a `Constraints.CLOSING_TIME` con un passo di `Constraints.SLOT_MINUTES`.
 * L'operatore sceglie gli orari da liste e non li digita.
 * L'orario di inizio e quello di fine selezionati sono esposti come proprietà osservabili, da cui il controller
 * che lo contiene legge la fascia scelta. 
 * La fascia è l'intervallo [inizio, fine).
 *
 * Il controllo non verifica la validità della fascia, che spetta invece al `BookingValidator`, e non
 * accede ai servizi né all'archivio: le prenotazioni già presenti gli sono passate dal chiamante.
 *
 * @see Booking
 * @see BookingFormController
 * @see Contraints
 */
public class TimeRangePicker extends HBox
{
    private final ObjectProperty<LocalTime> startTime;  ///< Orario di inizio selezionato - Incluso. Vale `null` se non selezionato
    private final ObjectProperty<LocalTime> endTime;    ///< Orario di fine selezionato - Escluso. Vale `null` se non selezionato


    /**
     * @brief Crea un nuovo selettore degli orari
     *
     * Crea le due liste di orari, senza alcun orario selezionato e senza fasce segnalate come occupate.
     */
    public TimeRangePicker()
    {
        throw new UnsupportedOperationException("Da implementare");
    }


    /*------------------GETTER------------------*/


    /**
     * @brief Restituisce la proprietà dell'orario di inizio selezionato
     * @return Proprietà osservabile dell'orario di inizio. Vale `null` se non selezionato
     */
    public ObjectProperty<LocalTime> startTimeProperty()
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la proprietà dell'orario di fine selezionato
     * @return Proprietà osservabile dell'orario di fine. Vale `null` se non selezionato
     */
    public ObjectProperty<LocalTime> endTimeProperty()
    {
        throw new UnsupportedOperationException("Da implementare");
    }


    /*------------------METHODS------------------*/


    /**
     * @brief Segnala nelle liste le fasce già occupate da prenotazioni esistenti
     *
     * Serve ad aiutare l'operatore a evitare i conflitti. 
     * Si considerano solo gli orari delle prenotazioni, quindi il chiamante passa quelle del giorno 
     * e dell'aula o del docente interessati.
     * Il suggerimento non sostituisce il controllo dei conflitti di `ConflictChecker`, che è eseguito 
     * comunque alla conferma. 
     * Una lista vuota rimuove ogni segnalazione.
     *
     * @param[in] busy Prenotazioni esistenti le cui fasce orarie sono da segnalare come occupate
     */
    public void setBusySlots(List<Booking> busy)
    {
        throw new UnsupportedOperationException("Da implementare");
    }
}