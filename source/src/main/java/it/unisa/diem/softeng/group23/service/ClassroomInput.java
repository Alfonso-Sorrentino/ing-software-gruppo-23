
/**
 * @file ClassroomInput.java
 * 
 * @brief Definisce il value object ClassroomInput per l'acquisizione dei dati dell'aula.
 */


package it.unisa.diem.softeng.group23.service;

public class ClassroomInput
{
    private final String code;      ///< Codice dell'aula
    private final String name;      ///< Nome dell'aula
    private final String building;  ///< Edificio in cui si trova l'aula
    private final String floor;     ///< Piano dell'edificio in cui si trova l'aula
    private final String capacity;  ///< Capienza massima dell'aula

    /**
     * @brief Costruttore del Value Object ClassroomInput
     * 
     * @param[in] code      Codice dell'aula
     * @param[in] name      Nome dell'aula
     * @param[in] building  Edificio in cui si trova l'aula
     * @param[in] floor     Piano dell'edificio in cui si trova l'aula
     * @param[in] capacity  Capienza massima dell'aula
     */
    public ClassroomInput(String code, String name, String building, String floor, String capacity)
    {

    }


/*------------------GETTER------------------*/


    /**
     * @brief Restituisce il codice dell'aula
     * 
     * @return Il codice inserito in formato String
     */
    public String getCode()
    {
        
    }


    /**
     * @brief Restituisce il nome dell'aula
     * 
     * @return Il nome inserito in formato String
     */
    public String getName()
    {
     
    }


    /**
     * @brief Restituisce l'edificio in cui risiede l'aula
     * 
     * @return L'edificio in cui risiede l'aula in formato String
     */
    public String getBuilding()
    {
        
    }


    /**
     * @brief Restituisce il piano dell'edificio in cui risiede l'aula
     * 
     * @return Il piano dell'edificio in cui risiede l'aula in formato String
     */
    public String getFloor()
    {
        
    }


    /**
     * @brief Restituisce la capienza massima dell'aula
     * 
     * @return Capienza massima dell'aula
     */
    public String getCapacity()
    {
        
    }
}
