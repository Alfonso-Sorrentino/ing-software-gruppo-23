/**
 * @file Classoroom.java
 * @brief Definisce la classe Classroom per la gestione delle aule
 */

package it.unisa.diem.softeng.group23.model;

/**
 * @class Classroom
 * @brief Aula dell'ateneo
 *
 * L'id è un UUID generato dal sistema e immutabile, pertanto tutti gli altri campi sono modificabili.
 * Il codice è univoco tra le aule, in maiuscolo e conforme a Constraints.CLASSROOM_CODE. 
 * I valori si assumono già validati e normalizzati da {@ref ClassroomValidator}: la classe non effettua controlli.
 * Le prenotazioni referenziano l'aula tramite id, quindi la modifica del codice non le invalida.
*
* @see Constraints
*/
public class Classroom implements Comparable<Classroom>
{
    private final String id;    ///< Identificativo univoco dell'aula. Non modificabile
    private String code;        ///< Codice identificativo dell'aula
    private String name;        ///< Nome dell'aula
    private String building;    ///< Edificio in cui si trova l'aula
    private int floor;          ///< Piano dell'edificio in cui si trova l'aula
    private int capacity;       ///< Capienza massima di posti dell'aula

    
    /**
     * @brief Costruttore della classe Classroom
    *
    * @param[in] id            Identificantivo univoco del docente non modificabile dall'utente
    * @param[in] code          Codice dell'aula
    * @param[in] name          Nome dell'aula
    * @param[in] building      Edificio dell'aula
    * @param[in] floor         Piano dell'edificio
    * @param[in] capacity      Capienza massima dei posti
    */
    public Classroom(String id, String code, String name, String building, int floor, int capacity)
    {
        this.id = id;
        this.code = code;
        this.name = name;
        this.building = building;
        this.floor = floor;
        this.capacity = capacity;
    }
   


    /*------------------GETTER------------------*/    


    /**
     * @brief Restituisce l'identificativo univoco dell'aula.
     * @return ID dell'aula
     */
    public String getId()
    {
        return id;
    }

    /**
     * @brief Restituisce il codice univoco dell'aula.
     * @return Codice dell'aula
     */
    public String getCode()
    {
        return code;
    }

    /**
     * @brief Restituisce il nome dell'aula.
     * @return Nome dell'aula
    */
    public String getName()
    {
        return name;
    }

    /**
     * @brief Restituisce l'edificio in cui si trova l'aula.
     * @return Nome dell'edificio
     */
    public String getBuilding()
    {
        return building;
    }

    /**
     * @brief Restituisce il piano dell'edificio a cui si trova l'aula.
     * @return Piano dell'edificio
     */
    public int getFloor()
    {
        return floor;
    }

    /**
     * @brief Restituisce la capienza massima dell'aula.
     * @return Capienza massima
     */
    public int getCapacity()
    {
        return capacity;
    }


    /*------------------SETTER------------------*/


    /**
     * @brief Aggiorna il codice dell'aula.
     * @param[in] code Nuovo codice da assegnare
     */
    public void setCode(String code)
    {
        this.code = code;
    }

    /**
     * @brief Aggiorna il nome dell'aula.
     * @param[in] name Nuovo nome da assegnare
     */
    public void setName(String name)
    {
        this.name = name;
    }

    /**
     * @brief Aggiorna l'edificio in cui si trova l'aula.
     * @param[in] building Nuovo edificio da assegnare
     */
    public void setBuilding(String building)
    {
        this.building = building;
    }

    /**
     * @brief Aggiorna il piano dell'edificio in cui si trova l'aula.
     * @param[in] floor Nuoco piano dell'edficio
     */
    public void setFloor(int floor)
    {
        this.floor = floor;
    }

    /**
     * @brief Aggiorna la capienza massima dell'aula.
     * @param[in] capacity Nuova capacità massima
     */
    public void setCapacity(int capacity)
    {
        this.capacity = capacity;
    }


    /*------------------METHODS------------------*/


    /**
    * @brief Confronta l'aula con un'altra per l'ordinamento dell'elenco
    * 
    * Ordina per codice (ordine lessicografico), senza distinzione di maiuscole e minuscole.
    * 
    * @param[in] other Aula con cui effettuare il confronto
    * 
    * @return <0 se questa aula precede `other`
    * @return =0 le due aule coincidono per codice  
    * @return >0 se questa aula segue `other`
    */
    @Override 
    public int compareTo(Classroom other)
    {
        if(this == other)
            return 0;
        
        if(other == null)
            return -1;

        return this.getCode().compareToIgnoreCase(other.getCode());
    }

    /**
     * @brief Restituisce tutte le informazioni di un'aula sottoforma di stringa. 
     * @return Una stringa con codice, nome, edificio, piano e capienza dell'aula
     */
    @Override 
    public String toString()
    {
        StringBuffer msg = new StringBuffer();
        msg.append(getCode() + " \n");
        msg.append(getName() + " \n");
        msg.append(getBuilding() + " \n");
        msg.append(getFloor() + " \n");
        msg.append(getCapacity());

        return msg.toString();
    }
}