package com.pawmade.weight.dto;

import java.util.List;

/** Pesées triées du plus ancien au plus récent. */
public record GetWeightHistoryResponse(
        List<WeightEntryResponse> entries
) {
}
