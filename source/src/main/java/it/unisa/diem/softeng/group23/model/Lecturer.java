/**
 * @file Lecturer.java
 * @brief Definisce la classe Lecturer per la gestione dei docenti
 */

package it.unisa.diem.softeng.group23.model;

/**
 * @class Lecturer
 * @brief Docente dell'ateneo
 *
 * L'id è un UUID generato dal sistema e immutabile, pertanto tutti gli altri campi sono modificabili.
 * L'e-mail è univoca tra i docenti, in minuscolo e con dominio conforme a Constraints.EMAIL_DOMAIN.
 * I valori si assumono già validati e normalizzati da LecturerValidator: la classe non effettua controlli.
 * Le prenotazioni referenziano il docente tramite id, quindi la modifica dell'e-mail non le invalida.
 *
 * L'ordinamento naturale è per cognome e nome, a parità, identificativo.
 *
 * @see LecturerValidator
 * @see Constraints
 */
public class Lecturer implements Comparable<Lecturer>
{
  private final String id;    ///< Identificativo univoco del docente. Non modificabile
  private String email;       ///< Indirizzo e-mail del docente
  private String firstName;   ///< Nome del docente
  private String lastName;    ///< Cognome del docente
  

  /**
   * @brief Costruttore della classe Lecturer
   * 
   * @param[in] id        Identificativo univoco del docente, non modificabile dall'utente
   * @param[in] email     E-mail del docente
   * @param[in] firstName Nome del docente
   * @param[in] lastName  Cognome del docente
   */
  public Lecturer(String id, String email, String firstName, String lastName) 
  {
    this.id = id;
    this.email = email;
    this.firstName = firstName;
    this.lastName = lastName;
  }
    

  /*------------------GETTER------------------*/ 


  /**
   * @brief Restituisce l'identificativo univoco del docente
   * @return Id del docente
   */
  public String getId() 
  {
    return id;
  }

  /**
   * @brief Restituisce l'e-mail del docente
   * @return E-mail del docente
   */
  public String getEmail() 
  {
    return email;  
  }
    
  /**
   * @brief Restituisce il nome del docente
   * @return Nome del docente
   */    
  public String getFirstName() 
  {
    return firstName;
  }

  /**
   * @brief Restituisce il cognome del docente
   * @return Cognome del docente
   */    
  public String getLastName()
  {
    return lastName;
  }

  /**
   * @brief Restituisce la concatenazione del Nome e del Congnome del docente.
   * @return Nome e cognome formattati (es. "Nome Cognome")
   */
  public String getFullName()
  {
    return firstName + " " + lastName;
  }

   
  /*------------------SETTER------------------*/
    

  /**
   * @brief Aggiorna l'e-mail del docente
   * @param[in] email Nuova e-mail da assegnare al docente, già validata
   */
  public void setEmail(String email)
  {
    this.email = email;
  }


  /**
   * @brief Aggiorna il nome del docente
   * @param[in] firstName Nuovo nome da assegnare al docente
   */
  public void setFirstName(String firstName)
  {
    this.firstName = firstName;
  }

  /**
   * @brief Aggiorna il cognome del docente
   * @param[in] lastName Nuovo cognome da assegnare al docente
   */
  public void setLastName(String lastName)
  {
    this.lastName = lastName;
  }


  /*------------------METHODS------------------*/

  
  /**
   * @brief Confronta il docente con un altro per l'ordinamento dell'elenco
   * 
   * Ordina per cognome e poi per nome, senza distinzione di maiuscole e minuscole.
   * A parità di entrambi, per identificativo (ordine lessicografico).
   * Un docente null è considerato successivo a qualsiasi docente.
   * 
   * @param[in] other Docente con cui effettuare il confronto
   * 
   * @return valore negativo se questo docente precede `other`
   * @return 0 se i due docenti coincidono per cognome, nome e id
   * @return valore positivo se questo docente segue `other`
   */
  @Override 
  public int compareTo(Lecturer other)
  {
    if(this == other)
      return 0;

    if(other == null)
      return -1;

    int result = lastName.compareToIgnoreCase(other.lastName);

    if (result == 0)
      result = firstName.compareToIgnoreCase(other.firstName);

    if (result == 0)
      result = id.compareTo(other.id);

    return result;
  }
}