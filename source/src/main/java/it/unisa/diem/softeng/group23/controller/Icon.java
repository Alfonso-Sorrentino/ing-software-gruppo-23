/**
 * @file Icon.java
 * @brief Controllo grafico che mostra un'icona vettoriale
 */

package it.unisa.diem.softeng.group23.controller;

import javafx.scene.Group;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.SVGPath;

/**
 * @class Icon
 * @brief Componente riutilizzabile che disegna un'icona scelta per nome
 *
 * Le icone sono disegnate come forme vettoriali, su una griglia di 24×24 unità e scalate alla
 * dimensione richiesta, quindi non richiedono file immagine tra le risorse. 
 * Il colore e lo spessore del tratto sono definiti nel foglio di stile.
 */
public class Icon extends StackPane
{
    private static final double GRID = 24;              ///< Lato della griglia su cui sono disegnati i percorsi
    private static final double DEFAULT_SIZE = 16;      ///< Lato predefinito dell'icona in pixel

    /** @brief Icone disponibili, ciascuna con il proprio percorso SVG */
    private enum Glyph
    {
        CLOCK          ("M3 12 A9 9 0 1 0 21 12 A9 9 0 1 0 3 12 M12 7 V12 L15 14"),                         ///< Orologio
        TIMELINE       ("M3 3 V21 M7 6 H15 M10 12 H20 M7 18 H13"),                                          ///< Linea temporale con barre orizzontali
        CALENDAR       ("M6 4.5 H18 A2.5 2.5 0 0 1 20.5 7 V18.5 A2.5 2.5 0 0 1 18 21 H6 A2.5 2.5 0 0 1 3.5 18.5 V7 A2.5 2.5 0 0 1 6 4.5 Z " + "M3.5 9.5 H20.5 M8 2.5 V6.5 M16 2.5 V6.5"),                                   ///< Calendario
        CALENDAR_CHECK ("M6 4.5 H18 A2.5 2.5 0 0 1 20.5 7 V18.5 A2.5 2.5 0 0 1 18 21 H6 A2.5 2.5 0 0 1 3.5 18.5 V7 A2.5 2.5 0 0 1 6 4.5 Z " + "M3.5 9.5 H20.5 M8 2.5 V6.5 M16 2.5 V6.5 M8.5 15.5 L11 18 L15.5 13.5"),       ///< Calendario con segno di spunta
        CHEVRON_LEFT   ("M15 6 L9 12 L15 18"),                                                              ///< Freccia verso sinistra
        CHEVRON_RIGHT  ("M9 6 L15 12 L9 18"),                                                               ///< Freccia verso destra
        ARROW_RIGHT    ("M5 12 H19 M13 6 L19 12 L13 18"),                                                   ///< Freccia verso destra con asta
        SEARCH         ("M4 11 A7 7 0 1 0 18 11 A7 7 0 1 0 4 11 M16 16 L21 21"),                            ///< Lente di ingrandimento
        BUILDING       ("M4 21 V5.5 A2.5 2.5 0 0 1 6.5 3 H11.5 A2.5 2.5 0 0 1 14 5.5 V21 " + "M14 9 H17.5 A2.5 2.5 0 0 1 20 11.5 V21 " + "M2.5 21 H21.5 " + "M7.5 7 H10.5 M7.5 10.5 H10.5 M7.5 14 H10.5 " + "M16.5 13 H17.5 M16.5 16.5 H17.5 " + "M7.5 21 V18.5 A1.5 1.5 0 0 1 10.5 18.5 V21"),     ///< Edificio
        USERS          ("M9 4 A3.5 3.5 0 1 1 9 11 A3.5 3.5 0 1 1 9 4 Z " + "M2 20 C2 16 5 14 9 14 C13 14 16 16 16 20 " + "M16 4.5 A3 3 0 0 1 16 10.5 M18 14.5 C20.5 15 22 17 22 20"),                                       ///< Gruppo di persone
        FILE           ("M7.5 2.5 H14 L19 7.5 V19 A2.5 2.5 0 0 1 16.5 21.5 H7.5 A2.5 2.5 0 0 1 5 19 V5 A2.5 2.5 0 0 1 7.5 2.5 Z " + "M14 2.5 V6 A1.5 1.5 0 0 0 15.5 7.5 H19 " + "M8.5 13 H15.5 M8.5 17 H13"),               ///< Documento
        ALERT          ("M12 3 L22 20 H2 Z M12 9 V14 M12 17 V17.01"),                                       ///< Triangolo di avvido
        HELP           ("M12 3 A9 9 0 1 1 12 21 A9 9 0 1 1 12 3 Z " + "M9.5 9.5 C9.5 7 14.5 7 14.5 9.5 C14.5 11.5 12 11.5 12 14 M12 17 V17.01"),            ///< Punto interrogativo in un cerchio
        PLUS           ("M12 5 V19 M5 12 H19"),                                                             ///< Simbolo +
        CLOSE          ("M6 6 L18 18 M18 6 L6 18"),                                                         ///< Croce di chiusura
        PENCIL         ("M4 20 L5 15 L16 4 L20 8 L9 19 Z M14 6 L18 10"),                                    ///< Matita
        TRASH          ("M4 7 H20 M9 7 V4 H15 V7 M6 7 L7 20 H17 L18 7 M10 11 V16 M14 11 V16"),              ///< Cestino
        REPEAT         ("M4 12 A8 8 0 0 1 18 6.5 M18 3 V7 H14 M20 12 A8 8 0 0 1 6 17.5 M6 21 V17 H10");     ///< Frecce circolari

        private final String path;                      ///< Percorso SVG dell'icona espresso nelle coordinate della griglia

        /**
         * @brief Associa all'icona il suo percorso SVG
         * @param[in] path Percorso SVG
         */
        Glyph(String path)
        {
            this.path = path;
        }
    }

    private final SVGPath glyph = new SVGPath();        ///< Forma disegnata
    private final Group holder = new Group(glyph);      ///< Contenitore che include la scala nei propri bounds

    private String name;                                ///< Nome dell'icona da disegnare
    private double size;                                ///< Lato dell'icona in pixel

    /**
     * @brief Crea un'icona vuota con la dimensione predefinita
     *
     * Il costruttore senza parametri è richiesto da FXMLLoader: nome e dimensione 
     * sono poi impostati tramite gli attributi del file FXML.
     */
    public Icon()
    {
        glyph.getStyleClass().add("icon");
        getChildren().add(holder);
        setSize(DEFAULT_SIZE);
    }


    /*------------------GETTER------------------*/


    /**
     * @brief Restituisce il nome dell'icona mostrata
     * @return Nome dell'icona
     */
    public String getName()
    {
        return name;
    }

    /**
     * @brief Restituisce la dimensione del lato dell'icona
     * @return Lato dell'icona in pixel
     */
    public double getSize()
    {
        return size;
    }


    /*------------------SETTER------------------*/


    /**
     * @brief Imposta l'icona da mostrare e la ridisegna
     * @param[in] name Nome di una delle icone previste dal componente
     */
    public void setName(String name)
    {
        if(name == null)
            throw new IllegalArgumentException("Icon name cannot be null");

        glyph.setContent(Glyph.valueOf(name).path);
        this.name = name;
    }   

    /**
     * @brief Imposta il lato dell'icona e la ridimensiona mantenendo le proporzioni
     * @param[in] size Lato dell'icona in pixel
     */
    public void setSize(double size)
    {
        if(size <= 0)
            throw new IllegalArgumentException("Icon size must be positive");

        this.size = size;
        double scale = size / GRID;
        glyph.setScaleX(scale);
        glyph.setScaleY(scale);

        setMinSize(size, size);
        setPrefSize(size, size);
        setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
    }
}