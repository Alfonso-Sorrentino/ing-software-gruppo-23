/**
 * @file ClassroomInput.java
 * @brief Definisce il value object ClassroomInput per l'acquisizione dei dati dell'aula.
 */

package it.unisa.diem.softeng.group23.input;

import it.unisa.diem.softeng.group23.service.ClassroomService;

/**
 * @class ClassroomInput
 * @brief Dati di un'aula così come inseriti nel modulo
 *
 * Value object immutabile passato dal controller ai servizi e a ClassroomValidator.
 * I valori non sono ancora validati né normalizzati: la verifica dei vincoli, la rimozione degli spazi e 
 * la conversione del codice in maiuscolo spettano a ClassroomValidator.
 * Piano e capienza sono testi perché provengono da campi di testo: il controllo del formato numerico e 
 * dei limiti spetta al validatore.
 * L'identificativo non è incluso, perché è generato dal servizio.
 *
 * @see ClassroomValidator
 * @see ClassroomService
 */
public class ClassroomInput
{
    private final String code;      ///< Codice dell'aula
    private final String name;      ///< Nome dell'aula
    private final String building;  ///< Edificio in cui si trova l'aula
    private final int floor;        ///< Piano dell'edificio in cui si trova l'aula
    private final int capacity;     ///< Capienza massima dell'aula

    /**
     * @brief Costruttore del Value Object ClassroomInput
     * 
     * @param[in] code      Codice dell'aula
     * @param[in] name      Nome dell'aula
     * @param[in] building  Edificio in cui si trova l'aula
     * @param[in] floor     Piano dell'edificio in cui si trova l'aula
     * @param[in] capacity  Capienza massima dell'aula
     */
    public ClassroomInput(String code, String name, String building, int floor, int capacity)
    {
        throw new UnsupportedOperationException("Da implementare");
    }


    /*------------------GETTER------------------*/


    /**
     * @brief Restituisce il codice dell'aula 
     * @return Codice aula inserito
     */
    public String getCode()
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il nome dell'aula
     * @return Nome aula inserito
     */
    public String getName()
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'edificio in cui risiede l'aula
     * @return Edificio in cui risiede l'aula
     */
    public String getBuilding()
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il piano dell'edificio in cui risiede l'aula
     * @return Piano dell'edificio in cui risiede l'aula
     */
    public int getFloor()
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la capienza massima dell'aula
     * @return Capienza massima dell'aula
     */
    public int getCapacity()
    {
        throw new UnsupportedOperationException("Da implementare");
    }
}