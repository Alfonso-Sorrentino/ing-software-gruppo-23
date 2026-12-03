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

    private final String label;


    /**
     * @brief           Costruttore
     * 
     * 
     * @param label     Parametro per l'inizializzazione della label
     */

    ActivityType(String label){}


}
