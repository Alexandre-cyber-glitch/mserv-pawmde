package com.pawmade.favorite.dto;

import com.pawmade.favorite.constant.FavoriteCategory;
import com.pawmade.favorite.constant.FavoriteSentiment;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record FavoriteEntryResponse(
        Long id,
        Long livingId,
        FavoriteCategory category,
        FavoriteSentiment sentiment,
        String title,
        String note,
        LocalDate notedOn,
        List<EntryPhoto> photos
) {
    public record EntryPhoto(UUID id, String url) {
    }
}
