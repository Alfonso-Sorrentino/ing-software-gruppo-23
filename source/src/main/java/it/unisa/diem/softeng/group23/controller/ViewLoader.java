/**
 * @file ViewLoader.java
 * @brief Caricamento delle viste FXML e delle finestre
 */

package it.unisa.diem.softeng.group23.controller;

import java.net.URL;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.function.Consumer;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

/**
 * @class ViewLoader
 * @brief Classe di utilità che carica i file FXML collegandoli ai rispettivi controller creati da AppContext
 * 
 * Questo è l'unico punto in cui vengono utilizzati i file FXML e create le finestre dei moduli. 
 * I controller non vengono creati da `FXMLLoader` ma da `AppContext`, tramite la controller factory in modo da 
 * ricevere i servizi dal costruttore.
 * 
 * Lo stesso vale per le viste incluse con `fx:include`.
 * 
 * @see AppContext
 */
public final class ViewLoader
{
    public static final String APP_TITLE = "Prenotazione Aule";             ///< Titolo delle finestre dell'applicazione
    private static final String VIEW_FOLDER = "/view/";                     ///< Cartella delle risorse che contiene i file FXML
    private static final String STYLESHEET = VIEW_FOLDER + "style.css";     ///< Foglio di stile dell'applicazione

    private static AppContext context;                                      ///< Contesto da cui creare i controller

    
    /** @brief Costruttore privato: la classe non va istanziata */
    private ViewLoader(){}


    /*------------------METHODS------------------*/


    /**
     * @brief Carica una vista FXML, memorizza il contesto e crea il controller richiesto
     *
     * @param[in] fxml    Percorso della risorsa FXML da caricare, relativo alla cartella delle viste
     * @param[in] context Contesto da cui creare i controller
     * 
     * @return Loader FXML con la vista già caricata
     */
    public static FXMLLoader load(String fxml, AppContext context)
    {
        if(context == null)
            throw new IllegalArgumentException("Context cannot be null");

        URL location = ViewLoader.class.getResource(VIEW_FOLDER + fxml);
        if(location == null)
            throw new IllegalArgumentException("View not found: " + fxml);

        ViewLoader.context = context;

        FXMLLoader loader = new FXMLLoader(location);
        loader.setControllerFactory(type -> context.createController(type));

        try
        {
            loader.load();    
        }
        catch(IOException e)
        {
            throw new UncheckedIOException("Cannot load view: " + fxml, e);
        }

        return loader;
    }
    
    /**
     * @brief Apre una vista FXML in una finestra modale
     *
     * La finestra blocca quella proprietaria finché non viene chiusa.
     * Il metodo restituisce il controllo solo dopo la chiusura.
     * 
     * @tparam T Tipo del controller della vista
     * 
     * @param[in] fxml  Percorso della risorsa FXML da aprire
     * @param[in] owner Finestra proprietaria della finestra modale
     * @param[in] init  Azione di inizializzazione eseguita sul controller prima della visualizzazione
     * 
     * @return Il controller della vista aperta
     */ 
    public static <T> T openModal(String fxml, Window owner, Consumer<T> init)
    {
        if(context == null)
            throw new IllegalStateException("No context: load the main view first");

        FXMLLoader loader = load(fxml, context);
        Parent root = loader.getRoot();
        T controller = loader.getController();

        if(init != null)
            init.accept(controller);

        applyStyle(root);

        Stage stage = new Stage();
        stage.setTitle(APP_TITLE);
        stage.setScene(new Scene(root));
        stage.setResizable(false);
        stage.initOwner(owner);
        stage.initModality(Modality.WINDOW_MODAL);
        stage.showAndWait();

        return controller;
    }

    /**
     * @brief Adatta la finestra che contiene il nodo alla dimensione attuale del contenuto
     *
     * Da chiamare quando il contenuto cambia altezza dopo l'apertura, ad esempio quando
     * compaiono o scompaiono i messaggi di errore di un modulo.
     *
     * @param[in] node Nodo qualsiasi della finestra da adattare
     */
    public static void fitWindow(Node node)
    {
        Scene scene = node.getScene();

        if(scene != null && scene.getWindow() != null)
            scene.getWindow().sizeToScene();
    }

    /**
     * @brief Applica il foglio di stile dell'applicazione a una vista
     *
     * Ogni finestra ha una propria scena, che non eredita lo stile delle altre: per questo
     * finestra principale, moduli e dialoghi lo ricevono esplicitamente da questo metodo.
     *
     * @param[in] root Radice della vista a cui applicare lo stile
     */
    public static void applyStyle(Parent root)
    {
        URL styleSheet = ViewLoader.class.getResource(STYLESHEET);
        if(styleSheet != null)
            root.getStylesheets().add(styleSheet.toExternalForm());
    }
}