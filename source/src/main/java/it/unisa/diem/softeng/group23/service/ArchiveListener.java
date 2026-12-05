/**
 * @file ArchiveListener.java
 * 
 * @brief Interfaccia degli oggetti da notificare dopo una modifica dell'archivio
 */

package it.unisa.diem.softeng.group23.service;

import java.time.LocalDateTime;

/**
 * @interface ArchiveListener
 * @brief Osservatore delle modifiche salvate nell'archivio
 *
 * ArchiveStore notifica tutti gli ascoltatori registrati con {@ref ArchiveStore#addListener} 
 * dopo ogni {@ref ArchiveStore#commit} completato con successo.
 * Se il salvataggio fallisce non è inviata alcuna notifica, perché lo stato in memoria
 * è ripristinato e l'archivio resta quello precedente.
 *
 * È implementata dai componenti della presentazione che devono restare aggiornati dopo ogni
 * modifica, in particolare MainController che:
 * - aggiorna le diverse aree dell'interfaccia
 * - aggiorna i contatori della barra di navigazione 
 * 
 * In questo modo i controller restano disaccoppiati tra loro, indipendentemente dall'area in cui è avvenuta la modifica.
 *
 * @see ArchiveStore
 */
public interface ArchiveListener
{
    /**
     * @brief Notifica che l'archivio è stato modificato e salvato
     *
     * Viene invocato da ArchiveStore al termine di ArchiveStore.commit().
     * Le implementazioni devono limitarsi ad aggiornare la vista: non devono invocare
     * {@ref ArchiveStore#commit} e non devono lanciare eccezioni che impedirebbero 
     * la notifica agli altri ascoltatori.
     *
     * @param savedAt Momento in cui l'archivio è stato aggiornato
     */
    void archiveChanged(LocalDateTime savedAt);
}