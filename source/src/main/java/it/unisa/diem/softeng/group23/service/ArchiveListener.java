/**
 * @file ArchiveListener.java
 * 
 * @brief Interfaccia degli oggetti da notificare dopo una modifica dell'archivio.
 */

package it.unisa.diem.softeng.group23.service;

import java.time.LocalDateTime;

/**
 * @interface ArchiveListener
 * @brief Osservatore delle modifiche salvate nell'archivio
 *
 * ArchiveStore notifica tutti gli ascoltatori registrati con
 * {@ref ArchiveStore#addListener} dopo ogni {@ref ArchiveStore#commit} completato con successo.
 * Se il salvataggio fallisce non viene inviata alcuna notifica, perché l'archivio
 * resta quello precedente.
 *
 * È realizzata dai controller delle aree (MainController, CalendarController,
 * ClassroomController, LecturerController, BookingController), che così mantengono
 * aggiornate tabelle, calendario e contatori dopo ogni modifica,
 * indipendentemente dall'area in cui la modifica è avvenuta.
 *
 * @see ArchiveStore
 */
public interface ArchiveListener {

    /**
     * @brief Notifica che l'archivio è stato modificato e salvato.
     *
     * È invocato da JavaFX, al termine di {@ref ArchiveStore#commit}
     *
     * Le implementazioni devono limitarsi ad aggiornare la vista: non devono invocare
     * {@ref ArchiveStore#commit}, per non avviare una nuova modifica durante la notifica, e non
     * devono lanciare eccezioni, che impedirebbero la notifica agli altri ascoltatori.
     *
     * @param savedAt Momento in cui l'archivio è stato salvato, mostrato all'operatore
     *                come ora dell'ultimo salvataggio
     */
    void archiveChanged(LocalDateTime savedAt);
}
