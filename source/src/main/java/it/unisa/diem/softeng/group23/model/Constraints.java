/**
 * @file Constraints.java
 * @brief Classe di utilità contenente le costanti e i vincoli di sistema.
 */

package it.unisa.diem.softeng.group23.model;

import java.util.Set;
import java.util.regex.Pattern;
import java.time.LocalTime;
import java.time.DayOfWeek;

/**
 * @class Constraints
 * @brief Costanti e vincoli di sistema
 *
 * Classe di sola utilità: non è istanziabile. Raccoglie orari e giorni di prenotazione,
 * passo degli orari, formato del codice aula, dominio delle e-mail e limiti numerici.
 * Tali parametri verrano poi condivisi da validatori e servizi.
 */
public final class Constraints 
{
    public static final LocalTime OPENING_TIME = LocalTime.of(8,0);           ///< Orario di apertura
    public static final LocalTime CLOSING_TIME = LocalTime.of(20, 0);         ///< Orario di chiusura
    public static final int SLOT_MINUTES = 30;                                             ///< Durata minima della prenotazione: inizio e fine sono multipli di questo valore
        
    /** @brief Giorni della settimana in cui è possibile prenotare */
    public static final Set<DayOfWeek> WORKING_DAYS = Set.of(
        DayOfWeek.MONDAY, 
        DayOfWeek.TUESDAY, 
        DayOfWeek.WEDNESDAY, 
        DayOfWeek.THURSDAY,
        DayOfWeek.FRIDAY,
        DayOfWeek.SATURDAY
    );

    /** @brief Pattern codice aula: 1-10 caratteri tra lettere maiuscole, cifre e trattino, che non può essere né il primo né l'ultimo carattere */
    public static final Pattern CLASSROOM_CODE = Pattern.compile("^[A-Z0-9](?:[A-Z0-9-]{0,8}[A-Z0-9])?$");

    public static final String EMAIL_DOMAIN = "unisa.it";                                   ///< Dominio email consentito

    /** @brief Pattern email istituzionale in minuscolo: lettere, cifre, punto, trattino e underscore prima della @, senza punto iniziale o finale */
    public static final Pattern EMAIL = Pattern.compile("^[a-z0-9_-](?:[a-z0-9._-]*[a-z0-9_-])?@" + Pattern.quote(EMAIL_DOMAIN) + "$");

    public static final Pattern PERSON_NAME = Pattern.compile("^[\\p{L}' -]+$");     ///< Formato consentito per nome/cognome del docente

    public static final int MIN_FLOOR = -3;                                                 ///< Piano minimo consentito
    public static final int MAX_FLOOR = 20;                                                 ///< Piano massimo consentito
    public static final int MIN_CAPACITY = 1;                                               ///< Capienza minima consentita
    public static final int MAX_CAPACITY = 1000;                                            ///< Capienza massima consentita
    
    public static final int MAX_TEXT_LENGTH = 50;                                           ///< Lunghezza massima di nome/edificio dell'aula e nome/cognome del docente
    public static final int MAX_TITLE_LENGTH = 100;                                         ///< Lunghezza massima della denominazione di una prenotazione

    /** @brief Costruttore privato della classe. Non è instanziabile */
    private Constraints(){}
}
