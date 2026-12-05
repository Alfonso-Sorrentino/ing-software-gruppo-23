/**
 * @file    LecturerValidator.java
 * @brief   La classe implementa il controllo dei seguenti vincoli: formato e dominio dell'email (convertita in minuscolo e senza spazi), caratteri e lunghezza di nome e cognome
 */

package it.unisa.diem.softeng.group23.validation;

import it.unisa.diem.softeng.group23.exception.ValidationException;
import it.unisa.diem.softeng.group23.service.LecturerInput;

public class LecturerValidator 
{
    /** @brief   Costruttore della classe */
    public LecturerValidator()
    {
        throw new UnsupportedOperationException("Da implementare");
    }


    /**
     * @brief       Il metodo controlla i vincoli che deve rispettare il docente, e nel caso non li rispettano, lo normalizza
     * 
     * @param[in]   input I dati del docente, così come inseriti nel modulo, da controllare
     * 
     * @throws      ValidationException se uno o più campi non rispettano i vincoli; l'eccezione associa a ogni campo errato il relativo messaggio
     * 
     * @return      Ritorna la versione del docente in input con i dati normalizzati
     */
    public LecturerInput validate(LecturerInput input) throws ValidationException
    {
        throw new UnsupportedOperationException("Da implementare");
    }
}