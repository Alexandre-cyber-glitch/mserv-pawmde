package com.pawmade.weight.dto;

import com.pawmade.weight.entity.WeightEntryEntity;

import java.math.BigDecimal;
import java.time.LocalDate;

public record WeightEntryResponse(
        Long id,
        BigDecimal weight,
        LocalDate measuredOn,
        String note
) {
    /** Mapping à la main : 4 champs, pas besoin de MapStruct ici. */
    public static WeightEntryResponse from(WeightEntryEntity entity) {
        return new WeightEntryResponse(entity.getId(), entity.getWeight(), entity.getMeasuredOn(), entity.getNote());
    }
}
