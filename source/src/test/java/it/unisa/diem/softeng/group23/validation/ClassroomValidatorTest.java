package it.unisa.diem.softeng.group23.validation;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import it.unisa.diem.softeng.group23.exception.Field;
import it.unisa.diem.softeng.group23.exception.ValidationException;
import it.unisa.diem.softeng.group23.input.ClassroomInput;

public class ClassroomValidatorTest
{
    private static final String CODE = "CLS-01";
    private static final String NAME = "Aula B";
    private static final String BUILDING = "Edificio E2";
    private static final String FLOOR = "0";
    private static final String CAPACITY = "200"; 

    private ClassroomValidator validator;

    @BeforeEach
    public void setup()
    {
        validator = new ClassroomValidator();
    }

    /** @brief Verifica che i dati siano rifiutati e restituisce l'eccezione sollevata */
    private ValidationException invalidValues(ClassroomInput input)
    {
        return assertThrows(ValidationException.class, () -> validator.validate(input));
    }

    /** @brief TC-CV-01: il validatore rimuove gli spazi e converte il codice in maiuscolo */
    @Test
    public void testValidateNormalizes() throws ValidationException
    {
        ClassroomInput input = validator.validate(new ClassroomInput(" cod1 ", " class1 ", " build1 ", " 1 ", " 50 "));

        assertEquals("COD1", input.getCode());
        assertEquals("class1", input.getName());
        assertEquals("build1", input.getBuilding());
        assertEquals("1", input.getFloor());
        assertEquals("50", input.getCapacity());
    }

    /** @brief TC-CV-02: il codice ha da 1 a 10 caratteri tra lettere, cifre e trattino, non in prima o ultima posizione */
    @Test
    public void testValidateCode()
    {
        assertDoesNotThrow(() -> validator.validate(new ClassroomInput("A", NAME, BUILDING, FLOOR, CAPACITY)));
        assertDoesNotThrow(() -> validator.validate(new ClassroomInput("AABBCCDDEE", NAME, BUILDING, FLOOR, CAPACITY)));

        assertTrue(invalidValues(new ClassroomInput(null, NAME, BUILDING, FLOOR, CAPACITY)).hasError(Field.CODE));
        assertTrue(invalidValues(new ClassroomInput("  ", NAME, BUILDING, FLOOR, CAPACITY)).hasError(Field.CODE));
        assertTrue(invalidValues(new ClassroomInput("-COD", NAME, BUILDING, FLOOR, CAPACITY)).hasError(Field.CODE));
        assertTrue(invalidValues(new ClassroomInput("COD-", NAME, BUILDING, FLOOR, CAPACITY)).hasError(Field.CODE));
        assertTrue(invalidValues(new ClassroomInput("AA_BB", NAME, BUILDING, FLOOR, CAPACITY)).hasError(Field.CODE));
        assertTrue(invalidValues(new ClassroomInput("AABBCCDDEEF", NAME, BUILDING, FLOOR, CAPACITY)).hasError(Field.CODE));
    }

     /** @brief TC-CV-03: il nome è obbligatorio e ha al massimo 50 caratteri */
    @Test
    public void testValidateName()
    {
        assertDoesNotThrow(() -> validator.validate(new ClassroomInput(CODE, "A", BUILDING, FLOOR, CAPACITY)));
        assertDoesNotThrow(() -> validator.validate(new ClassroomInput(CODE, "A".repeat(50), BUILDING, FLOOR, CAPACITY)));

        assertTrue(invalidValues(new ClassroomInput(CODE, null, BUILDING, FLOOR, CAPACITY)).hasError(Field.NAME));
        assertTrue(invalidValues(new ClassroomInput(CODE, "  ", BUILDING, FLOOR, CAPACITY)).hasError(Field.NAME));
        assertTrue(invalidValues(new ClassroomInput(CODE, "A".repeat(51), BUILDING, FLOOR, CAPACITY)).hasError(Field.NAME));
    }

    /** @brief TC-CV-04: l'edificio è obbligatorio e ha al massimo 50 caratteri */
    @Test
    public void testValidateBuilding()
    {
        assertDoesNotThrow(() -> validator.validate(new ClassroomInput(CODE, NAME, "A", FLOOR, CAPACITY)));
        assertDoesNotThrow(() -> validator.validate(new ClassroomInput(CODE, NAME, "A".repeat(50), FLOOR, CAPACITY)));

        assertTrue(invalidValues(new ClassroomInput(CODE, NAME, null, FLOOR, CAPACITY)).hasError(Field.BUILDING));
        assertTrue(invalidValues(new ClassroomInput(CODE, NAME, "   ", FLOOR, CAPACITY)).hasError(Field.BUILDING));
        assertTrue(invalidValues(new ClassroomInput(CODE, NAME, "A".repeat(51), FLOOR, CAPACITY)).hasError(Field.BUILDING));
    }

    /** @brief TC-CV-05: il piano è obbligatorio, è un numero intero ed è compreso tra -3 e 20 */
    @Test
    public void testValidateFloor()
    {
        assertDoesNotThrow(() -> validator.validate(new ClassroomInput(CODE, NAME, BUILDING, "-3", CAPACITY)));
        assertDoesNotThrow(() -> validator.validate(new ClassroomInput(CODE, NAME, BUILDING, "20", CAPACITY)));

        assertTrue(invalidValues(new ClassroomInput(CODE, NAME, BUILDING, null, CAPACITY)).hasError(Field.FLOOR));
        assertTrue(invalidValues(new ClassroomInput(CODE, NAME, BUILDING, "  ", CAPACITY)).hasError(Field.FLOOR));
        assertTrue(invalidValues(new ClassroomInput(CODE, NAME, BUILDING, "text", CAPACITY)).hasError(Field.FLOOR));
        assertTrue(invalidValues(new ClassroomInput(CODE, NAME, BUILDING, "1.5", CAPACITY)).hasError(Field.FLOOR));
        assertTrue(invalidValues(new ClassroomInput(CODE, NAME, BUILDING, "-4", CAPACITY)).hasError(Field.FLOOR));
        assertTrue(invalidValues(new ClassroomInput(CODE, NAME, BUILDING, "21", CAPACITY)).hasError(Field.FLOOR));
    }

    /** @brief TC-CV-06: la capienza è obbligatoria, è un numero intero ed è compresa tra 1 e 1000 */
    @Test
    public void testValidateCapacity()
    {
        assertDoesNotThrow(() -> validator.validate(new ClassroomInput(CODE, NAME, BUILDING, FLOOR, "1")));
        assertDoesNotThrow(() -> validator.validate(new ClassroomInput(CODE, NAME, BUILDING, FLOOR, "1000")));

        assertTrue(invalidValues(new ClassroomInput(CODE, NAME, BUILDING, FLOOR, null)).hasError(Field.CAPACITY));
        assertTrue(invalidValues(new ClassroomInput(CODE, NAME, BUILDING, FLOOR, "   ")).hasError(Field.CAPACITY));
        assertTrue(invalidValues(new ClassroomInput(CODE, NAME, BUILDING, FLOOR, "text")).hasError(Field.CAPACITY));
        assertTrue(invalidValues(new ClassroomInput(CODE, NAME, BUILDING, FLOOR, "50.5")).hasError(Field.CAPACITY));
        assertTrue(invalidValues(new ClassroomInput(CODE, NAME, BUILDING, FLOOR, "0")).hasError(Field.CAPACITY));
        assertTrue(invalidValues(new ClassroomInput(CODE, NAME, BUILDING, FLOOR, "1001")).hasError(Field.CAPACITY));
    }

    /** @brief TC-CV-07: tutti i campi errati sono segnalati insieme, e solo quelli */
    @Test
    public void testValidateMultipleErrors()
    {
        ValidationException errors = invalidValues(new ClassroomInput("", NAME, BUILDING, FLOOR, "text"));

        assertTrue(errors.hasError(Field.CODE));
        assertTrue(errors.hasError(Field.CAPACITY));
        assertEquals(2, errors.getErrors().size());
    }

    /** @brief TC-CV-08: dati assenti sono un errore di programmazione */
    @Test
    public void testValidateNull()
    {
        assertThrows(IllegalArgumentException.class, () -> validator.validate(null));
    }
}