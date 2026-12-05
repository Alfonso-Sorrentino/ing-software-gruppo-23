/**
 * @file    ConflictKind.java
 * @brief   Definisce le tipologie di risorse contese durante la rilevazione dei conflitti
 */

package it.unisa.diem.softeng.group23.exception;

/**
 * @enum ConflictKind
 * 
 * @brief Identifica la risorsa che determina la sovrapposizione tra prenotazioni.
 *
 * @see ConflictException
 */
public enum ConflictKind
{
    CLASSROOM,  ///< Conflitto generato dalla sovrapposizione oraria di più prenotazioni all'interno della medesima aula.
    LECTURER    ///< Conflitto generato dalla contemporanea assegnazione del medesimo docente a più prenotazioni distinte.
}