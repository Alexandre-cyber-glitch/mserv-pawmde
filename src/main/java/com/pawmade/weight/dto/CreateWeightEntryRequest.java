package com.pawmade.weight.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Mêmes règles que le poids d'un chien (UpdateDogRequest), mais obligatoire. */
public record CreateWeightEntryRequest(
        @NotNull @Positive @Digits(integer = 3, fraction = 2) BigDecimal weight,
        @NotNull @PastOrPresent LocalDate measuredOn,
        @Size(max = 200) String note
) {
}
