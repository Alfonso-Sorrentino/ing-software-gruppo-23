/**
 * @file TimeRangePicker.java
 * @brief Controllo grafico riutilizzabile per la scelta di una fascia oraria
 */

package it.unisa.diem.softeng.group23.controller;

import it.unisa.diem.softeng.group23.model.Booking;
import it.unisa.diem.softeng.group23.model.Constraints;

import java.util.ArrayList;
import java.util.List;
import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.css.PseudoClass;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

/**
 * @class TimeRangePicker
 * @brief Controllo grafico per scegliere l'ora di inizio e l'ora di fine di una prenotazione
 *
 * Mostra una griglia fissa di orari, ogni `Constraints.SLOT_MINUTES` minuti, da `Constraints.OPENING_TIME`
 * a `Constraints.CLOSING_TIME` compreso. L'orario di chiusura è valido solo come fine. La griglia non
 * cambia mai, né nel testo né nella disposizione.
 *
 * Il primo clic sceglie l'ora di inizio, il secondo l'ora di fine, che deve essere successiva.
 * Un clic su un orario precedente o uguale all'inizio ricomincia da quello. A fascia completa un clic ricomincia.
 *
 * Gli slot occupati da prenotazioni esistenti sono evidenziati come suggerimento: il controllo dei
 * conflitti resta compito di `ConflictChecker`, alla conferma.
 * 
 * @see Booking
 * @see BookingFormController
 * @see Constraints
 */
public class TimeRangePicker extends VBox
{
    private static final int COLUMNS = 5;                                                            ///< Numero di orari per riga della griglia
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("HH:mm");   ///< Formato degli orari
    private static final PseudoClass SELECTED = PseudoClass.getPseudoClass("selected"); ///< Stato CSS degli estremi della fascia
    private static final PseudoClass IN_RANGE = PseudoClass.getPseudoClass("in-range"); ///< Stato CSS degli slot compresi nella fascia
    private static final PseudoClass BUSY = PseudoClass.getPseudoClass("busy");         ///< Stato CSS degli slot occupati

    private final ObjectProperty<LocalTime> startTime;      ///< Orario di inizio selezionato - Incluso. Vale `null` se non selezionato
    private final ObjectProperty<LocalTime> endTime;        ///< Orario di fine selezionato - Escluso. Vale `null` se non selezionato

    private final List<Button> slots = new ArrayList<>();   ///< Pulsanti della griglia: l'i-esimo rappresenta l'orario OPENING_TIME + i slot
    private final Label caption = new Label();              ///< Didascalia: "Inizio" o "Fine" in base alla scelta attesa
    private final Label summary = new Label();              ///< Riepilogo della fascia scelta
    private List<Booking> busy = List.of();                 ///< Prenotazioni le cui fasce sono segnalate come occupate


    /**
     * @brief Crea un nuovo selettore degli orari
     *
     * Crea una griglia di orari, senza alcun orario selezionato e senza fasce segnalate come occupate.
     */
    public TimeRangePicker()
    {
        startTime = new SimpleObjectProperty<>();
        endTime = new SimpleObjectProperty<>();

        GridPane grid = new GridPane();
        grid.getStyleClass().add("trp-grid");

        for(int c = 0; c < COLUMNS; c++)
        {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(100.0 / COLUMNS);
            grid.getColumnConstraints().add(column);
        }

        // +1 is added to include in the grid also the closing time
        long count = Duration.between(Constraints.OPENING_TIME, Constraints.CLOSING_TIME).toMinutes() / Constraints.SLOT_MINUTES + 1;

        for(int i = 0; i < count; i++)
        {
            int index = i;

            Button slot = new Button(slotStart(i).format(FORMAT));
            slot.getStyleClass().add("trp-time");
            slot.setMaxWidth(Double.MAX_VALUE);
            slot.setOnAction(e -> onSlot(index));

            grid.add(slot, i % COLUMNS, i / COLUMNS);
            slots.add(slot);
        }

        caption.getStyleClass().add("trp-caption");
        summary.getStyleClass().add("trp-summary");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox legend = new HBox(legendItem("Occupato", "trp-swatch-busy"), legendItem("Fascia scelta", "trp-swatch-selected"));
        legend.getStyleClass().add("trp-legend");

        HBox footer = new HBox(summary, spacer, legend);
        footer.getStyleClass().add("trp-footer");

        getChildren().addAll(caption, grid, footer);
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
     * @brief Segnala nella griglia le fasce già occupate da prenotazioni esistenti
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
        this.busy = busy == null ? List.of() : List.copyOf(busy);
        refresh();
    }

    /**
     * @brief Gestisce il clic su un orario della griglia
     *
     * Se è stato scelto solo l'inizio e l'orario cliccato è successivo, questo diventa la fine della fascia.
     * In ogni altro caso diventa il nuovo inizio, tranne l'orario di chiusura, che è valido solo come fine.
     *
     * @param[in] index Posizione del pulsante nella griglia
     */
    private void onSlot(int index)
    {
        LocalTime time = slotStart(index);
        LocalTime start = startTime.get();
        boolean choosingEnd = start != null && endTime.get() == null;

        if(choosingEnd && time.isAfter(start))
        {
            endTime.set(time);
            return;
        }

        if(time.equals(Constraints.CLOSING_TIME))
            return;

        endTime.set(null);
        startTime.set(time);
    }
    
    /** @brief Aggiorna la didascalia, gli orari mostrati e lo stato grafico di ogni pulsante */
    private void refresh()
    {
        LocalTime start = startTime.get();
        LocalTime end = endTime.get();
        boolean choosingEnd = start != null && end == null;

        caption.setText(choosingEnd ? "Scegli l'ora di fine" : "Scegli l'ora di inizio");

        if(start == null)
            summary.setText("Nessuna fascia scelta");
        else if(end == null)
            summary.setText("Dalle " + start.format(FORMAT) + " …");
        else
            summary.setText(start.format(FORMAT) + " – " + end.format(FORMAT));

        for(int i = 0; i < slots.size(); i++)
        {
            Button slot = slots.get(i);
            LocalTime time = slotStart(i);
            LocalTime slotEnd = time.plusMinutes(Constraints.SLOT_MINUTES);

            boolean edge = time.equals(start) || time.equals(end);
            boolean inRange = start != null && end != null && time.isAfter(start) && time.isBefore(end);

            // La fine è esclusa dalla fascia: non è in conflitto con una prenotazione che inizia a quell'ora
            boolean occupied = !time.equals(end) && busy.stream().anyMatch(b -> b.getStartTime().isBefore(slotEnd) && time.isBefore(b.getEndTime()));

            slot.pseudoClassStateChanged(SELECTED, edge);
            slot.pseudoClassStateChanged(IN_RANGE, inRange);
            slot.pseudoClassStateChanged(BUSY, occupied);
        }
    }

    /**
     * @brief Calcola l'orario rappresentato da un pulsante della griglia
     * @param[in] index Posizione del pulsante nella griglia
     * @return Ora di apertura più `index` slot
     */
    private static LocalTime slotStart(int index)
    {
        return Constraints.OPENING_TIME.plusMinutes((long) index * Constraints.SLOT_MINUTES);
    }

    /**
     * @brief Crea una voce della legenda, con un quadratino colorato e il testo
     *
     * @param[in] text        Testo della voce
     * @param[in] swatchClass Classe di stile del quadratino, che ne stabilisce il colore
     *
     * @return Etichetta della voce
     */
    private static Label legendItem(String text, String swatchClass)
    {
        Region swatch = new Region();
        swatch.getStyleClass().addAll("trp-swatch", swatchClass);

        Label item = new Label(text, swatch);
        item.getStyleClass().add("trp-legend-item");
        return item;
    }
}