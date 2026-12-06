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
| Linguaggio | Java 8 |
| Interfaccia | JavaFX con FXML |
| Persistenza | File JSON locale (Gson) |
| Build | Maven |
| Documentazione | Doxygen |

## Avvio

```bash
mvn clean package
mvn exec:java
```

Al primo avvio l'archivio è vuoto. I dati vengono salvati in `data/archivio.json`, nella cartella da cui si avvia l'applicazione. Se il file risulta danneggiato, ne viene conservata una copia di backup e l'applicazione parte con un archivio vuoto.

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

Le viste FXML si trovano nelle risorse, nello stesso percorso del package radice.

## Documentazione

- **Documento di Specifica (SRS):** requisiti, casi d'uso e vincoli sui dati
- **Documento di Progettazione:** architettura, diagrammi UML e scelte progettuali
- **Diagrammi PlantUML:** sorgenti di tutti i diagrammi di classe, sequenza, attività e stato
- **Documentazione del codice:** generabile con `doxygen` a partire dai commenti delle classi

## Gruppo 23

Progetto sviluppato per l'esame di Ingegneria del Software, A.A. 2026/2027.