package com.pawmade.health.dto;

import java.util.List;

/**
 * Carnet de santé d'un animal :
 * - upcoming : rappels triés du plus urgent au plus lointain ;
 * - history  : soins faits, du plus récent au plus ancien.
 */
public record GetHealthResponse(
        List<UpcomingCareResponse> upcoming,
        List<HealthEventResponse> history
) {
}
