package com.pawmade.favorite.service;

import com.pawmade.favorite.constant.FavoriteCategory;
import com.pawmade.favorite.constant.FavoriteSentiment;
import com.pawmade.favorite.dto.FavoriteEntryResponse;
import com.pawmade.favorite.dto.FavoriteEntryResponse.EntryPhoto;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static com.pawmade.favorite.constant.FavoriteCategory.*;
import static com.pawmade.favorite.constant.FavoriteSentiment.DISLIKES;
import static com.pawmade.favorite.constant.FavoriteSentiment.LOVES;
import static org.assertj.core.api.Assertions.assertThat;

class FavoriteJournalTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 7);

    private static FavoriteEntryResponse entry(long id, FavoriteCategory c, FavoriteSentiment s, String title,
                                               String date, String... photoUrls) {
        var photos = java.util.Arrays.stream(photoUrls).map(u -> new EntryPhoto(UUID.randomUUID(), u)).toList();
        return new FavoriteEntryResponse(id, 1L, c, s, title, null, LocalDate.parse(date), photos);
    }

    @Test
    void emptyJournal() {
        var r = FavoriteJournal.compute(List.of(), TODAY);
        assertThat(r.entries()).isEmpty();
        assertThat(r.current()).isEmpty();
        assertThat(r.reigns()).isEmpty();
        assertThat(r.dislikes()).isEmpty();
    }

    @Test
    void aNewFavoriteEndsThePreviousOne() {
        var r = FavoriteJournal.compute(List.of(
                entry(2, TOY, LOVES, "Rope knot", "2026-09-20"),
                entry(1, TOY, LOVES, "Tennis ball", "2026-07-03"),
                entry(3, TOY, LOVES, "Squeaky duck", "2026-11-25")), TODAY);

        assertThat(r.current()).singleElement().satisfies(c -> {
            assertThat(c.title()).isEqualTo("Squeaky duck");
            assertThat(c.since()).isEqualTo(LocalDate.of(2026, 11, 25));
            assertThat(c.until()).isNull();
            assertThat(c.days()).isEqualTo(12);
        });
        assertThat(r.reigns()).extracting(GetTitle::of)
                .containsExactly("Squeaky duck", "Rope knot", "Tennis ball");
        var rope = r.reigns().get(1);
        assertThat(rope.since()).isEqualTo(LocalDate.of(2026, 9, 20));
        assertThat(rope.until()).isEqualTo(LocalDate.of(2026, 11, 25));
        assertThat(rope.days()).isEqualTo(66);
    }

    @Test
    void sameTitleAgainContinuesTheSameReign() {
        var r = FavoriteJournal.compute(List.of(
                entry(1, TOY, LOVES, "Squeaky duck", "2026-11-01"),
                entry(2, TOY, LOVES, "squeaky DUCK ", "2026-12-01", "/p/2")), TODAY);

        assertThat(r.reigns()).singleElement().satisfies(c -> {
            assertThat(c.since()).isEqualTo(LocalDate.of(2026, 11, 1));
            assertThat(c.entryId()).isEqualTo(2L);
            assertThat(c.photoUrl()).isEqualTo("/p/2");
            assertThat(c.days()).isEqualTo(36);
        });
    }

    @Test
    void oneCurrentFavoritePerCategoryInCategoryOrder() {
        var r = FavoriteJournal.compute(List.of(
                entry(1, PLACE, LOVES, "The beach", "2026-11-02"),
                entry(2, TOY, LOVES, "Squeaky duck", "2026-11-25"),
                entry(3, TREAT, LOVES, "Cheese", "2026-09-01")), TODAY);

        assertThat(r.current()).extracting(c -> c.category())
                .containsExactly(TOY, TREAT, PLACE);
    }

    @Test
    void dislikesDoNotEndAFavoriteAndAreListedOnce() {
        var r = FavoriteJournal.compute(List.of(
                entry(1, FOOD, LOVES, "Chicken", "2026-10-01"),
                entry(2, FOOD, DISLIKES, "Carrots", "2026-10-05"),
                entry(3, OTHER, DISLIKES, "Vacuum", "2026-11-10"),
                entry(4, OTHER, DISLIKES, "vacuum", "2026-12-01")), TODAY);

        assertThat(r.current()).singleElement().extracting(GetTitle::of).isEqualTo("Chicken");
        assertThat(r.dislikes()).extracting(d -> d.title()).containsExactly("Vacuum", "Carrots");
        assertThat(r.dislikes().get(0).since()).isEqualTo(LocalDate.of(2026, 11, 10));
    }

    @Test
    void entriesAreNewestFirstWithSameDayByIdDesc() {
        var r = FavoriteJournal.compute(List.of(
                entry(1, TOY, LOVES, "A", "2026-12-01"),
                entry(3, TOY, LOVES, "C", "2026-11-01"),
                entry(2, TREAT, LOVES, "B", "2026-12-01")), TODAY);

        assertThat(r.entries()).extracting(e -> e.id()).containsExactly(2L, 1L, 3L);
    }

    private static final class GetTitle {
        static String of(com.pawmade.favorite.dto.GetFavoritesResponse.Reign r) {
            return r.title();
        }
    }
}
