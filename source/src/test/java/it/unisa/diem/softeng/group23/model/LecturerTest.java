package it.unisa.diem.softeng.group23.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LecturerTest
{
    private Lecturer rossiMario;

    @BeforeEach
    public void setup()
    {
        rossiMario = new Lecturer("id-1", "m.rossi@unisa.it", "Mario", "Rossi");
    }


    /*------------------ORDINAMENTO PER COGNOME------------------*/


    /** @brief TC-LE-01: compareTo restituisce <0 se il cognome del docente precede quello dell'altro */
    @Test
    public void compareToLastNameNeg()
    {
        Lecturer other = new Lecturer("id-2", "m.bianchi@unisa.it", "Mario", "Bianchi");

        assertTrue(other.compareTo(rossiMario) < 0);
    }

    /** @brief TC-LE-02: compareTo restituisce >0 se il cognome del docente segue quello dell'altro */
    @Test
    public void compareToLastNamePos()
    {
        Lecturer other = new Lecturer("id-2", "m.bianchi@unisa.it", "Mario", "Bianchi");

        assertTrue(rossiMario.compareTo(other) > 0);
    }

    /** @brief TC-LE-03: il cognome ha la precedenza sul nome (Bianchi Zeno precede Rossi Mario) */
    @Test
    public void compareToLastNamePriority()
    {
        Lecturer other = new Lecturer("id-2", "z.bianchi@unisa.it", "Zeno", "Bianchi");

        assertTrue(other.compareTo(rossiMario) < 0);
    }


    /*------------------ORDINAMENTO PER NOME E ID------------------*/


    /** @brief TC-LE-04: a parità di cognome, compareTo restituisce <0 se il nome del docente precede quello dell'altro */
    @Test
    public void compareToFirstNameNeg()
    {
        Lecturer other = new Lecturer("id-2", "a.rossi@unisa.it", "Anna", "Rossi");

        assertTrue(other.compareTo(rossiMario) < 0);
    }

    /** @brief TC-LE-05: a parità di cognome, compareTo restituisce >0 se il nome del docente segue quello dell'altro */
    @Test
    public void compareToFirstNamePos()
    {
        Lecturer other = new Lecturer("id-2", "a.rossi@unisa.it", "Anna", "Rossi");

        assertTrue(rossiMario.compareTo(other) > 0);
    }

    /** @brief TC-LE-06: a parità di cognome e nome, compareTo restituisce <0 se l'id del docente precede quello dell'altro */
    @Test
    public void compareToIdNeg()
    {
        Lecturer other = new Lecturer("id-2", "mario.rossi@unisa.it", "Mario", "Rossi");

        assertTrue(rossiMario.compareTo(other) < 0);
    }

    /** @brief TC-LE-07: a parità di cognome e nome, compareTo restituisce >0 se l'id del docente segue quello dell'altro */
    @Test
    public void compareToIdPos()
    {
        Lecturer other = new Lecturer("id-2", "mario.rossi@unisa.it", "Mario", "Rossi");

        assertTrue(other.compareTo(rossiMario) > 0);
    }

    /** @brief TC-LE-08: compareTo restituisce =0 se i due docenti hanno stessi cognome, nome e id */
    @Test
    public void compareToEql()
    {
        Lecturer other = new Lecturer("id-1", "m.rossi@unisa.it", "Mario", "Rossi");

        assertTrue(rossiMario.compareTo(other) == 0);
    }

    /** @brief TC-LE-09: compareTo restituisce =0 se il docente è confrontato con sé stesso */
    @Test
    public void compareToItself()
    {
        assertTrue(rossiMario.compareTo(rossiMario) == 0);
    }


    /*------------------CASE-INSENSITIVE------------------*/


    /** @brief TC-LE-10: cognomi che differiscono solo per maiuscole e minuscole sono uguali, quindi decide il nome */
    @Test
    public void compareToLastNameEqlIn()
    {
        Lecturer other = new Lecturer("id-2", "a.rossi@unisa.it", "Anna", "ROSSI");

        assertTrue(other.compareTo(rossiMario) < 0);
    }

    /** @brief TC-LE-11: nomi che differiscono solo per maiuscole e minuscole sono uguali, quindi decide l'id */
    @Test
    public void compareToFirstNameEqlIn()
    {
        Lecturer other = new Lecturer("id-2", "mario.rossi@unisa.it", "MARIO", "Rossi");

        assertTrue(rossiMario.compareTo(other) < 0);
    }

    /** @brief TC-LE-12: "de Luca" precede "Zanetti" nonostante la minuscola iniziale */
    @Test
    public void compareToLowercaseLastName()
    {
        Lecturer deLuca = new Lecturer("id-2", "g.deluca@unisa.it", "Giulia", "de Luca");
        Lecturer zanetti = new Lecturer("id-3", "p.zanetti@unisa.it", "Paolo", "Zanetti");

        assertTrue(deLuca.compareTo(zanetti) < 0);
    }


    /*------------------NOME COMPLETO------------------*/


    /** @brief TC-LE-13: getFullName restituisce nome e cognome separati da uno spazio */
    @Test
    public void getFullName()
    {
        assertEquals("Mario Rossi", rossiMario.getFullName());
    }

    /** @brief TC-LE-14: getFullName riflette le modifiche di nome e cognome */
    @Test
    public void getFullNameAfterUpdate()
    {
        rossiMario.setFirstName("Luca");
        rossiMario.setLastName("Bianchi");

        assertEquals("Luca Bianchi", rossiMario.getFullName());
    }
}