/**
 * @file JavaTimeAdapters.java
 * @brief Adattatori Gson per i tipi data e ora di java.time
 */

package it.unisa.diem.softeng.group23.persistence;

import com.google.gson.GsonBuilder;

/**
 * @class JavaTimeAdapters 
 * @brief Classe di utilità che registra gli adattatori Gson per LocalDate, LocalTime, LocalDateTime.  
 * 
 * Gli adattatori definiscono come i tipi di java.time usati dall'archivio sono scritti nel file JSON e 
 * riletti da esso. Sono usati da `JsonArchiveRepository` per configurare il proprio Gson.
 *
 * Classe di sola utilità: non è istanziabile. 
 * 
 * @see JsonArchiveRepository
 */
public final class JavaTimeAdapters 
{
    /** @brief Costruttore privato della classe */
    private JavaTimeAdapters()
    {
        throw new UnsupportedOperationException("Da implementare");
    }


    /**
     * @brief Registra sul builder gli adattatori per LocalDate, LocalTime e LocalDateTime.
     * 
     * @param[in] builder Builder di Gson su cui registrare gli adattatori
     * 
     * @return Builder aggiornato con gli adattatori registrati
     */
    public static GsonBuilder register(GsonBuilder builder)
    {
        throw new UnsupportedOperationException("Non ancora implementato");
    }
}