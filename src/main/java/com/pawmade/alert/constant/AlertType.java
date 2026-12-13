package com.pawmade.alert.constant;

/** D'où vient l'alerte. L'ordre sert au tri quand deux alertes ont la même date. */
public enum AlertType {
    HEALTH,
    WATERING,
    BIRTHDAY,
    /** "Il y a un an aujourd'hui" : souvenirs du même jour les années passées. */
    MEMORY
}
