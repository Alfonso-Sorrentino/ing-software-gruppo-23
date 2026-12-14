# Prenotazione Aule – Gruppo 23

Applicazione desktop per la gestione e la prenotazione delle aule universitarie.

L'operatore di dipartimento può gestire aule e docenti, prenotare le aule per lezioni ed esami, anche con ricorrenza settimanale, e consultare l'occupazione in un calendario giornaliero o settimanale.

## Funzionalità

- **Aule:** inserimento, modifica, cancellazione e ricerca per nome, codice e capienza minima
- **Docenti:** inserimento, modifica, cancellazione e ricerca per cognome o e-mail
- **Prenotazioni:** singole o ricorrenti, con controllo delle sovrapposizioni per aula e per docente
- **Serie:** modifica e cancellazione di una sola occorrenza o di tutte le successive
- **Aule disponibili:** ricerca delle aule libere in una fascia oraria, con prenotazione diretta
- **Calendario:** vista giornaliera e settimanale dell'occupazione delle aule
- **Salvataggio automatico:** ogni modifica è salvata subito, in modo atomico, su file JSON

## Tecnologie

| | |
|---|---|
| Linguaggio | Java 17 |
| Interfaccia | JavaFX 21 con FXML |
| Persistenza | File JSON locale (Gson) |
| Build | Maven |
| Test | JUnit 5 |
| Documentazione | Doxygen |

## Requisiti

- **JDK 17 o superiore.** L'installer del JDK imposta di solito `JAVA_HOME` e il `PATH`; se non lo fa, `JAVA_HOME` deve puntare alla cartella del JDK.
- **Maven non serve:** il progetto include il Maven Wrapper, che al primo avvio scarica da solo la versione corretta.

Se la compilazione si ferma con l'errore `release version 17 not supported`, il JDK in uso è più vecchio della versione 17: installane uno più recente o fai puntare `JAVA_HOME` a quello giusto.

## Avvio

Tutti i comandi vanno eseguiti dalla cartella `source`, dove si trova il `pom.xml`.

| Operazione | Windows | macOS / Linux |
|---|---|---|
| Avviare l'applicazione | `.\mvnw.cmd javafx:run` | `./mvnw javafx:run` |
| Eseguire i test | `.\mvnw.cmd test` | `./mvnw test` |
| Creare il JAR eseguibile | `.\mvnw.cmd clean package` | `./mvnw clean package` |
| Avviare il JAR | `java -jar target\PrenotazioneAule.jar` | `java -jar target/PrenotazioneAule.jar` |

Su macOS e Linux, se lo script non risulta eseguibile, basta `chmod +x mvnw`.

Al primo avvio l'archivio è vuoto. I dati vengono salvati in `data/archive.json`, nella cartella da cui si avvia l'applicazione. Se il file risulta danneggiato, ne viene conservata una copia di backup e l'applicazione parte con un archivio vuoto.

## Build

`clean package` compila il progetto, esegue i test e crea in `source/target` il file `PrenotazioneAule.jar`, che contiene anche JavaFX e Gson: per avviarlo serve solo Java 17 o superiore, senza Maven.

- Il file `original-PrenotazioneAule.jar`, creato nella stessa cartella, contiene solo le classi del progetto e non si avvia da solo: si può ignorare.
- JavaFX include librerie native, quindi il JAR funziona solo sul sistema operativo su cui è stato creato.
- Il doppio clic sul JAR funziona solo se i file `.jar` sono associati a Java 17 o superiore; in caso contrario si usa il comando `java -jar`.
- All'avvio può comparire l'avviso `Unsupported JavaFX configuration: classes were loaded from 'unnamed module'`: non impedisce il funzionamento dell'applicazione.

## Architettura

Il sistema segue il pattern **Model-View-Controller**, organizzato in tre strati:

```
it.unisa.diem.softeng.group23
├── controller    gestione degli eventi della GUI
├── service       casi d'uso e regole che richiedono l'archivio
├── validation    verifica dei vincoli sui dati inseriti
├── persistence   caricamento e salvataggio del file JSON
├── model         entità del dominio (aule, docenti, prenotazioni)
├── input         dati dei moduli, già convertiti nei rispettivi tipi
└── exception     errori comunicati all'interfaccia
```

Le viste FXML e il foglio di stile `style.css` si trovano in `source/src/main/resources/view`.

## Documentazione

La cartella `documents` contiene:

- **Documento di Specifica (SRS),** in `01_srs`: requisiti, casi d'uso e vincoli sui dati
- **Documento di Progettazione (SDD),** in `02_sdd`: architettura, diagrammi UML e scelte progettuali
- **Diagrammi PlantUML:** sorgenti di tutti i diagrammi di classe, sequenza, attività e stato

La documentazione del codice si genera con [Doxygen](https://www.doxygen.nl), a partire dai commenti delle classi. Doxygen non è incluso nel progetto e va installato a parte.
Dopo l'installazione bisogna riaprire il terminale. Poi, dalla cartella `source`:

```shell
doxygen
```

Le pagine HTML vengono create in `source/docs/html`: per consultarle basta aprire `index.html` nel browser. La cartella non è inclusa nel repository, perché si rigenera in qualsiasi momento dai commenti del codice.

## Gruppo 23

Progetto sviluppato per l'esame di Ingegneria del Software, A.A. 2026/2027.