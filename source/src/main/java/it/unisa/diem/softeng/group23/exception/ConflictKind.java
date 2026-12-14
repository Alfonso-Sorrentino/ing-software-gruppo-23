/**
 * @file ConflictKind.java
 * @brief  Definisce le tipologie di risorse contese durante la rilevazione dei conflitti
 */

package it.unisa.diem.softeng.group23.exception;

/**
 * @class ConflictKind
 * @brief Identifica la risorsa che determina la sovrapposizione tra prenotazioni
 * 
 * `ConflictChecker` verifica prima i conflitti per aula e poi quelli per docente: se una
 * prenotazione è in conflitto per entrambe le risorse è segnalato solo CLASSROOM.
 *
 * @see ConflictException
 */
public enum ConflictKind
{
    CLASSROOM,  ///< L'aula è già occupata da un'altra prenotazione
    LECTURER    ///< Il docente è già impegnato in un'altra prenotazione
}