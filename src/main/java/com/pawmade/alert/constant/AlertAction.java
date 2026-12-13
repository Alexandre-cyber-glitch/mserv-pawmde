package com.pawmade.alert.constant;

/** Action rapide proposée par l'appli pour traiter l'alerte. */
public enum AlertAction {
    /** Refaire le soin : bloc de soin prérempli (type + nom). */
    RENEW_CARE,
    /** Enregistrer un arrosage aujourd'hui. */
    WATER,
    /** Ouvrir les souvenirs du jour. */
    OPEN_MEMORIES,
    /** Information seulement (anniversaire). */
    NONE
}
