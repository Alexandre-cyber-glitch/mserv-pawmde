package com.pawmade.photo.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/** Une photo dans une galerie (celle d'un animal ou "All"). */
public record GalleryPhotoResponse(
        UUID id,
        String url,
        LocalDateTime takenAt,
        Integer width,
        Integer height,
        Long livingId,
        String livingName
) {
}
