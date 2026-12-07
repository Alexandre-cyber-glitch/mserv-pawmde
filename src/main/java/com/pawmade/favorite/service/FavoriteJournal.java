package com.pawmade.favorite.service;

import com.pawmade.favorite.constant.FavoriteCategory;
import com.pawmade.favorite.constant.FavoriteSentiment;
import com.pawmade.favorite.dto.FavoriteEntryResponse;
import com.pawmade.favorite.dto.GetFavoritesResponse;
import com.pawmade.favorite.dto.GetFavoritesResponse.Dislike;
import com.pawmade.favorite.dto.GetFavoritesResponse.Reign;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * Lit le journal et en déduit les préférées (fonction pure, sans base :
 * testée directement).
 *
 * Règle : dans une catégorie, chaque entrée LOVES dit "à partir de ce jour,
 * sa préférée c'est X". X le reste jusqu'à la prochaine entrée LOVES de la
 * même catégorie avec un autre titre. Deux entrées de suite avec le même
 * titre (sans tenir compte des majuscules) = la même période qui continue.
 */
public final class FavoriteJournal {

    private FavoriteJournal() {
    }

    private static final Comparator<FavoriteEntryResponse> OLDEST_FIRST =
            Comparator.comparing(FavoriteEntryResponse::notedOn).thenComparing(FavoriteEntryResponse::id);

    /** @param entries le journal d'un living, dans n'importe quel ordre */
    public static GetFavoritesResponse compute(List<FavoriteEntryResponse> entries, LocalDate today) {
        var newestFirst = entries.stream().sorted(OLDEST_FIRST.reversed()).toList();

        var reigns = new ArrayList<Reign>();
        var current = new ArrayList<Reign>();
        for (var category : FavoriteCategory.values()) {
            var categoryReigns = reignsOf(entries, category, today);
            reigns.addAll(categoryReigns);
            categoryReigns.stream().filter(r -> r.until() == null).findFirst().ifPresent(current::add);
        }
        reigns.sort(Comparator.comparing(Reign::since).reversed()
                .thenComparing(r -> r.category().ordinal()));

        return new GetFavoritesResponse(newestFirst, current, reigns, dislikes(entries));
    }

    private static List<Reign> reignsOf(List<FavoriteEntryResponse> entries, FavoriteCategory category,
                                        LocalDate today) {
        var loves = entries.stream()
                .filter(e -> e.category() == category && e.sentiment() == FavoriteSentiment.LOVES)
                .sorted(OLDEST_FIRST)
                .toList();

        // Périodes en cours de construction : [titre, début, dernière entrée, photo].
        var result = new ArrayList<Reign>();
        FavoriteEntryResponse start = null;
        FavoriteEntryResponse last = null;
        String photo = null;
        for (var entry : loves) {
            if (start != null && sameTitle(start.title(), entry.title())) {
                last = entry;
                photo = firstPhoto(entry, photo);
                continue;
            }
            if (start != null) result.add(reign(start, last, photo, entry.notedOn(), today));
            start = entry;
            last = entry;
            photo = firstPhoto(entry, null);
        }
        if (start != null) result.add(reign(start, last, photo, null, today));
        return result;
    }

    private static Reign reign(FavoriteEntryResponse start, FavoriteEntryResponse last, String photo,
                               LocalDate until, LocalDate today) {
        var end = until == null ? today : until;
        var days = Math.max(0, ChronoUnit.DAYS.between(start.notedOn(), end));
        return new Reign(start.category(), last.title(), start.notedOn(), until, days, last.id(), photo);
    }

    /** La photo de l'entrée la plus récente qui en a une. */
    private static String firstPhoto(FavoriteEntryResponse entry, String previous) {
        return entry.photos() == null || entry.photos().isEmpty() ? previous : entry.photos().get(0).url();
    }

    /** Ce qu'il déteste, une seule fois chacun (première date notée), plus récent d'abord. */
    private static List<Dislike> dislikes(List<FavoriteEntryResponse> entries) {
        var byKey = new LinkedHashMap<String, Dislike>();
        entries.stream()
                .filter(e -> e.sentiment() == FavoriteSentiment.DISLIKES)
                .sorted(OLDEST_FIRST)
                .forEach(e -> byKey.putIfAbsent(e.category() + "|" + normalize(e.title()),
                        new Dislike(e.category(), e.title(), e.notedOn(), e.id())));
        var result = new ArrayList<>(byKey.values());
        result.sort(Comparator.comparing(Dislike::since).reversed());
        return result;
    }

    private static boolean sameTitle(String a, String b) {
        return normalize(a).equals(normalize(b));
    }

    private static String normalize(String title) {
        return title.trim().toLowerCase(Locale.ROOT);
    }
}
