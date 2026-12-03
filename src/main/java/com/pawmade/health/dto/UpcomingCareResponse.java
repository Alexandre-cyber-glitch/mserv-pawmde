package com.pawmade.health.dto;

import com.pawmade.health.constant.HealthCareType;

import java.time.LocalDate;

/** Un rappel à venir (ou en retard), issu du dernier soin de ce type. */
public record UpcomingCareResponse(
        Long eventId,
        HealthCareType type,
        String label,
        LocalDate dueOn
) {
}
