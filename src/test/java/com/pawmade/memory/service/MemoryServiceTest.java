package com.pawmade.memory.service;

import com.pawmade.favorite.constant.FavoriteCategory;
import com.pawmade.favorite.constant.FavoriteSentiment;
import com.pawmade.favorite.entity.FavoriteEntryEntity;
import com.pawmade.favorite.repository.FavoriteEntryRepository;
import com.pawmade.living.entity.LivingEntity;
import com.pawmade.memory.dto.GetMemoriesResponse.MemoryLiving;
import com.pawmade.photo.builder.PhotoUrlBuilder;
import com.pawmade.photo.entity.PhotoEntity;
import com.pawmade.photo.repository.PhotoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static com.pawmade.TestLivings.dog;
import static com.pawmade.TestLivings.photo;
import static com.pawmade.TestLivings.plant;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MemoryServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 13);

    @Mock
    private PhotoRepository photoRepository;
    @Mock
    private FavoriteEntryRepository favoriteEntryRepository;
    @Spy
    private PhotoUrlBuilder photoUrlBuilder;
    @InjectMocks
    private MemoryService service;

    private static PhotoEntity photoOn(LivingEntity owner, LocalDateTime takenAt) {
        var p = photo(owner);
        p.setTakenAt(takenAt);
        return p;
    }

    private static FavoriteEntryEntity entry(long id, LivingEntity owner, LocalDate notedOn, PhotoEntity... photos) {
        var e = new FavoriteEntryEntity();
        e.setId(id);
        e.setLiving(owner);
        e.setCategory(FavoriteCategory.TOY);
        e.setSentiment(FavoriteSentiment.LOVES);
        e.setTitle("Squeaky duck");
        e.setNotedOn(notedOn);
        e.getPhotos().addAll(List.of(photos));
        return e;
    }

    @Test
    void find_cherche_le_jour_dans_les_annees_precedentes() {
        when(photoRepository.findOnDay(12, List.of(13), 2026)).thenReturn(List.of());
        when(favoriteEntryRepository.findOnDay(12, List.of(13), 2026)).thenReturn(List.of());

        var result = service.find(TODAY);

        assertThat(result.date()).isEqualTo(TODAY);
        assertThat(result.years()).isEmpty();
    }

    @Test
    void regroupe_par_annee_recente_d_abord_puis_par_living() {
        var rex = dog(1);
        var albert = plant(2);
        var older = photoOn(rex, LocalDateTime.of(2023, 12, 13, 9, 0));
        var morning = photoOn(rex, LocalDateTime.of(2025, 12, 13, 8, 0));
        var evening = photoOn(rex, LocalDateTime.of(2025, 12, 13, 19, 0));
        var plantPhoto = photoOn(albert, LocalDateTime.of(2025, 12, 13, 12, 0));

        var result = service.group(TODAY,
                List.of(evening, older, plantPhoto, morning),
                List.of(entry(7, rex, LocalDate.of(2025, 12, 13))));

        assertThat(result.years()).extracting(y -> y.year()).containsExactly(2025, 2023);
        assertThat(result.years().get(0).yearsAgo()).isEqualTo(1);
        assertThat(result.years().get(1).yearsAgo()).isEqualTo(3);

        var lastYear = result.years().get(0).livings();
        assertThat(lastYear).extracting(MemoryLiving::livingName).containsExactly("Albert", "Rex");
        var rexLastYear = lastYear.get(1);
        // Photos du jour dans l'ordre de prise de vue ; la première sert de couverture.
        assertThat(rexLastYear.photos()).extracting(p -> p.id()).containsExactly(morning.getId(), evening.getId());
        assertThat(rexLastYear.coverUrl()).isEqualTo("/api/photos/" + morning.getId() + "/content");
        assertThat(rexLastYear.entries()).singleElement()
                .satisfies(e -> assertThat(e.title()).isEqualTo("Squeaky duck"));
    }

    @Test
    void sans_photo_du_jour_la_couverture_vient_du_journal_puis_de_l_avatar() {
        var rex = dog(1);
        var albert = plant(2);
        var avatar = photo(albert);
        albert.setAvatarPhoto(avatar);
        var linked = photo(rex);

        var result = service.group(TODAY, List.of(), List.of(
                entry(1, rex, LocalDate.of(2025, 12, 13), linked),
                entry(2, albert, LocalDate.of(2025, 12, 13))));

        var livings = result.years().get(0).livings();
        assertThat(livings.get(0).coverUrl()).isEqualTo("/api/photos/" + avatar.getId() + "/content");
        assertThat(livings.get(1).coverUrl()).isEqualTo("/api/photos/" + linked.getId() + "/content");
        assertThat(livings.get(1).entries().get(0).photoUrls())
                .containsExactly("/api/photos/" + linked.getId() + "/content");
    }

    @Test
    void ignore_ce_qui_ne_tombe_pas_le_bon_jour() {
        var rex = dog(1);
        var result = service.group(TODAY,
                List.of(photoOn(rex, LocalDateTime.of(2026, 12, 13, 8, 0)),   // cette année
                        photoOn(rex, LocalDateTime.of(2025, 12, 12, 8, 0)),   // la veille
                        photoOn(rex, null)),
                List.of(entry(1, rex, LocalDate.of(2025, 11, 13))));

        assertThat(result.years()).isEmpty();
    }
}
