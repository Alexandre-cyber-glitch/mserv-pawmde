package com.pawmade.health.dto;

import com.pawmade.health.constant.HealthCareType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Corps du POST (création) et du PUT (remplacement complet) d'un soin.
 * nextDueOn = null : pas de rappel. Sinon il doit être après doneOn
 * (vérifié dans le service : règle sur deux champs).
 */
public record SaveHealthEventRequest(
        @NotNull HealthCareType type,
        @Size(max = 100) String label,
        @NotNull @PastOrPresent LocalDate doneOn,
        LocalDate nextDueOn,
        @Size(max = 300) String note
) {
}
