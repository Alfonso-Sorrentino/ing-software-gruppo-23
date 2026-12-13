/**
 * @file CalendarController.java
 * @brief Controller dell'area Calendario
 */

package it.unisa.diem.softeng.group23.controller;

import it.unisa.diem.softeng.group23.model.Classroom;
import it.unisa.diem.softeng.group23.model.Booking;
import it.unisa.diem.softeng.group23.model.Constraints;
import it.unisa.diem.softeng.group23.service.BookingService;
import it.unisa.diem.softeng.group23.service.ClassroomService;

import java.util.List;
import java.util.Locale;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.time.DayOfWeek;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;

import javafx.fxml.FXML;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.DatePicker;
import javafx.scene.control.DateCell;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.Priority;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

import javafx.beans.binding.DoubleBinding;

/**
 * @class CalendarController
 * @brief Mostra l'occupazione delle aule in una vista giornaliera o settimanale, in sola consultazione
 *
 * Per ogni aula è disegnata una riga con la linea temporale dalle 08:00 alle 20:00, su cui
 * sono posizionate le prenotazioni del periodo visualizzato. La vista giornaliera mostra la
 * data selezionata mentre la vista settimanale mostra i giorni da lunedì a sabato della settimana
 * che contiene la data selezionata.
 *
 * La vista viene ridisegnata da `MainController`, tramite `refresh()`, dopo ogni modifica
 * salvata nell'archivio.
 *
 * @see BookingService
 * @see MainController
 */
public class CalendarController
{
    private static final Locale LOCALE = Locale.ITALIAN;            ///< Lingua di date e giorni

    private static final DateTimeFormatter DAY_TITLE = DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", LOCALE);      ///< Titolo della vista giornaliera
    private static final DateTimeFormatter WEEK_FROM = DateTimeFormatter.ofPattern("d MMMM", LOCALE);                ///< Primo giorno nel titolo della vista settimanale
    private static final DateTimeFormatter WEEK_TO = DateTimeFormatter.ofPattern("d MMMM yyyy", LOCALE);             ///< Ultimo giorno nel titolo della vista settimanale
    private static final DateTimeFormatter DAY_NAME = DateTimeFormatter.ofPattern("EEE", LOCALE);                    ///< Nome del giorno nell'intestazione settimanale
    private static final DateTimeFormatter DAY_NUMBER = DateTimeFormatter.ofPattern("d");                            ///< Numero del giorno nell'intestazione settimanale
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");                         ///< Data nei dettagli di una prenotazione
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");                              ///< Formattazione orari
     private static final DateTimeFormatter HOUR = DateTimeFormatter.ofPattern("HH");                                ///< Ora nell'intestazione della vista giornaliera

    private static final int WEEK_LENGTH = 6;                       ///< Giorni mostrati nella vista settimanale
    private static final double BLOCK_GAP = 8;                      ///< Spazio sopra e sotto un blocco di prenotazione nella vista giornaliera
    private static final double ROOM_COLUMN_WIDTH = 170;            ///< Larghezza della colonna delle aule
    private static final double DAY_COLUMN_WIDTH = 80;              ///< Larghezza di partenza delle colonne dei giorni

    private static final double TRACK_HEIGHT = 65;                  ///< Altezza della linea temporale di un'aula
    private static final double HEADER_HEIGHT = 25;                 ///< Altezza della riga delle ore nella vista giornaliera
    private static final double OPENING_MINUTES = ChronoUnit.MINUTES.between(Constraints.OPENING_TIME, Constraints.CLOSING_TIME);    ///< Durata della fascia di apertura in minuti

    private final ClassroomService classroomService;                ///< Servizio da cui leggere le aule da mostrare
    private final BookingService bookingService;                    ///< Servizio da cui leggere le prenotazioni del periodo visualizzato
    private final Clock clock;                                      ///< Riferimento temporale sull'istante corrente

    @FXML private ToggleGroup viewMode;                             ///< Gruppo dei selettori della vista
    @FXML private ToggleButton dayMode;                             ///< Selettore della vista giornaliera
    @FXML private ToggleButton weekMode;                            ///< Selettore della vista settimanale

    @FXML private DatePicker datePicker;                            ///< Selettore della data di riferimento del periodo visualizzato
    @FXML private Label dayTitle;                                   ///< Titolo con il giorno o la settimana visualizzati
    @FXML private Label summaryLabel;                               ///< Riepilogo del numero di prenotazioni

    @FXML private VBox rowsBox;                                     ///< Contenitore delle righe del calendario, una per aula


    /**
     * @brief Crea il controller con le dipendenze necessarie
     *
     * @param[in] classroomService  Servizio delle aule 
     * @param[in] bookingService    Servizio delle prenotazioni
     * @param[in] clock             Riferimento temporale da cui ricavare data e ora correnti
     * 
     * @throws IllegalArgumentException Se almeno uno dei parametri forniti vale `null`
     */
    public CalendarController(ClassroomService classroomService, BookingService bookingService, Clock clock) 
    {
        if(classroomService == null || bookingService == null || clock == null)
            throw new IllegalArgumentException("Calendar Controller dependencies cannot be null");

        this.classroomService = classroomService;
        this.bookingService = bookingService;
        this.clock = clock;
    }


    /*------------------METHODS------------------*/


    /**
     * @brief Prepara la vista dopo il caricamento del file FXML
     *
     * Invocato automaticamente da `FXMLLoader`. Seleziona la vista giornaliera e la data
     * corrente, collega a `refresh()` i cambiamenti di vista e di data scelti dall'operatore 
     * e disegna il calendario iniziale.
     * 
     * Avvia inoltre un aggiornamento automatico ogni minuto, che sposta l'indicatore dell'ora 
     * corrente e aggiorna lo stato delle prenotazioni concluse.
     */
    @FXML
    public void initialize()
    {
        datePicker.setEditable(false);
        
        datePicker.skinProperty().addListener((obs, oldSkin, newSkin) -> {
            StackPane arrowButton = (StackPane) datePicker.lookup(".arrow-button");
            Icon icon = new Icon();
            icon.setName("CALENDAR");
            icon.setSize(16);
            arrowButton.getChildren().add(icon);
        });

        datePicker.setDayCellFactory(picker -> new DateCell()
        {
            @Override
            public void updateItem(LocalDate date, boolean empty)
            {
                super.updateItem(date, empty);
                setDisable(empty || !isWorkingDay(date));
            }
        });

        viewMode.selectToggle(dayMode);
        onToday();

        viewMode.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            if(newToggle == null)
                viewMode.selectToggle(oldToggle);
            else
                refresh();
        });
        datePicker.valueProperty().addListener((obs, oldDate, newDate) -> refresh());

        Timeline minuteTimer = new Timeline(new KeyFrame(Duration.minutes(1), event -> refresh()));
        minuteTimer.setCycleCount(Animation.INDEFINITE);
        minuteTimer.play();

        refresh();
    }

    /**
     * @brief Sposta la vista al periodo precedente
     *
     * Nella vista giornaliera torna al giorno lavorativo precedente, saltando la domenica.
     * Nella vista settimanale torna alla settimana precedente.
     */
    @FXML
    public void onPrevious()
    {
        shiftDate(-1);
    }

    /**
     * @brief Sposta la vista al periodo successivo
     *
     * Nella vista giornaliera passa al giorno lavorativo successivo, saltando la domenica.
     * Nella vista settimanale passa alla settimana successiva.
     */
    @FXML
    public void onNext()
    {
        shiftDate(1);
    }

    /** @brief Riporta la vista alla data corrente, ricavata dal riferimento temporale */
    @FXML
    public void onToday()
    {
        LocalDate today = LocalDate.now(clock);
        datePicker.setValue(isWorkingDay(today) ? today : today.plusDays(1));
    }

    /**
     * @brief Sposta la data selezionata avanti o indietro di un periodo
     *
     * Nella vista settimanale si sposta di una settimana; in quella giornaliera di un giorno,
     * saltando la domenica.
     *
     * @param[in] step -1 per tornare indietro, 1 per andare avanti
     */
    private void shiftDate(int step)
    {
        LocalDate date = datePicker.getValue();

        if(weekMode.isSelected())
            date = date.plusWeeks(step);
        else
        {
            date = date.plusDays(step);
            if(!isWorkingDay(date))
                date = date.plusDays(step);
        }

        datePicker.setValue(date);
    }

    /**
     * @brief Indica se una data cade in un giorno lavorativo
     *
     * @param[in] date Data da verificare
     *
     * @return `true` se la data cade in un giorno lavorativo, `false` altrimenti
     */
    private boolean isWorkingDay(LocalDate date)
    {
        return Constraints.WORKING_DAYS.contains(date.getDayOfWeek());
    }

    /**
     * @brief Ridisegna le righe del calendario per la vista e la data selezionate
     *
     * Invocato da `MainController` dopo ogni modifica salvata nell'archivio e dai cambi di
     * vista e di data scelti dall'operatore.
     * 
     * Legge le aule, ordinate per codice, e le prenotazioni del periodo selezionato, poi 
     * disegna la vista giornaliera o quella settimanale.
     * Se l'archivio non contiene aule mostra un messaggio che invita a inserirne una.
     */
    public void refresh()
    {
        LocalDate date = datePicker.getValue();
        boolean week = weekMode.isSelected();
        LocalDate from = week ? date.with(DayOfWeek.MONDAY) : date;
        LocalDate to = week ? from.plusDays(WEEK_LENGTH - 1) : date;

        String dayText = from.format(DAY_TITLE);
        dayTitle.setText(week ? "Settimana dal " + from.format(WEEK_FROM) + " al " + to.format(WEEK_TO) : Character.toUpperCase(dayText.charAt(0)) + dayText.substring(1));

        rowsBox.getChildren().clear();
        
        List<Classroom> classrooms = classroomService.getAll();
        if(classrooms.isEmpty())
        {
            summaryLabel.setText("Nessuna aula registrata a sistema");
            Label empty = new Label("Inserire un'aula per consultarne le prenotazioni");
            empty.getStyleClass().add("cal-empty");
            rowsBox.getChildren().add(empty);
            return;
        }

        List<Booking> bookings = bookingService.getBetween(from, to);
        if(bookings.size() == 0)
            summaryLabel.setText("Non ci sono prenotazioni per il periodo indicato");
        else
            summaryLabel.setText("Prenotazioni per il periodo indicato: " + bookings.size());

        if(week)
            showWeek(from, classrooms, bookings);
        else
            showDay(classrooms, bookings);
    }

    /**
     * @brief Disegna la vista giornaliera: una linea temporale dalle 08:00 alle 20:00 per ogni aula
     *
     * L'intestazione riporta le ore, centrate sulle rispettive linee della griglia.
     * Ogni linea temporale mostra la griglia delle ore e delle mezz'ore e tratteggia la parte
     * del giorno già trascorsa. Ogni prenotazione è posizionata in proporzione al proprio orario.
     *
     * @param[in] classrooms  Aule da mostrare
     * @param[in] bookings    Prenotazioni del giorno visualizzato
     */
    private void showDay(List<Classroom> classrooms, List<Booking> bookings)
    {
        VBox content = new VBox();

        Region corner = new Region();
        corner.setMinWidth(ROOM_COLUMN_WIDTH);

        Pane hours = new Pane();
        hours.setPrefWidth(0);
        HBox.setHgrow(hours, Priority.ALWAYS);

        for(LocalTime hour = Constraints.OPENING_TIME; hour.isBefore(Constraints.CLOSING_TIME); hour = hour.plusHours(1))
        {
            Label label = new Label(hour.format(HOUR));
            label.getStyleClass().add("cal-hour-label");
            label.layoutXProperty().bind(hours.widthProperty().multiply(position(hour)).subtract(label.widthProperty().divide(2)));
            label.layoutYProperty().bind(hours.heightProperty().subtract(label.heightProperty()).divide(2));
            hours.getChildren().add(label);
        }

        HBox header = new HBox(corner, hours);
        header.getStyleClass().addAll("cal-axis", "cal-header-row");
        header.setMinHeight(HEADER_HEIGHT);
        header.setPrefHeight(HEADER_HEIGHT);
        header.setMaxHeight(HEADER_HEIGHT);
        content.getChildren().add(header);

        for(Classroom classroom : classrooms)
        {
            Pane track = new Pane();
            track.getStyleClass().add("cal-track");
            track.setPrefWidth(0);
            track.setMinHeight(TRACK_HEIGHT);
            HBox.setHgrow(track, Priority.ALWAYS);

            addPastArea(track);
            addGrid(track);

            for(Booking booking : bookings)
            {
                if(!booking.getClassroomId().equals(classroom.getId()))
                    continue;

                double start = position(booking.getStartTime());
                double length = ChronoUnit.MINUTES.between(booking.getStartTime(), booking.getEndTime()) / OPENING_MINUTES;

                VBox event = createEvent(booking);
                event.layoutXProperty().bind(track.widthProperty().multiply(start));
                event.prefWidthProperty().bind(track.widthProperty().multiply(length));
                event.setLayoutY(BLOCK_GAP);
                event.prefHeightProperty().bind(track.heightProperty().subtract(2 * BLOCK_GAP));
                track.getChildren().add(event);
            }

            HBox row = new HBox(createRoomCell(classroom), track);
            row.getStyleClass().add("cal-row");
            content.getChildren().add(row);
        }

        LocalDateTime now = LocalDateTime.now(clock);
        LocalTime time = now.toLocalTime();
        boolean showNow = now.toLocalDate().equals(datePicker.getValue()) && !time.isBefore(Constraints.OPENING_TIME) && time.isBefore(Constraints.CLOSING_TIME);

        rowsBox.getChildren().add(showNow ? new StackPane(content, createNowLine(time)) : content);
    }

    /**
     * @brief Restituisce la posizione di un orario nella fascia di apertura
     *
     * @param[in] time Orario
     *
     * @return Frazione da 0 (apertura) a 1 (chiusura)
     */
    private double position(LocalTime time)
    {
        return ChronoUnit.MINUTES.between(Constraints.OPENING_TIME, time) / OPENING_MINUTES;
    }

    /**
     * @brief Disegna le linee delle ore e delle mezz'ore su una linea temporale
     * @param[in] track Linea temporale di un'aula
     */
    private void addGrid(Pane track)
    {
        for(LocalTime time = Constraints.OPENING_TIME; time.isBefore(Constraints.CLOSING_TIME) || time.equals(Constraints.CLOSING_TIME); time = time.plusMinutes(30))
        {
            Region line = new Region();
            line.getStyleClass().add(time.getMinute() == 0 ? "cal-hour-line" : "cal-half-line");
            line.setPrefWidth(1);
            line.layoutXProperty().bind(track.widthProperty().multiply(position(time)));
            line.prefHeightProperty().bind(track.heightProperty());
            track.getChildren().add(line);
        }
    }

    /**
     * @brief Tratteggia la parte del giorno visualizzato già trascorsa
     * @param[in] track Linea temporale di un'aula
     */
    private void addPastArea(Pane track)
    {
        LocalDateTime now = LocalDateTime.now(clock);
        LocalDate date = datePicker.getValue();
        double elapsed;

        if(date.isBefore(now.toLocalDate()))
            elapsed = 1;
        else if(date.isEqual(now.toLocalDate()))
            elapsed = Math.min(1, Math.max(0, position(now.toLocalTime())));
        else
            elapsed = 0;

        Region past = new Region();
        past.getStyleClass().add("cal-past");
        past.prefWidthProperty().bind(track.widthProperty().multiply(elapsed));
        past.prefHeightProperty().bind(track.heightProperty());
        track.getChildren().add(past);
    }

    /**
     * @brief Disegna la vista settimanale: una griglia con le aule sulle righe e i giorni sulle colonne
     *
     * Ogni cella elenca le prenotazioni dell'aula in quel giorno. La colonna di oggi e quelle
     * dei giorni passati sono evidenziate.
     *
     * @param[in] monday        Primo giorno della settimana visualizzata
     * @param[in] classrooms    Aule da mostrare
     * @param[in] bookings      Prenotazioni della settimana visualizzata
     */
    private void showWeek(LocalDate monday, List<Classroom> classrooms, List<Booking> bookings)
    {
        GridPane grid = new GridPane();
        grid.getStyleClass().add("week-grid");
        grid.getColumnConstraints().add(new ColumnConstraints(ROOM_COLUMN_WIDTH));

        Label corner = new Label("Aula");
        corner.getStyleClass().add("week-corner");
        corner.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        grid.add(corner, 0, 0);

        LocalDate today = LocalDate.now(clock);

        for(int d = 0; d < WEEK_LENGTH; d++)
        {
            LocalDate day = monday.plusDays(d);

            ColumnConstraints column = new ColumnConstraints();
            column.setMinWidth(0);
            column.setPrefWidth(DAY_COLUMN_WIDTH);
            column.setHgrow(Priority.ALWAYS);
            grid.getColumnConstraints().add(column);

            Label name = new Label(day.format(DAY_NAME));
            name.getStyleClass().add("week-day-name");

            Label number = new Label(day.format(DAY_NUMBER));
            number.getStyleClass().add("week-day-number");

            HBox header = new HBox(name, number);
            header.getStyleClass().add("week-day-header");
            header.setSpacing(5);
            if(day.equals(today))
                header.getStyleClass().add("week-today");
            grid.add(header, d + 1, 0);

            for(int r = 0; r < classrooms.size(); r++)
            {
                Classroom classroom = classrooms.get(r);

                VBox cell = new VBox();
                cell.getStyleClass().add("week-cell");
                if(day.equals(today))
                    cell.getStyleClass().add("week-today");
                else if(day.isBefore(today))
                    cell.getStyleClass().add("week-past");

                for(Booking booking : bookings)
                {
                    if(booking.getClassroomId().equals(classroom.getId()) && booking.getDate().equals(day))
                        cell.getChildren().add(createEvent(booking));
                }

                if(cell.getChildren().isEmpty())
                {
                    Label free = new Label("Libera");
                    free.getStyleClass().add("week-empty");
                    cell.getChildren().add(free);
                }

                if(d == 0)
                    grid.add(createRoomCell(classroom), 0, r + 1);
                grid.add(cell, d + 1, r + 1);
            }
        }

        rowsBox.getChildren().add(grid);
    }

    /**
     * @brief Crea la cella con il codice e il nome di un'aula, nella prima colonna del calendario
     *
     * @param[in] classroom Aula da mostrare
     *
     * @return Cella dell'aula
     */
    private VBox createRoomCell(Classroom classroom)
    {
        Label code = new Label(classroom.getCode());
        code.getStyleClass().add("cal-room-code");

        Label name = new Label(classroom.getName() + " · " + classroom.getCapacity() + " posti");
        name.getStyleClass().add("cal-room-meta");

        VBox cell = new VBox(code, name);
        cell.getStyleClass().add("cal-room");
        cell.setMinWidth(ROOM_COLUMN_WIDTH);
        cell.setPrefWidth(ROOM_COLUMN_WIDTH);
        return cell;
    }

    /**
     * @brief Crea il riquadro di una prenotazione, con denominazione e orario
     *
     * Il colore dipende dal tipo di attività.
     * Le prenotazioni concluse sono mostrate in grigio.
     * Al passaggio del mouse mostra tipo, denominazione, data e orario.
     *
     * @param[in] booking Prenotazione da mostrare
     *
     * @return Riquadro della prenotazione
     */
    private VBox createEvent(Booking booking)
    {
        String time = booking.getStartTime().format(TIME) + " – " + booking.getEndTime().format(TIME);

        Label title = new Label(booking.getTitle());
        title.getStyleClass().add("cal-block-title");

        Label meta = new Label(time);
        meta.getStyleClass().add("cal-block-meta");

        VBox event = new VBox(meta, title);
        event.setMinWidth(0);
        event.getStyleClass().addAll("cal-block", booking.isConcluded(LocalDateTime.now(clock)) ? "block-concluded" : "block-" + booking.getType().name().toLowerCase(Locale.ROOT));

        Tooltip.install(event, new Tooltip(booking.getType().getLabel() + " – " + booking.getTitle() + "\n" + booking.getDate().format(DATE) + ", " + time));
        return event;
    }

    /**
     * @brief Crea l'indicatore dell'ora corrente: una linea rossa verticale con l'ora riportata in cima
     *
     * L'indicatore è un livello trasparente da sovrapporre alla vista giornaliera. La linea è
     * posizionata, come le prenotazioni, in proporzione all'ora all'interno della fascia di apertura
     * e si sposta automaticamente quando la finestra viene ridimensionata. Il livello non intercetta
     * il mouse, quindi i suggerimenti delle prenotazioni sottostanti restano utilizzabili.
     *
     * @param[in] time Ora corrente, compresa nella fascia di apertura
     *
     * @return Livello con la linea e l'etichetta dell'ora
     */
    private Pane createNowLine(LocalTime time)
    {
        Pane overlay = new Pane();
        overlay.setMouseTransparent(true);
        overlay.setMinSize(0, 0);
        overlay.setPrefSize(0, 0);

        Label badge = new Label(time.format(TIME));
        badge.getStyleClass().add("cal-now-badge");

        Region line = new Region();
        line.getStyleClass().add("cal-now-line");

        DoubleBinding x = overlay.widthProperty().subtract(ROOM_COLUMN_WIDTH).multiply(position(time)).add(ROOM_COLUMN_WIDTH);

        badge.layoutXProperty().bind(x.subtract(badge.widthProperty().divide(2)));
        badge.layoutYProperty().bind(badge.heightProperty().negate().add(HEADER_HEIGHT).divide(2));

        line.layoutXProperty().bind(x.subtract(line.widthProperty().divide(2)));
        line.setLayoutY(HEADER_HEIGHT);
        line.prefHeightProperty().bind(overlay.heightProperty().subtract(HEADER_HEIGHT));

        overlay.getChildren().addAll(line, badge);
        return overlay;
    }
}