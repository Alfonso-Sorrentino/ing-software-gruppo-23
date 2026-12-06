/**
 * @file LecturerController.java
 * @brief Definisce il controller della vista per la gestione dei docenti.
 */
package it.unisa.diem.softeng.group23.controller;

import it.unisa.diem.softeng.group23.model.Lecturer;
import javafx.fxml.FXML;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * @class LecturerController
 * @brief Controller della vista per la gestione dei docenti, fornito di campo di ricerca.
 * 
 * Coordina la visualizzazione della tabella dei docenti e la relativa ricerca testuale per nome, 
 * cognome o e-mail. Interagisce con LecturerFormController per le operazioni di inserimento e modifica.
 *
 * @see LecturerFormController
 * @see MainController
 */
public class LecturerController
{
    private TableView<Lecturer> table;  ///< Tabella per la visualizzazione dell'elenco dei docenti registrati

    private TextField searchField;      ///< Campo di testo per il filtraggio e la ricerca dei docenti


    /*------------------METHODS------------------*/


    /**
     * @brief Apre il modulo di dialogo per l'inserimento di un nuovo docente.
     */
    public void onNew()
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Apre il modulo di dialogo per la modifica del docente attualmente selezionato nella tabella.
     */
    public void onEdit()
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Elimina il docente attualmente selezionato previa verifica dei vincoli d'integrità referenziale.
     */
    public void onDelete()
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Azzera il contenuto del campo di ricerca e ripristina la visualizzazione completa dei docenti.
     */
    public void onClearSearch()
    {
        throw new UnsupportedOperationException("Da implementare");
    }
}
