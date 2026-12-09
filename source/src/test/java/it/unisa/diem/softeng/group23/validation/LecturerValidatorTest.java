package it.unisa.diem.softeng.group23.validation;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import it.unisa.diem.softeng.group23.exception.Field;
import it.unisa.diem.softeng.group23.exception.ValidationException;
import it.unisa.diem.softeng.group23.input.LecturerInput;

public class LecturerValidatorTest 
{
    private static final String EMAIL = "m.rossi@unisa.it";
    private static final String FIRST_NAME = "Mario";
    private static final String LAST_NAME = "Rossi";

    private LecturerValidator validator;

    @BeforeEach
    public void setup()
    {
        validator = new LecturerValidator();
    }

    /** @brief Verifica che i dati siano rifiutati e restituisce l'eccezione sollevata */
    private ValidationException invalidValues(LecturerInput input)
    {
        return assertThrows(ValidationException.class, () -> validator.validate(input));
    }

    /** @brief TC-LV-01: il validatore rimuove gli spazi e converte l'e-mail in minuscolo */
    @Test
    public void testValidateNormalizes() throws ValidationException
    {
        LecturerInput input = validator.validate(new LecturerInput(" M.Rossi@UNISA.it ", " Mario ", " Rossi "));

        assertEquals("m.rossi@unisa.it", input.getEmail());
        assertEquals("Mario", input.getFirstName());
        assertEquals("Rossi", input.getLastName());
    }

    /** @brief TC-LV-02: l'e-mail ha un solo @, dominio unisa.it e prima della @ solo lettere, cifre, punto, trattino e underscore, senza punto iniziale o finale */
    @Test
    public void testValidateEmail()
    {
        assertDoesNotThrow(() -> validator.validate(new LecturerInput("a@unisa.it", FIRST_NAME, LAST_NAME)));
        assertDoesNotThrow(() -> validator.validate(new LecturerInput("mario_rossi-1@unisa.it", FIRST_NAME, LAST_NAME)));

        assertTrue(invalidValues(new LecturerInput(null, FIRST_NAME, LAST_NAME)).hasError(Field.EMAIL));
        assertTrue(invalidValues(new LecturerInput("   ", FIRST_NAME, LAST_NAME)).hasError(Field.EMAIL));
        assertTrue(invalidValues(new LecturerInput("m.rossi@gmail.com", FIRST_NAME, LAST_NAME)).hasError(Field.EMAIL));
        assertTrue(invalidValues(new LecturerInput("m.rossi@studenti.unisa.it", FIRST_NAME, LAST_NAME)).hasError(Field.EMAIL));
        assertTrue(invalidValues(new LecturerInput("@unisa.it", FIRST_NAME, LAST_NAME)).hasError(Field.EMAIL));
        assertTrue(invalidValues(new LecturerInput(".mrossi@unisa.it", FIRST_NAME, LAST_NAME)).hasError(Field.EMAIL));
        assertTrue(invalidValues(new LecturerInput("mrossi.@unisa.it", FIRST_NAME, LAST_NAME)).hasError(Field.EMAIL));
        assertTrue(invalidValues(new LecturerInput("m@rossi@unisa.it", FIRST_NAME, LAST_NAME)).hasError(Field.EMAIL));
        assertTrue(invalidValues(new LecturerInput("m rossi@unisa.it", FIRST_NAME, LAST_NAME)).hasError(Field.EMAIL));
    }

    /** @brief TC-LV-03: il nome è obbligatorio, ha al massimo 50 caratteri e contiene solo lettere, spazi, apostrofi e trattini */
    @Test
    public void testValidateFirstName()
    {
        assertDoesNotThrow(() -> validator.validate(new LecturerInput(EMAIL, "A", LAST_NAME)));
        assertDoesNotThrow(() -> validator.validate(new LecturerInput(EMAIL, "A".repeat(50), LAST_NAME)));
        assertDoesNotThrow(() -> validator.validate(new LecturerInput(EMAIL, "Maria Grazia", LAST_NAME)));
        assertDoesNotThrow(() -> validator.validate(new LecturerInput(EMAIL, "Anna-Maria", LAST_NAME)));
        assertDoesNotThrow(() -> validator.validate(new LecturerInput(EMAIL, "Niccolò", LAST_NAME)));

        assertTrue(invalidValues(new LecturerInput(EMAIL, null, LAST_NAME)).hasError(Field.FIRST_NAME));
        assertTrue(invalidValues(new LecturerInput(EMAIL, "   ", LAST_NAME)).hasError(Field.FIRST_NAME));
        assertTrue(invalidValues(new LecturerInput(EMAIL, "A".repeat(51), LAST_NAME)).hasError(Field.FIRST_NAME));
        assertTrue(invalidValues(new LecturerInput(EMAIL, "Mario2", LAST_NAME)).hasError(Field.FIRST_NAME));
    }

    /** @brief TC-LV-04: il cognome è obbligatorio, ha al massimo 50 caratteri e contiene solo lettere, spazi, apostrofi e trattini */
    @Test
    public void testValidateLastName()
    {
        assertDoesNotThrow(() -> validator.validate(new LecturerInput(EMAIL, FIRST_NAME, "A")));
        assertDoesNotThrow(() -> validator.validate(new LecturerInput(EMAIL, FIRST_NAME, "A".repeat(50))));
        assertDoesNotThrow(() -> validator.validate(new LecturerInput(EMAIL, FIRST_NAME, "De Luca")));
        assertDoesNotThrow(() -> validator.validate(new LecturerInput(EMAIL, FIRST_NAME, "D'Angelo")));

        assertTrue(invalidValues(new LecturerInput(EMAIL, FIRST_NAME, null)).hasError(Field.LAST_NAME));
        assertTrue(invalidValues(new LecturerInput(EMAIL, FIRST_NAME, "   ")).hasError(Field.LAST_NAME));
        assertTrue(invalidValues(new LecturerInput(EMAIL, FIRST_NAME, "A".repeat(51))).hasError(Field.LAST_NAME));
        assertTrue(invalidValues(new LecturerInput(EMAIL, FIRST_NAME, "Rossi!")).hasError(Field.LAST_NAME));
    }

    /** @brief TC-LV-05: tutti i campi errati sono segnalati insieme, e solo quelli */
    @Test
    public void testValidateMultipleErrors()
    {
        ValidationException errors = invalidValues(new LecturerInput("m.rossi@gmail.com", "", LAST_NAME));

        assertTrue(errors.hasError(Field.EMAIL));
        assertTrue(errors.hasError(Field.FIRST_NAME));
        assertEquals(2, errors.getErrors().size());
    }

    /** @brief TC-LV-06: dati assenti sono un errore di programmazione */
    @Test
    public void testValidateNull()
    {
        assertThrows(IllegalArgumentException.class, () -> validator.validate(null));
    }
}