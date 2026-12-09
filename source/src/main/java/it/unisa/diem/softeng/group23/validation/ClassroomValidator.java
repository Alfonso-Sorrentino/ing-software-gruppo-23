/**
 * @file ClassroomValidator.java
 * @brief Validazione e normalizzazione dei dati di un'aula
 */

package it.unisa.diem.softeng.group23.validation;

import it.unisa.diem.softeng.group23.input.ClassroomInput;
import it.unisa.diem.softeng.group23.model.Constraints;
import it.unisa.diem.softeng.group23.service.ClassroomService;
import it.unisa.diem.softeng.group23.exception.Field;
import it.unisa.diem.softeng.group23.exception.ValidationException;

import java.util.Map;
import java.util.EnumMap;
import java.util.Locale;

/**
 * @brief Verifica i vincoli sintattici e semantici sui dati di un'aula
 *
 * Controlla il formato e la lunghezza del codice, la lunghezza di nome ed edificio, 
 * il piano e la capienza massima.
 * Il validatore rimuove gli spazi iniziali e finali di ogni campo, converte il codice in maiuscolo
 * e restituisce i dati normalizzati.
 * Se uno o più vincoli sono violati solleva una `ValidationException` che associa a ogni campo 
 * errato il relativo messaggio di errore.
 *
 * Non verifica l'unicità del codice, che richiede invece la lettura dell'archivio e spetta al `ClassroomService`.
 *
 * @see ClassroomService
 * @see ClassroomInput
 * @see Constraints
 */
public class ClassroomValidator 
{
    /**
     * @brief Verifica i vincoli dei dati di un'aula e ne restituisce la versione normalizzata
     * 
     * @param[in] input I dati dell'aula, così come inseriti nel modulo, da verificare
     * 
     * @throws IllegalArgumentException Se il parametro fornito vale `null`
     * @throws ValidationException Se uno o più campi non rispettano i vincoli: l'eccezione associa ad ogni campo errato il relativo messaggio
     *          
     * @return Nuovi dati con valori normalizzati: spazi iniziali e finali rimossi e codice in maiuscolo
     */
    public ClassroomInput validate(ClassroomInput input) throws ValidationException
    {
        if(input == null)
            throw new IllegalArgumentException("ClassroomValidator dependencies cannot be null");

        Map<Field, String> errors = new EnumMap<>(Field.class);

        String cleanCode = cleanValue(input.getCode()).toUpperCase(Locale.ROOT);
        String cleanName = cleanValue(input.getName());
        String cleanBuilding = cleanValue(input.getBuilding());
        String cleanFloor = cleanValue(input.getFloor());
        String cleanCapacity = cleanValue(input.getCapacity());

        Integer parsedFloor = parseValue(cleanFloor);
        Integer parsedCapacity = parseValue(cleanCapacity);

        if(cleanCode.isEmpty())
            errors.put(Field.CODE, "Il codice è obbligatorio");
        else if(!Constraints.CLASSROOM_CODE.matcher(cleanCode).matches())
            errors.put(Field.CODE, "Formato del codice non valido");

        if(cleanName.isEmpty())
            errors.put(Field.NAME, "Il nome è obbligatorio");
        else if(cleanName.length() > Constraints.MAX_TEXT_LENGTH)
            errors.put(Field.NAME, "Massimo " + Constraints.MAX_TEXT_LENGTH + " caratteri");

        if(cleanBuilding.isEmpty())
            errors.put(Field.BUILDING, "L'edificio è obbligatorio");
        else if(cleanBuilding.length() > Constraints.MAX_TEXT_LENGTH)
            errors.put(Field.BUILDING, "Massimo " + Constraints.MAX_TEXT_LENGTH + " caratteri");

        if(cleanFloor.isEmpty())
            errors.put(Field.FLOOR, "Il piano è obbligatorio");
        else if(parsedFloor == null)
            errors.put(Field.FLOOR, "Il pinao deve essere un numero intero");
        else if(parsedFloor < Constraints.MIN_FLOOR || parsedFloor > Constraints.MAX_FLOOR)
            errors.put(Field.FLOOR, "Il piano deve essere compreso tra " + Constraints.MIN_FLOOR + " e " + Constraints.MAX_FLOOR);

        if(cleanCapacity.isEmpty())
            errors.put(Field.CAPACITY, "La capacità è obbligatoria");
        else if(parsedCapacity == null)
            errors.put(Field.CAPACITY, "La capacità deve essere un numero intero");
        else if(parsedCapacity < Constraints.MIN_CAPACITY || parsedCapacity > Constraints.MAX_CAPACITY)
            errors.put(Field.CAPACITY, "La capacità deve essere compresa tra " + Constraints.MIN_CAPACITY + " e " + Constraints.MAX_CAPACITY);

        if(!errors.isEmpty())
            throw new ValidationException(errors);

        return new ClassroomInput(cleanCode, cleanName, cleanBuilding, String.valueOf(parsedFloor), String.valueOf(parsedCapacity));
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

    /**
     * @brief Converte un testo in numero intero
     * 
     * @param[in] text Testo già normalizzato
     * 
     * @return Il valore intero, `null` se il testo è vuoto o non è un numero intero
     */
    private static Integer parseValue(String text)
    {
        try
        {
            return Integer.valueOf(text);
        }
        catch(NumberFormatException e)
        {
            return null;
        }
    }
}
