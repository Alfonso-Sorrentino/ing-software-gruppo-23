/**
 * @file LecturerValidator.java
 * @brief Validazione e normalizzazione dei dati di un docente
 */

package it.unisa.diem.softeng.group23.validation;

import it.unisa.diem.softeng.group23.model.Constraints;
import it.unisa.diem.softeng.group23.input.LecturerInput;
import it.unisa.diem.softeng.group23.service.LecturerService;
import it.unisa.diem.softeng.group23.exception.Field;
import it.unisa.diem.softeng.group23.exception.ValidationException;

import java.util.Map;
import java.util.EnumMap;
import java.util.Locale;

/**
 * @brief Verifica i vincoli sintattici e semantici sui dati di un docente
 *
 * Controlla il formato e il dominio dell'e-mail e la lunghezza di nome e cognome.
 * Il validatore rimuove gli spazi iniziali e finali di ogni campo, converte l'e-mail in minuscolo
 * e restituisce i dati normalizzati.
 * Se uno o più vincoli sono violati solleva una `ValidationException` che associa a ogni campo 
 * errato il relativo messaggio di errore.
 *
 * Non verifica l'unicità dell'e-mail, che richiede invece la lettura dell'archivio e spetta al `LecturerService`.
 *
 * @see LecturerService
 * @see LecturerInput
 * @see Constraints
 */
public class LecturerValidator 
{
    /**
     * @brief Verifica i vincoli dei dati di un docente e ne restituisce la versione normalizzata
     * 
     * @param[in] input I dati del docente, così come inseriti nel modulo, da verificare
     * 
     * @throws IllegalArgumentException Se il parametro fornito vale `null`
     * @throws ValidationException Se uno o più campi non rispettano i vincoli: l'eccezione associa ad ogni campo errato il relativo messaggio
     * 
     * @return Nuovi dati con i valori normalizzati: spazi iniziali e finali rimossi ed email in minuscolo
     */
    public LecturerInput validate(LecturerInput input) throws ValidationException
    {
        if(input == null)
            throw new IllegalArgumentException("Lecturer input cannot be null");

        Map<Field, String> errors = new EnumMap<>(Field.class);

        String cleanEmail = cleanValue(input.getEmail()).toLowerCase(Locale.ROOT);
        String cleanFirstName = cleanValue(input.getFirstName());
        String cleanLastName = cleanValue(input.getLastName());

        if(cleanEmail.isEmpty())
            errors.put(Field.EMAIL, "L'email è obbligatoria");
        else if(!Constraints.EMAIL.matcher(cleanEmail).matches())
            errors.put(Field.EMAIL, "Formato dell'email non valido");

        if(cleanFirstName.isEmpty())
            errors.put(Field.FIRST_NAME, "Il nome è obbligatorio");
        else if(cleanFirstName.length() > Constraints.MAX_TEXT_LENGTH)
            errors.put(Field.FIRST_NAME, "Massimo " + Constraints.MAX_TEXT_LENGTH + " caratteri");
        else if(!Constraints.PERSON_NAME.matcher(cleanFirstName).matches())
            errors.put(Field.FIRST_NAME, "Formato del nome non valido");

        if(cleanLastName.isEmpty())
            errors.put(Field.LAST_NAME, "Il cognome è obbligatorio");
        else if(cleanLastName.length() > Constraints.MAX_TEXT_LENGTH)
            errors.put(Field.LAST_NAME, "Massimo " + Constraints.MAX_TEXT_LENGTH + " caratteri");
        else if(!Constraints.PERSON_NAME.matcher(cleanLastName).matches())
            errors.put(Field.LAST_NAME, "Formato del cognome non valido");

        if(!errors.isEmpty())
            throw new ValidationException(errors);

        return new LecturerInput(cleanEmail, cleanFirstName, cleanLastName);
    }

    /**
     * @brief Rimuove gli spazi iniziali e finali, trattando un valore assente come testo vuoto
     * 
     * @param[in] value Testo da normalizzare
     * 
     * @return Il testo senza spazi iniziali e finali, oppure una stringa vuota
     */
    private static String cleanValue(String value)
    {
        return value == null ? "" : value.trim();
    }
}