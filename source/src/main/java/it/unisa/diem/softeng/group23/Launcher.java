/**
 * @file Launcher.java
 * @brief Punto di ingresso del JAR eseguibile dell'applicazione
 */

package it.unisa.diem.softeng.group23;

/**
 * @class Launcher
 * @brief Avvia `App` da una classe che non estende `Application`
 *
 * Se la classe indicata come principale nel JAR estende `Application`, l'avvio con
 * `java -jar` si interrompe con l'errore "JavaFX runtime components are missing".
 * Questa classe fa da tramite e permette di avviare il JAR che contiene tutte
 * le dipendenze.
 *
 * @see App
 */
public class Launcher
{
    /**
     * @brief Avvia l'applicazione delegando ad `App.main()`
     * @param[in] args Argomenti della riga di comando
     */
    public static void main(String[] args)
    {
        App.main(args);
    }
}