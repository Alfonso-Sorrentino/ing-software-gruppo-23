package it.unisa.diem.softeng.group23.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ClassroomTest
{
    private Classroom classroom;

    @BeforeEach
    public void setup()
    {
        classroom = new Classroom(null, "B10", null, null, 0, 0);
    }


    /*------------------CASE-SENSITIVE------------------*/


    /** @brief TC-CR-01: compareTo restituisce <0 se il codice dell'aula precede quello dell'altra in ordine lessicografico */
    @Test
    public void compareToNeg()
    {
        Classroom other = new Classroom(null, "C20", null, null, 0, 0);

        assertTrue(classroom.compareTo(other) < 0);
    }

     /** @brief TC-CR-02: compareTo restituisce =0 se le due aule hanno lo stesso codice */
    @Test
    public void compareToEql()
    {
        Classroom other = new Classroom(null, "B10", null, null, 0, 0);

        assertTrue(classroom.compareTo(other) == 0);
    }

    
    /** @brief TC-CR-03: compareTo restituisce >0 se il codice dell'aula segue quello dell'altra in ordine lessicografico */
    @Test
    public void compareToPos()
    {
        Classroom other = new Classroom(null, "A08", null, null, 0, 0);

        assertTrue(classroom.compareTo(other) > 0);
    }


    /*------------------CASE-INSENSITIVE------------------*/


    /** @brief TC-CR-04: compareTo restituisce <0 se il codice dell'aula precede quello dell'altra, scritto in minuscolo */
    @Test
    public void compareToNegIn()
    {
        Classroom other = new Classroom(null, "c22", null, null, 0, 0);

        assertTrue(classroom.compareTo(other) < 0);
    }

    /** @brief TC-CR-05: compareTo restituisce =0 se i due codici differiscono solo per maiuscole e minuscole */
    @Test
    public void compareToEqlIn()
    {
        Classroom other = new Classroom(null, "b10", null, null, 0, 0);

        assertTrue(classroom.compareTo(other) == 0);
    }

    /** @brief TC-CR-06: compareTo restituisce >0 se il codice dell'aula segue quello dell'altra, scritto in minuscolo */
    @Test
    public void compareToPosIn()
    {
        Classroom other = new Classroom(null, "a12", null, null, 0, 0);

        assertTrue(classroom.compareTo(other) > 0);
    }
}