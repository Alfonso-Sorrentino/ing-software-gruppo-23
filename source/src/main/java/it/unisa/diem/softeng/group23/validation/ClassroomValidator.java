/**
 * @file    ClassroomValidator.java
 * @brief   La classe implementa il controllo dei seguenti vincoli: formato e lunghezza del codice (convertita in minuscolo), lunghezza di nome ed edificio, piano e capienza 
 */

package it.unisa.diem.softeng.group23.validation;

import it.unisa.diem.softeng.group23.exception.ValidationException;
import it.unisa.diem.softeng.group23.service.ClassroomInput;

public class ClassroomValidator 
{
    /** @brief Costruttore della classe */
    public ClassroomValidator()
    {
        throw new UnsupportedOperationException("Da implementare");
    }


    /**
     * @brief       Il metodo controlla i vincoli che deve rispettare l'aula, e nel caso non li rispettano, la normalizza
     * 
     * @param[in]   input I dati dell'aula, così come inseriti nel modulo, da controllare
     * 
     * @throws      ValidationException se uno o più campi non rispettano i vincoli; l'eccezione associa a ogni campo errato il relativo messaggio
     *          
     * @return      Restituisce la versione dell'aula in input con i dati normalizzati
     */
    public ClassroomInput validate(ClassroomInput input) throws ValidationException
    {
        throw new UnsupportedOperationException("Da implementare");
    }
}
