package it.unisa.diem.softeng.group23.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

public class LecturerTest
{
    private Lecturer rossiMario;    ///< Fixture: docente di riferimento, ricreato prima di ogni test

    @BeforeEach
    public void setUp()
    {
        rossiMario = new Lecturer("id-1", "m.rossi@unisa.it", "Mario", "Rossi");
    }


    /*------------------compareTo------------------*/


    @Test
    @DisplayName("Cognomi diversi: precede il docente con il cognome alfabeticamente minore")
    public void testCompareTo1()
    {
        Lecturer bianchi = new Lecturer("id-2", "m.bianchi@unisa.it", "Mario", "Bianchi");

        assertEquals(-1, bianchi.compareTo(rossiMario));
        assertEquals(1, rossiMario.compareTo(bianchi));
    }

    @Test
    @DisplayName("Bianchi Zeno precede Rossi Mario anche se Zeno segue Mario")
    public void testCompareTo2()
    {
        Lecturer bianchiZeno = new Lecturer("id-2", "z.bianchi@unisa.it", "Zeno", "Bianchi");

        assertEquals(-1, bianchiZeno.compareTo(rossiMario));
    }

    @Test
    @DisplayName("Stesso cognome: precede il docente con il nome alfabeticamente minore")
    public void testCompareTo3()
    {
        Lecturer rossiAnna = new Lecturer("id-2", "a.rossi@unisa.it", "Anna", "Rossi");

        assertEquals(-1, rossiAnna.compareTo(rossiMario));
        assertEquals(1, rossiMario.compareTo(rossiAnna));
    }

    @Test
    @DisplayName("Il confronto del cognome non distingue maiuscole e minuscole")
    public void testCompareTo4()
    {
        Lecturer upperRossiAnna = new Lecturer("id-2", "a.rossi@unisa.it", "Anna", "ROSSI");

        assertEquals(-1, upperRossiAnna.compareTo(rossiMario));
    }

    @Test
    @DisplayName("Il confronto del nome non distingue maiuscole e minuscole")
    public void testCompareTo5()
    {
        Lecturer upperMario = new Lecturer("id-2", "mario.rossi@unisa.it", "MARIO", "Rossi");

        assertEquals(-1, rossiMario.compareTo(upperMario));
    }

    @Test
    @DisplayName("Verifica che il confronto ignori le maiuscole")
    public void testCompareTo6()
    {
        Lecturer deLuca = new Lecturer("id-2", "g.deluca@unisa.it", "Giulia", "de Luca");
        Lecturer zanetti = new Lecturer("id-3", "p.zanetti@unisa.it", "Paolo", "Zanetti");

        assertEquals(-1, deLuca.compareTo(zanetti));
        assertEquals(1, zanetti.compareTo(deLuca));
    }

    @Test
    @DisplayName("Stessi cognome e nome: precede il docente con l'id lessicograficamente minore")
    public void testCompareTo7()
    {
        Lecturer homonym = new Lecturer("id-2", "mario.rossi@unisa.it", "Mario", "Rossi");

        assertEquals(-1, rossiMario.compareTo(homonym));
        assertEquals(1, homonym.compareTo(rossiMario));
    }

    @Test
    @DisplayName("Docenti con stessi cognome, nome e id coincidono")
    public void testCompareTo8()
    {
        Lecturer same = new Lecturer("id-1", "m.rossi@unisa.it", "Mario", "Rossi");

        assertEquals(0, rossiMario.compareTo(same));
        assertEquals(0, same.compareTo(rossiMario));
    }

    @Test
    @DisplayName("Un docente confrontato con sé stesso coincide")
    public void testCompareTo9()
    {
        assertEquals(0, rossiMario.compareTo(rossiMario));
    }


    /*------------------getFullName------------------*/


    @Test
    @DisplayName("Il nome completo è composto da nome e cognome separati da uno spazio")
    public void testGetFullName1()
    {
        assertEquals("Mario Rossi", rossiMario.getFullName());
    }

    @Test
    @DisplayName("Il nome completo riflette le modifiche di nome e cognome")
    public void testGetFullName2()
    {
        rossiMario.setFirstName("Luca");
        rossiMario.setLastName("Bianchi");

        assertEquals("Luca Bianchi", rossiMario.getFullName());
    }
}