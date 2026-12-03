package it.unisa.diem.softeng.group23.model;

/**
 * ActivityType
 * 
 * @brief Tipi di attivitaà ammessi e relative etichette
 * 
 * 
 * @file ActivityType.java
 */


public enum ActivityType 
{
    LECTURE("Lezione"),     
    EXAM("Esame"),
    SEMINAR("Seminario"),
    LAB("Laboratorio"),
    OTHER("Altro");

    private final String label;     ///< Label che conterrà il tipo dell'occorrenza


    /**
    * @brief           Costruttore per l'inizializzazione della label
     * 
     * 
     * @param label    Parametro per l'assegnazione della label
     */

    ActivityType(String label){}


    /**
     * @brief        Getter per l'attributo privato label   
     * 
     * 
     * @return       Ritorna il valore di label
     */

    public String getLabel(){}
}
