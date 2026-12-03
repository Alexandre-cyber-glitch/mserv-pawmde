package com.pawmade.health.dto;

import com.pawmade.health.constant.HealthCareType;
import com.pawmade.health.entity.HealthEventEntity;

import java.time.LocalDate;

public record HealthEventResponse(
        Long id,
        HealthCareType type,
        String label,
        LocalDate doneOn,
        LocalDate nextDueOn,
        String note
) {
    public static HealthEventResponse from(HealthEventEntity e) {
        return new HealthEventResponse(e.getId(), e.getType(), e.getLabel(), e.getDoneOn(), e.getNextDueOn(), e.getNote());
    }
}
