/**
 * @file JavaTimeAdapters.java
 * @brief Adattatori Gson per i tipi data e ora di java.time
 */

package it.unisa.diem.softeng.group23.persistence;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * @class JavaTimeAdapters 
 * @brief Classe di utilità che registra gli adattatori Gson per LocalDate, LocalTime, LocalDateTime.  
 * 
 * Gli adattatori definiscono come i tipi di java.time usati dall'archivio sono scritti nel file JSON e 
 * riletti da esso. Sono usati da `JsonArchiveRepository` per configurare il proprio Gson.
 * Ogni valore è scritto come stringa in formato ISO-8601 (es. "2026-12-14", "09:00", "2026-12-14T09:00").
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
        throw new UnsupportedOperationException("Classe di utilità non istanziabile");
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
        return builder
            .registerTypeAdapter(LocalDate.class, (JsonSerializer<LocalDate>) (src, type, ctx) -> new JsonPrimitive(src.toString()))
            .registerTypeAdapter(LocalDate.class, (JsonDeserializer<LocalDate>) (json, type, ctx) -> LocalDate.parse(json.getAsString()))
            .registerTypeAdapter(LocalTime.class, (JsonSerializer<LocalTime>) (src, type, ctx) -> new JsonPrimitive(src.toString()))
            .registerTypeAdapter(LocalTime.class, (JsonDeserializer<LocalTime>) (json, type, ctx) -> LocalTime.parse(json.getAsString()))
            .registerTypeAdapter(LocalDateTime.class, (JsonSerializer<LocalDateTime>) (src, type, ctx) -> new JsonPrimitive(src.toString()))
            .registerTypeAdapter(LocalDateTime.class, (JsonDeserializer<LocalDateTime>) (json, type, ctx) -> LocalDateTime.parse(json.getAsString()));
    }
}