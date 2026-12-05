/**
 * @file    JavaTimeAdapters.java
 * @brief   Adattatori Gson per i tipi data e ora di java.time.
 */

package it.unisa.diem.softeng.group23.persistence;

import com.google.gson.GsonBuilder;

/**
 * @class JavaTimeAdapters 
 * @brief Classe di utilità che registra gli adattatori Gson per LocalDate, LocalTime, LocalDateTime.   
 */
public final class JavaTimeAdapters 
{
    /** @brief Costruttore privato della classe */
    private JavaTimeAdapters()
    {
        throw new UnsupportedOperationException("Da implementare");
    }


    /**
     * @brief   Registra sul builder gli adattatori per LocalDate, LocalTime e LocalDateTime.
     * 
     * @param[in]   builder Parametro su cui registrare gli adattatori.
     * 
     * @return  Ritorna lo stesso builder ma aggiornato.
     */
    public static GsonBuilder register(GsonBuilder builder)
    {
        throw new UnsupportedOperationException("Non ancora implementato");
    }
}
