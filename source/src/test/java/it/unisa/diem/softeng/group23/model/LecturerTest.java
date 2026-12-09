package it.unisa.diem.softeng.group23.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

public class LecturerTest
{
    private Lecturer rossiMario;

    @BeforeEach
    public void setup()
    {
        rossiMario = new Lecturer("id-1", "m.rossi@unisa.it", "Mario", "Rossi");
    }


    /*------------------compareTo------------------*/


    /** @brief TC-LC-01: Cognomi diversi: precede il docente con il cognome alfabeticamente minore */
    @Test
    public void testCompareTo1()
    {
        Lecturer bianchi = new Lecturer("id-2", "m.bianchi@unisa.it", "Mario", "Bianchi");

        assertTrue(bianchi.compareTo(rossiMario) < 0);
        assertTrue(rossiMario.compareTo(bianchi) > 0);
    }

    /** @brief TC-LC-02: Bianchi Zeno precede Rossi Mario anche se Zeno segue Mario */
    @Test
    public void testCompareTo2()
    {
        Lecturer bianchiZeno = new Lecturer("id-2", "z.bianchi@unisa.it", "Zeno", "Bianchi");

        assertTrue(bianchiZeno.compareTo(rossiMario) < 0);
    }

    /** @brief TC-LC-03: Stesso cognome: precede il docente con il nome alfabeticamente minore */
    @Test
    public void testCompareTo3()
    {
        Lecturer rossiAnna = new Lecturer("id-2", "a.rossi@unisa.it", "Anna", "Rossi");

        assertTrue(rossiAnna.compareTo(rossiMario) < 0);
        assertTrue(rossiMario.compareTo(rossiAnna) > 0);
    }

    /** @brief TC-LC-04: Il confronto del cognome non distingue maiuscole e minuscole */
    @Test
    public void testCompareTo4()
    {
        Lecturer upperRossiAnna = new Lecturer("id-2", "a.rossi@unisa.it", "Anna", "ROSSI");

        assertTrue(upperRossiAnna.compareTo(rossiMario) < 0);
    }

    /** @brief TC-LC-05: Il confronto del nome non distingue maiuscole e minuscole */
    @Test
    public void testCompareTo5()
    {
        Lecturer upperMario = new Lecturer("id-2", "mario.rossi@unisa.it", "MARIO", "Rossi");

        assertTrue(rossiMario.compareTo(upperMario) < 0);
    }

    /** @brief TC-LC-06: Verifica che il confronto ignori le maiuscole */
    @Test
    public void testCompareTo6()
    {
        Lecturer deLuca = new Lecturer("id-2", "g.deluca@unisa.it", "Giulia", "de Luca");
        Lecturer zanetti = new Lecturer("id-3", "p.zanetti@unisa.it", "Paolo", "Zanetti");

        assertTrue(deLuca.compareTo(zanetti) < 0);
        assertTrue(zanetti.compareTo(deLuca) > 0);
    }

    /** @brief TC-LC-07: Stessi cognome e nome: precede il docente con l'id lessicograficamente minore */
    @Test
    public void testCompareTo7()
    {
        Lecturer homonym = new Lecturer("id-2", "mario.rossi@unisa.it", "Mario", "Rossi");

        assertTrue(rossiMario.compareTo(homonym) < 0);
        assertTrue(homonym.compareTo(rossiMario) > 0);
    }

    /** @brief TC-LC-08: Docenti con stessi cognome, nome e id coincidono */
    @Test
    public void testCompareTo8()
    {
        Lecturer same = new Lecturer("id-1", "m.rossi@unisa.it", "Mario", "Rossi");

        assertEquals(0, rossiMario.compareTo(same));
        assertEquals(0, same.compareTo(rossiMario));
    }

    /** @brief TC-LC-09: Un docente confrontato con sé stesso coincide */
    @Test
    public void testCompareTo9()
    {
        assertEquals(0, rossiMario.compareTo(rossiMario));
    }

    /** @brief TC-LC-10: Un docente confrontato con null lo precede */
    @Test
    public void testCompareTo10()
    {
        assertTrue(rossiMario.compareTo(null) < 0);
    }


    /*------------------getFullName------------------*/


    /** @brief TC-LC-11: Il nome completo è composto da nome e cognome separati da uno spazio */
    @Test
    public void testGetFullName1()
    {
        assertEquals("Mario Rossi", rossiMario.getFullName());
    }

    /** @brief TC-LC-12: Il nome completo riflette le modifiche di nome e cognome */
    @Test
    public void testGetFullName2()
    {
        rossiMario.setFirstName("Luca");
        rossiMario.setLastName("Bianchi");

        assertEquals("Luca Bianchi", rossiMario.getFullName());
    }
}