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
        throw new UnsupportedOperationException("Da implementare");
    }


    /*------------------GETTER------------------*/    


    /**
     * @brief Restituisce l'identificativo univoco dell'aula.
     * @return ID dell'aula
     */
    public String getId()
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il codice univoco dell'aula.
     * @return Codice dell'aula
     */
    public String getCode()
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il nome dell'aula.
     * @return Nome dell'aula
    */
    public String getName()
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'edificio in cui si trova l'aula.
     * @return Nome dell'edificio
     */
    public String getBuilding()
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il piano dell'edificio a cui si trova l'aula.
     * @return Piano dell'edificio
     */
    public int getFloor()
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la capienza massima dell'aula.
     * @return Capienza massima
     */
    public int getCapacity()
    {
        throw new UnsupportedOperationException("Da implementare");
    }


    /*------------------SETTER------------------*/


    /**
     * @brief Aggiorna il codice dell'aula.
     * @param[in] code Nuovo codice da assegnare
     */
    public void setCode(String code)
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiorna il nome dell'aula.
     * @param[in] name Nuovo nome da assegnare
     */
    public void setName(String name)
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiorna l'edificio in cui si trova l'aula.
     * @param[in] building Nuovo edificio da assegnare
     */
    public void setBuilding(String building)
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiorna il piano dell'edificio in cui si trova l'aula.
     * @param[in] floor Nuoco piano dell'edficio
     */
    public void setFloor(int floor)
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiorna la capienza massima dell'aula.
     * @param[in] capacity Nuova capacità massima
     */
    public void setCapacity(int capacity)
    {
        throw new UnsupportedOperationException("Da implementare");
    }


    /*------------------METHODS------------------*/


    /**
    * @brief Confronta l'aula con un'altra per l'ordinamento dell'elenco
    * 
    * Ordina per codice (ordine lessicografico), senza distinzione di maiuscole e minuscole.
    * 
    * @param[in] other Aula con cui effettuare il confronto
    * 
    * @return -1 se questa aula precede `other`
    * @return 0 le due aule coincidono per codice  
    * @return 1 se questa aula segue `other`
    */
    @Override 
    public int compareTo(Classroom other)
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce tutte le informazioni di un'aula sottoforma di stringa. 
     * @return Una strinfa con codice, nome, edificio, piano e capienza dell'aula
     */
    @Override 
    public String toString()
    {
        throw new UnsupportedOperationException("Da implementare");
    }
}