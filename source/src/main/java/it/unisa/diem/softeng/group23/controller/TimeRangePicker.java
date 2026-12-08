/**
 * @file TimeRangePicker.java
 * @brief Controllo grafico riutilizzabile per la scelta di una fascia oraria
 */

package it.unisa.diem.softeng.group23.controller;

import it.unisa.diem.softeng.group23.model.Booking;
import it.unisa.diem.softeng.group23.model.Constraints;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.css.PseudoClass;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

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
    private static final int COLUMNS = 8;                                                            ///< Numero di orari per riga della griglia
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("HH:mm");   ///< Formato degli orari
    private static final PseudoClass SELECTED = PseudoClass.getPseudoClass("selected");              ///< Stato CSS degli estremi della fascia
    private static final PseudoClass IN_RANGE = PseudoClass.getPseudoClass("in-range");              ///< Stato CSS degli slot compresi nella fascia
    private static final PseudoClass BUSY = PseudoClass.getPseudoClass("busy");                      ///< Stato CSS degli slot occupati
    private static final PseudoClass WARNING = PseudoClass.getPseudoClass("warning");                ///< Stato CSS dell'avviso: nel giorno ci sono fasce occupate
    private static final PseudoClass CONFLICT = PseudoClass.getPseudoClass("conflict");              ///< Stato CSS dell'avviso: la fascia scelta interseca una fascia occupata

    private final ObjectProperty<LocalTime> startTime;  ///< Orario di inizio selezionato - Incluso. Vale `null` se non selezionato
    private final ObjectProperty<LocalTime> endTime;    ///< Orario di fine selezionato - Escluso. Vale `null` se non selezionato

    private final List<Button> slots = new ArrayList<>();   ///< Pulsanti della griglia: l'i-esimo rappresenta lo slot che inizia a OPENING_TIME + i slot
    private final Label caption = new Label();              ///< Didascalia: "Inizio" o "Fine" in base alla scelta attesa
    private final Label busyLabel = new Label();            ///< Avviso sulle fasce occupate
    private List<Booking> busy = List.of();                 ///< Prenotazioni le cui fasce sono segnalate come occupate


    /**
     * @brief Crea un nuovo selettore degli orari
     *
     * Crea le due liste di orari, senza alcun orario selezionato e senza fasce segnalate come occupate.
     */
    public TimeRangePicker()
    {
        startTime = new SimpleObjectProperty<>();
        endTime = new SimpleObjectProperty<>();

        TilePane grid = new TilePane(8, 8);
        grid.getStyleClass().add("trp-grid");
        grid.setPrefColumns(COLUMNS);

        long count = Duration.between(Constraints.OPENING_TIME, Constraints.CLOSING_TIME).toMinutes() / Constraints.SLOT_MINUTES;

        for(int i = 0; i < count; i++)
        {
            int index = i;

            Button slot = new Button();
            slot.getStyleClass().add("trp-time");
            slot.setMaxWidth(Double.MAX_VALUE);
            slot.setOnAction(e -> onSlot(index));

            grid.getChildren().add(slot);
            slots.add(slot);
        }

        caption.getStyleClass().add("trp-caption");

        busyLabel.getStyleClass().add("trp-busy");
        busyLabel.setWrapText(true);
        busyLabel.setMaxWidth(Double.MAX_VALUE);
        busyLabel.managedProperty().bind(busyLabel.visibleProperty());

        VBox content = new VBox(caption, grid, busyLabel);
        content.getStyleClass().add("field");
        HBox.setHgrow(content, Priority.ALWAYS);

        getChildren().add(content);
        getStyleClass().add("time-range-picker");

        startTime.addListener((obs, oldTime, newTime) -> refresh());
        endTime.addListener((obs, oldTime, newTime) -> refresh());

        refresh();
    }


    /*------------------GETTER------------------*/


    /**
     * @brief Restituisce la proprietà dell'orario di inizio selezionato
     * @return Proprietà osservabile dell'orario di inizio. Vale `null` se non selezionato
     */
    public ObjectProperty<LocalTime> startTimeProperty()
    {
        return startTime;
    }

    /**
     * @brief Restituisce la proprietà dell'orario di fine selezionato
     * @return Proprietà osservabile dell'orario di fine. Vale `null` se non selezionato
     */
    public ObjectProperty<LocalTime> endTimeProperty()
    {
        return endTime;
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
        this.busy = busy == null ? List.of() : busy.stream().sorted(Comparator.comparing(Booking::getStartTime)).toList();
        refresh();
    }

    /**
     * @brief Gestisce il clic su un pulsante della griglia
     *
     * Durante la scelta della fine, un clic sull'inizio annulla la scelta e un orario successivo
     * diventa l'ora di fine; in ogni altro caso l'orario mostrato diventa il nuovo inizio.
     *
     * @param[in] index Posizione del pulsante nella griglia
     */
    private void onSlot(int index)
    {
        LocalTime slotStart = Constraints.OPENING_TIME.plusMinutes((long) index * Constraints.SLOT_MINUTES);
        LocalTime slotEnd = slotStart.plusMinutes(Constraints.SLOT_MINUTES);

        if(startTime.get() != null && endTime.get() == null)
        {
            if(slotEnd.equals(startTime.get()))
                startTime.set(null);
            else
                endTime.set(slotEnd);
            return;
        }

        endTime.set(null);
        startTime.set(slotStart);
    }
    
    /** @brief Aggiorna la didascalia, gli orari mostrati e lo stato grafico di ogni pulsante */
    private void refresh()
    {
        LocalTime start = startTime.get();
        LocalTime end = endTime.get();
        boolean choosingEnd = start != null && end == null;

        caption.setText(choosingEnd ? "Fine" : "Inizio");

        for(int i = 0; i < slots.size(); i++)
        {
            Button slot = slots.get(i);
            LocalTime slotStart = Constraints.OPENING_TIME.plusMinutes((long) i * Constraints.SLOT_MINUTES);
            LocalTime slotEnd = slotStart.plusMinutes(Constraints.SLOT_MINUTES);
            LocalTime shown = choosingEnd ? slotEnd : slotStart;

            boolean selected = choosingEnd ? shown.equals(start) : slotStart.equals(start) || slotEnd.equals(end);
            boolean inRange = start != null && end != null && !slotStart.isBefore(start) && slotStart.isBefore(end);
            boolean occupied = busy.stream().anyMatch(b -> b.getStartTime().isBefore(slotEnd) && slotStart.isBefore(b.getEndTime()));

            slot.setText(shown.format(FORMAT));
            slot.setDisable(choosingEnd && shown.isBefore(start));
            slot.pseudoClassStateChanged(SELECTED, selected);
            slot.pseudoClassStateChanged(IN_RANGE, inRange && !selected);
            slot.pseudoClassStateChanged(BUSY, occupied);
        }
    }
}