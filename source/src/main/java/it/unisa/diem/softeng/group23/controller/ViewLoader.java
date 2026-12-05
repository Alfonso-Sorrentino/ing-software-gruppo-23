/**
 * @file ViewLoader.java
 * 
 * @brief Caricamento delle viste FXML e delle finestre
 */

package it.unisa.diem.softeng.group23.controller;

import java.util.function.Consumer;

import javafx.fxml.FXMLLoader;
import javafx.stage.Window;


/**
 * @class ViewLoader
 * @brief Classe di utilità che carica i file FXML collegandoli ai rispettivi controller creati da AppContext
 * 
 * Questo è l'unico punto in cui vengono utilizzati i file FXML, e dove avviene
 * la creazione delle finestre, per l'inserimento e la modifica dei vari parametri
 * delle varie viste.
 * 
 * @see AppContext
 */
public final class ViewLoader
{

    private ViewLoader()
    {

    }

    /**
     * @brief Carica una vista FXML e crea il relativo controller tramite il contesto
     *
     * @param[in] fxml Percorso della risorsa FXML da caricare
     * @param[in] context Contesto da cui creare il controller della vista
     * 
     * @return Il loader FXML con la vista già caricata
     */
    public static FXMLLoader load(String fxml, AppContext context)
    {
        throw new UnsupportedOperationException("Da implementare");
    }
    
    /**
     * @brief Apre una vista FXML in una finestra modale
     *
     * @tparam T Tipo del controller della vista
     * 
     * @param[in] fxml Percorso della risorsa FXML da aprire
     * @param[in] owner Finestra proprietaria della finestra modale
     * @param[in] init Azione di inizializzazione eseguita sul controller prima della visualizzazione
     * 
     * @return Il controller della vista aperta
     */ 
    public static <T> T openModal(String fxml, Window owner, Consumer<T> init)
    {
        throw new UnsupportedOperationException("Da implementare");
    }
}
