package com.pawmade.watering.dto;

import java.time.LocalDate;
import java.util.List;

/**
 * Suivi de l'arrosage d'une plante.
 * nextDueOn : dernier arrosage + fréquence ; null si la fréquence n'est pas
 * renseignée. Jamais arrosée (mais fréquence connue) -> aujourd'hui.
 */
public record GetWateringResponse(
        List<WateringResponse> entries,
        Integer frequencyDays,
        LocalDate lastWateredOn,
        LocalDate nextDueOn
) {
}
