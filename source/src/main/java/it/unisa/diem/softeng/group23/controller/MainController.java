/**
 * @file MainController.java
 * @brief Definisce il controller della finestra principale dell'applicazione.
 */

package it.unisa.diem.softeng.group23.controller;

import java.time.LocalDateTime;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleGroup;

/**
 * @class MainController
 * @brief Controller della vista principale, gestisce la navigazione tra le sezioni e i contatori riepilogativi.
 *
 * Coordina il passaggio tra le diverse viste dell'applicazione (prenotazioni, aule, docenti e calendario),
 * monitora la barra di stato con le informazioni sull'archivio corrente e gestisce i contatori sintetici dei dati.
 *
 * @see AppContext
 */
public class MainController
{
    @FXML
    private ToggleGroup navGroup;           ///< Gruppo dei pulsanti di scelta per la navigazione tra le sotto-viste dell'interfaccia

    @FXML
    private label[] counts = new label[3];  ///< Array di etichette contenenti i contatori riepilogativi

    @FXML
    private Label saveTime;                 ///< Etichetta per la visualizzazione della data e ora dell'ultimo salvataggio effettuato

    @FXML
    private Label archivePath;              ///< Etichetta per l'indicazione del percorso del file di archivio attualmente caricato


    /*------------------METHODS------------------*/

    /**
     * @brief Inizializza il controller in seguito al completamento del caricamento della vista FXML.
     * 
     * Configura i collegamenti della navigazione, i dati di stato iniziali e le associazioni dei componenti grafici.
     */
    public void inizialize()
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiorna l'indicazione temporale dell'ultimo salvataggio a seguito di una modifica dell'archivio.
     * 
     * @param[in] savedAt Data e ora (LocalDateTime) relative all'ultimo salvataggio (commit) eseguito con successo.
     */
    public void archiveChanged(LocalDateTime saveAt)
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra l'interfaccia di dialogo o il modulo per l'inserimento di una nuova prenotazione.
     */
    public void showNewBooking()
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiorna i valori numerici visualizzati all'interno delle etichette dei contatori riepilogativi.
     */
    public void updateCounts()
    {
        throw new UnsupportedOperationException("Da implementare");
    }

}
