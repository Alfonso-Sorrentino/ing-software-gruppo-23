/**
 * @file App.java
 * @brief Punto di ingresso dell'applicazione di prenotazione delle aule.
 */

package it.unisa.diem.softeng.group23;

import it.unisa.diem.softeng.group23.controller.AppContext;
import javafx.application.Application;
import javafx.stage.Stage;


/**
 * @class App
 * @brief Classe principale JavaFX: carica l'archivio, compone gli oggetti e mostra la finestra principale.
 *
 * È l'unica classe che crea direttamente repository, archivio, validatori e servizi: tutti gli
 * altri oggetti ricevono le dipendenze dal costruttore. Per
 *
 * @see AppContext
 */
public class App extends Application {

    private AppContext context; ///< Contesto con le istanze condivise dell'applicazione, creato in start()

    /**
     * @brief Avvia l'interfaccia grafica; è invocato da JavaFX dopo launch().
     *
     * Esegue, in ordine:
     * 1. crea il JsonArchiveRepository sul file data/archivio.json e carica l'archivio:
     *    se il file non esiste parte con un archivio vuoto; se è illeggibile il repository
     *    ne salva una copia di backup, l'operatore è avvisato con Dialogs.error() e
     *    l'applicazione parte con un archivio vuoto;
     * 2. crea ArchiveStore, i validatori, ConflictChecker, RecurrenceGenerator e i servizi,
     *    con l'orologio di sistema;
     * 3. crea AppContext, passando anche il percorso del file ottenuto da
     *    ArchiveRepository.getLocation();
     * 4. registra il gestore delle eccezioni non previste, che mostra un messaggio generico
     *    all'operatore invece di lasciare l'interfaccia in uno stato incoerente;
     * 5. carica MainView.fxml con ViewLoader.load() e mostra la finestra principale.
     *
     * @param stage Finestra principale fornita da JavaFX
     */
    @Override
    public void start(Stage stage) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Avvia l'applicazione.
     *
     * Delega a Application.launch(), che inizializza JavaFX e invoca start() sul thread
     * dell'interfaccia.
     *
     * @param args Argomenti della riga di comando
     */
    public static void main(String[] args) {
        launch(args);
    }
}