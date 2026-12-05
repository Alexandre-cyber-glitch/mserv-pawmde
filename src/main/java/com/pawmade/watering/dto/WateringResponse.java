package com.pawmade.watering.dto;

import com.pawmade.watering.entity.WateringEntity;

import java.time.LocalDate;

public record WateringResponse(
        Long id,
        LocalDate wateredOn
) {
    public static WateringResponse from(WateringEntity e) {
        return new WateringResponse(e.getId(), e.getWateredOn());
    }
}
