/**
 * @file ActivityType.java
 * 
 * @brief Tipi di attività ammessi e relative etichette
 */

package it.unisa.diem.softeng.group23.model;

/**
 * @enum ActivityType
 * @brief Tipi di attività per cui un'aula può essere prenotata
 *
 * Ogni valore ha un'etichetta in italiano da mostrare nell'interfaccia utente.
 */
public enum ActivityType 
{
    LECTURE("Lezione"),         ///< Lezione didattica
    EXAM("Esame"),              ///< Prova d'esame
    SEMINAR("Seminario"),       ///< Seminario
    LAB("Laboratorio"),         ///< Attività di laboratorio
    OTHER("Altro");             ///< Qualsiasi altra attività

    private final String label;        ///< Etichetta in italiano mostrata nell'interfaccia utente

    /**
     * @brief Costruttore per l'inizializzazione dell'etichetta
     * @param[in] label Etichetta da associare al tipo di attività
     */
    ActivityType(String label)
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Getter per l'attributo privato `label`   
     * @return Etichetta del tipo di attività, da mostrare nell'interfaccia utente
     */
    public String getLabel()
    {
        throw new UnsupportedOperationException("Da implementare");
    }
}