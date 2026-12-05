/**
 * @file    ConflictKind.java
 *
 * @brief   Tipi di conflitto rilevabili tra prenotazioni.
 */

package it.unisa.diem.softeng.group23.exception;

/**
 * @enum    ConflictKind
 *
 * @brief   Identifica la risorsa contesa in una sovrapposizione tra prenotazioni.
 *
 * @see     ConflictException
 */
public enum ConflictKind
{
    CLASSROOM,      ///< L'aula è già occupata da un'altra prenotazione nella stessa fascia
    LECTURER        ///< Il docente è già impegnato in un'altra prenotazione nella stessa fascia
}