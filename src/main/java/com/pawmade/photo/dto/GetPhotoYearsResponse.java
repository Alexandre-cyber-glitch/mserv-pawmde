package com.pawmade.photo.dto;

import java.util.List;

/** Années qui ont au moins une photo (filtre "All photos"), récentes d'abord. */
public record GetPhotoYearsResponse(
        List<Integer> years
) {
}
