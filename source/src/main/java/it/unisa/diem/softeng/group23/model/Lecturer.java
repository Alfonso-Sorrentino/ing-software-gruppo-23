/**
 * @file Lecturer.java
 * 
 * @brief Definisce la classe Lecturer per la gestione dei docenti
*/
package it.unisa.diem.softeng.group23.model;
import java.util.*;

public class Lecturer implements Comparable<Lecturer>
{
    private final String id;    //< Identificativo univoco del docente
    private String email;       //< Indirizzo e-mail del docente
    private String firstName;   //< Nome del docente
    private String lastName;    //< Cognome del docente

    
    /**
     * @brief Costruttore della classe Lecturer
     * 
     * @param email e-mail del docente
     * @param firstName Nome del docente; lunghezza del nome compresa tra 1 e 50 caratteri
     * @param lastName Cognome del docente; lunghezza del cognome compresa tra 1 e 50 caratteri
     */
    public Lecturer(String email, String firstName, String lastName) 
    {
        
    }
    
    /**
     * @brief Restituisce l'identificativo univoco del docente
     * 
     * @return Id del docente come String
    */
   public String getId() 
   {

   }
    
    /**
     * @brief Restituisce l'e-mail del docente
     * 
     * @return E-mail del docente come String
    */
   public String getEmail() 
   {

   }
    
    /**
     * @brief Restituisce il nome del docente
     * 
     * @return Nome del docente come String
    */    
   public String getFirstName() 
   {

   }
    
    /**
     * @brief Restituisce il cognome del docente
     * 
     * @return Cognome del docente come String
    */    
   public String getLastName()
   {

   }

   /**
     * @brief Restituisce la concatenazione del Nome e del Congme del docente.
     *
     * @return Il nome e cognome formattati (es. "Nome Cognome").
     */
    public String getFullName()
    {

    }

    
    /**
     * @brief Aggiorna l'e-mail del docente
     * 
     * @param email nuova e-mail da assegnare al docente
    */
   public void setEmail(String email)
   {

   }

   /**
     * @brief Aggiorna il nome del docente
     * 
     * @param email nuovo nome da assegnare al docente
    */
   public void setFirstName(String firstName)
   {
    
   }

   /**
     * @brief Aggiorna il congome del docente
     * 
     * @param email nuovo cognome da assegnare al docente
    */
   public void setLastName(String lastName)
   {

   }

   /**
    * @brief Confronta l'oggetto corrente con un altro docente secondo il loro identificativo univoco
    * 
    * @param other Altro oggetto Lecturer con cui effettuare il confronto
    * 
    * @return Un valore negativo se l'oggetto corrente è minore di other, 0 se sono uguali, un valore positivo se è maggiore
    */
   @Override 
   int compareTo(other: Lecturer)
   {

   }
}
