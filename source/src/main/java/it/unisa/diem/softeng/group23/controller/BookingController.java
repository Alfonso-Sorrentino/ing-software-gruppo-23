/**
 * @file BookingController.java
 * @brief Definisce il controller della vista per la gestione delle prenotazioni.
 */
package it.unisa.diem.softeng.group23.controller;

import javax.swing.text.TableView;

import it.unisa.diem.softeng.group23.model.Booking;
import it.unisa.diem.softeng.group23.model.Classroom;
import it.unisa.diem.softeng.group23.model.Lecturer;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;

/**
 * @class BookingController
 * @brief Controller della vista per la gestione delle prenotazioni, con filtri per aula e docente.
 * 
 * Coordina la visualizzazione della tabella delle prenotazioni e il relativo filtraggio per aula e docente.
 * Interagisce con BookingFormController per la creazione e la modifica delle prenotazioni e con 
 * AvailabilityController per la ricerca delle aule disponibili.
 *
 * @see BookingFormController
 * @see AvailabilityController
 * @see MainController
 */
public class BookingController 
{
    private TableView<Booking> table;               ///< Tabella per la visualizzazione dell'elenco delle prenotazioni registrate


    private ComboBox<Classroom> classroomFilter;    ///< Menu a discesa per il filtraggio delle prenotazioni in base all'aula selezionata

    
    private ComboBox<Lecturer> lecturerFilter;      ///< Menu a discesa per il filtraggio delle prenotazioni in base al docente selezionato


    /** @brief Apre il modulo di dialogo per la modifica della prenotazione attualmente selezionata nella tabella. */
    public void onNew()
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Apre il modulo di dialogo per la modifica della prenotazione attualmente selezionata nella tabella. */
    public void onEdit()
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Apre la vista di ricerca per individuare le aule disponibili in una determinata fascia oraria. */
    public void onFindAvailable()
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /** @brief Rimuove i filtri di selezione per aula e docente, ripristinando la visualizzazione completa delle prenotazioni. */
    public void onRemoveFilter()
    {

    }

    /** @brief Elimina la prenotazione attualmente selezionata dalla tabella. */
    public void onDelete()
    {

    }
}
