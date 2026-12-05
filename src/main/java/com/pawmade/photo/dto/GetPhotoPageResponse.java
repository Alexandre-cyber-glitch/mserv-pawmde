package com.pawmade.photo.dto;

import java.util.List;

/**
 * Une page de la recherche "All photos".
 * page commence à 0 ; il reste des photos tant que page + 1 < totalPages.
 */
public record GetPhotoPageResponse(
        List<GalleryPhotoResponse> photos,
        int page,
        int totalPages,
        long totalElements
) {
}
