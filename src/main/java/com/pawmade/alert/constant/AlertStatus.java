package com.pawmade.alert.constant;

/** Urgence, calculée par rapport à aujourd'hui. */
public enum AlertStatus {
    /** Date dépassée. */
    OVERDUE,
    /** C'est aujourd'hui. */
    TODAY,
    /** Dans 1 à 7 jours. */
    SOON,
    /** Plus tard (dans l'horizon demandé). */
    LATER
}
