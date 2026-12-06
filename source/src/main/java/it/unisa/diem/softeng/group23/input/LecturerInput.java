/**
 * @file LecturerInput.java
 * @brief Definisce il value object LecturerInput per l'acquisizione dei dati di un docente.
 */

package it.unisa.diem.softeng.group23.input;

import it.unisa.diem.softeng.group23.service.LecturerService;

/**
 * @class LecturerInput
 * @brief Dati di un docente così come inseriti nel modulo
 *
 * Value object immutabile passato dal controller ai servizi e a LecturerValidator.
 * I valori non sono ancora validati né normalizzati: la verifica di formato e dominio dell'e-mail, 
 * dei caratteri e delle lunghezze di nome e cognome, la rimozione degli spazi e la conversione 
 * dell'e-mail in minuscolo spettano a LecturerValidator.
 * L'identificativo non è incluso, perché è generato dal servizio.
 * 
 * @see LecturerValidator
 * @see LecturerService
 */
public class LecturerInput
{
    private final String email;         ///< E-mail del docente
    private final String firstName;     ///< Nome del docente
    private final String lastName;      ///< Cognome del docente


    /**
     * @brief Costruttore del Value Object LecturerInput
     * 
     * @param[in] email     Email del docente
     * @param[in] firstName Nome del docente
     * @param[in] lastName  Cognome del docente
     */
    public LecturerInput(String email, String firstName, String lastName)
    {
        throw new UnsupportedOperationException("Da implementare");
    }


    /*------------------GETTER------------------*/ 


    /**
     * @brief Restituisce l'e-mail del docente
     * @return E-mail del docente
     */
    public String getEmail()
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il nome del docente
     * @return Nome del docente
     */
    public String getFirstName()
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce cognome del docente
     * @return Cognome del docente
     */
    public String getLastName()
    {
        throw new UnsupportedOperationException("Da implementare");
    }
}