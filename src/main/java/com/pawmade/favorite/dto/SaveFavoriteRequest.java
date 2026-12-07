package com.pawmade.favorite.dto;

import com.pawmade.favorite.constant.FavoriteCategory;
import com.pawmade.favorite.constant.FavoriteSentiment;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Création / modification d'une entrée.
 *
 * @param photoIds photos déjà envoyées dans la galerie du living
 *                 (POST /api/living/{id}/photos), dans l'ordre d'affichage.
 *                 Absent = aucune photo.
 */
public record SaveFavoriteRequest(
        @NotNull FavoriteCategory category,
        @NotNull FavoriteSentiment sentiment,
        @NotBlank @Size(max = 100) String title,
        @Size(max = 1000) String note,
        @NotNull @PastOrPresent LocalDate notedOn,
        @Size(max = 10) List<@NotNull UUID> photoIds
) {
}
