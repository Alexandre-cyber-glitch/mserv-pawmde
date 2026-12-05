package com.pawmade.photo.dto;

import java.util.List;

/** Galerie d'un animal : de la photo la plus récente à la plus ancienne. */
public record GetGalleryResponse(
        List<GalleryPhotoResponse> photos
) {
}
