/**
 * @file Classoroom.java
 * 
 * @brief Definisce la classe Classroom per la gestione delle aule
*/

package it.unisa.diem.softeng.group23.model;

public class Classroom
{
    private final String id;    ///< Identificativo univoco dell'aula
    private String code;        ///< Codice identificativo dell'aula
    private String name;        ///< Nome dell'aula
    private String building;    ///< Edificio in cui si trova l'aula
    private int floor;          ///< Piano dell'edificio in cui si trova l'aula
    private int capacity;       ///< Capienza massima di posti dell'aula


    /**
     * @brief Costruttore della classe Classroom
     *
     * @param[in] id            Identificantivo univoco del docente non modificabile dall'utente
     * @param[in] code          Codice dell'aula. Lunghezza del campo compresa tra 1 e 10 caratteri
     * @param[in] name          Nome dell'aula. Lunghezza del campo compresa tra 1 e 50 caratteri 
     * @param[in] building      Edificio dell'aula. Lunghezza del campo compresa tra 1 e 50 caratteri
     * @param[in] floor         Piano dell'edificio. Valore del campo compresa tra -3 e 20
     * @param[in] capacity      Capienza massima dei posti. Valore del campo compresa tra 1 e 1000 
    */
    public Classroom(String id, String code, String name, String building, int floor, int capacity)
    {
    
    }


/*------------------GETTER------------------*/    


    /**
     * @brief   Restituisce l'identificativo univoco dell'aula
     * 
     * @return  ID dell'aula come String
    */
    public String getId()
    {

    }

    /**
     * @brief   Restituisce il codice univoco dell'aula
     * 
     * @return  Codice dell'aula come String
    */
    public String getCode()
    {

    }

    /**
     * @brief Restituisce il nome dell'aula
     * 
     * @return Nome dell'aula come String
    */
    public String getName()
    {
        
    }

    /**
     * @brief Restituisce l'edificio in cui si trova l'aula
     * 
     * @return Edificio in cui si trova l'aula come String
    */
    public String getBuilding()
    {
        
    }

    /**
     * @brief Restituisce il piano dell'edificio in cui si trova l'aula
     * 
     * @return Piano dell'edificio in cui si trova l'aula come int
     */
    public int getFloor()
    {
        
    }

    /**
     * @brief Restituisce la capienza massima dell'aula
     * 
     * @return Capienza massima dell'aula come int
     */
    public int getCapacity()
    {
        
    }

    /**
     * @brief Aggiorna il codice dell'aula
     * 
     * @param[in] code Nuovo codice da assegnare all'aula
     */
    public void setCode(String code)
    {

    }


    /**
     * @brief Aggiorna il nome dell'aula
     * 
     * @param[in] name Nuovo nome da assegnare all'aula
     */
    public void setName(String name)
    {

    }


    /**
     * @brief Aggiorna l'edificio in cui si trova l'aula
     * 
     * @param[in] building Nuovo edificio da assegnare in cui si trova l'aula
     */
    public void setBuilding(String building)
    {
    
    }


    /**
     * @brief Aggiorna il piano dell'edificio in cui si trova l'aula
     * 
     * @param[in] floor Nuoco piano dell'edficio da assegnare all'aula
     */
    public void setFloor(int floor)
    {
        
    }
    

    /**
     * @brief Aggiorna la capienza massima dell'aula
     * 
     * @param[in] capacity Nuova capacità da assegnare all'aula
     */
    public void setCapacity(int capacity)
    {
        
    }


    /**
     * @brief Testituisce tutte le informazioni di un'aula in formato String
     * 
     * @return Una String con i paramentri dell'aula
     */
    @Override 
    public String toString()
    {

    }

}
