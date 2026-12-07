package com.pawmade.favorite.dto;

import com.pawmade.favorite.constant.FavoriteCategory;

import java.time.LocalDate;
import java.util.List;

/**
 * Le journal d'un living, avec ce qu'on en déduit (calculé par FavoriteJournal).
 *
 * @param entries  toutes les entrées, plus récente d'abord
 * @param current  la préférée actuelle de chaque catégorie (ordre des catégories)
 * @param reigns   toutes les périodes "préférée", plus récente d'abord
 *                 (de quoi tracer l'évolution d'une catégorie)
 * @param dislikes ce qu'il déteste, sans doublon, plus récent d'abord
 */
public record GetFavoritesResponse(
        List<FavoriteEntryResponse> entries,
        List<Reign> current,
        List<Reign> reigns,
        List<Dislike> dislikes
) {
    /**
     * Une période pendant laquelle [title] était la préférée de [category].
     *
     * @param until   jour où une autre l'a remplacée ; null = c'est toujours elle
     * @param days    durée en jours (jusqu'à aujourd'hui si until est null)
     * @param entryId l'entrée la plus récente de cette période
     * @param photoUrl une photo de la période (la plus récente), ou null
     */
    public record Reign(FavoriteCategory category, String title, LocalDate since, LocalDate until,
                        long days, Long entryId, String photoUrl) {
    }

    /** @param since première fois qu'on l'a noté */
    public record Dislike(FavoriteCategory category, String title, LocalDate since, Long entryId) {
    }
}
