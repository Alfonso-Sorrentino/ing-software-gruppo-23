/**
 * @file ViewLoader.java
 * 
 * @brief Definizione della classe di utilità per il caricamento delle viste FXML
 */
package it.unisa.diem.softeng.group23.controller;

import java.util.function.Consumer;

import javafx.fxml.FXMLLoader;
import javafx.stage.Window;

public final class ViewLoader
{

    /**
     * @brief Carica una vista FXML associandola al contesto applicativo
     *
     * @param[in] fxml Percorso della risorsa FXML da caricare
     * @param[in] context Contesto applicativo da rendere disponibile alla vista
     * 
     * @return Il loader FXML configurato per la vista indicata
     */
    public static FXMLLoader load(String fxml, AppContext context)
    {
        throw new UnsupportedOperationException("Da implementare");
    }
    
    /**
     * @brief Apre una vista FXML in una finestra modale
     *
     * @tparam T Tipo del controller della vista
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
