/**
 * @file Icon.java
 * @brief Controllo grafico che mostra un'icona vettoriale.
 */

package it.unisa.diem.softeng.group23.controller;

import javafx.scene.layout.StackPane;


/**
 * @class Icon
 * @brief Componente riutilizzabile che disegna un'icona scelta per nome.
 *
 * Le icone sono disegnate come forme vettoriali,
 * e non richiedono file immagine tra le risorse. Il colore è definito nel foglio di stile
 * style.css, così le icone seguono l'aspetto dell'interfaccia.
 */
public class Icon extends StackPane {

    private String name;    ///< Nome dell'icona da disegnare

    private double size;    ///< Lato dell'icona in pixel; positivo. */

    /**
     * @brief Crea un'icona vuota con la dimensione predefinita.
     *
     * Il costruttore senza parametri è richiesto da FXMLLoader; nome e dimensione sono poi
     * impostati tramite gli attributi del file FXML.
     */
    public Icon() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il nome dell'icona mostrata.
     *
     * @return Il nome dell'icona
     */
    public String getName() {
        return name;
    }

    /**
     * @brief Imposta l'icona da mostrare e la ridisegna.
     *
     * @param name Nome di una delle icone previste dal componente
     */
    public void setName(String name) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la dimensione del lato dell'icona.
     *
     * @return Il lato dell'icona in pixel.
     */
    public double getSize() {
        return size;
    }

    /**
     * @brief Imposta il lato dell'icona e la ridimensiona mantenendo le proporzioni
     *
     * @param size Lato dell'icona in pixel, deve essere > 0
     */
    public void setSize(double size) {
        throw new UnsupportedOperationException("Da implementare");
    }
}