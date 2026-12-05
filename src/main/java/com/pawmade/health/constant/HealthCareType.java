package com.pawmade.health.constant;

/** Type de soin enregistré dans le carnet de santé. */
public enum HealthCareType {
    VACCINE("Vaccine"),
    DEWORMING("Deworming"),
    FLEA_TICK("Flea & tick"),
    VET_VISIT("Vet visit"),
    OTHER("Care");

    /** Libellé affiché (titres des alertes). */
    private final String label;

    HealthCareType(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
