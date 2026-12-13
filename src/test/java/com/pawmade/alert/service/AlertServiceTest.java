package com.pawmade.alert.service;

import com.pawmade.alert.constant.AlertAction;
import com.pawmade.alert.constant.AlertStatus;
import com.pawmade.alert.constant.AlertType;
import com.pawmade.alert.dto.AlertResponse;
import com.pawmade.health.constant.HealthCareType;
import com.pawmade.health.entity.HealthEventEntity;
import com.pawmade.living.entity.AnimalEntity;
import com.pawmade.living.entity.DogEntity;
import com.pawmade.living.entity.PlantEntity;
import com.pawmade.photo.builder.PhotoUrlBuilder;
import com.pawmade.favorite.constant.FavoriteCategory;
import com.pawmade.favorite.constant.FavoriteSentiment;
import com.pawmade.memory.dto.GetMemoriesResponse.MemoryEntry;
import com.pawmade.memory.dto.GetMemoriesResponse.MemoryLiving;
import com.pawmade.memory.dto.GetMemoriesResponse.MemoryPhoto;
import com.pawmade.memory.dto.GetMemoriesResponse.MemoryYear;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Calcul des alertes avec des données en mémoire (pas de Spring, pas de base). */
class AlertServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 5);

    private final AlertService service = new AlertService(null, null, null, new PhotoUrlBuilder(), null);

    private static DogEntity dog(long id, String name, LocalDate birthDate) {
        var dog = new DogEntity();
        dog.setId(id);
        dog.setName(name);
        dog.setBirthDate(birthDate);
        return dog;
    }

    private static PlantEntity plant(long id, String name, Integer frequency) {
        var plant = new PlantEntity();
        plant.setId(id);
        plant.setName(name);
        plant.setWateringFrequencyDays(frequency);
        return plant;
    }

    private static HealthEventEntity care(long id, HealthCareType type, String label, LocalDate doneOn, LocalDate next) {
        var e = new HealthEventEntity(null);
        e.setId(id);
        e.setType(type);
        e.setLabel(label);
        e.setDoneOn(doneOn);
        e.setNextDueOn(next);
        return e;
    }

    @Test
    void sante_arrosage_anniversaire_tries_avec_compteurs() {
        var rex = dog(1, "Rex", LocalDate.of(2020, 12, 12)); // anniversaire dans 7 j
        var albert = plant(2, "Albert", 7);
        Map<Long, List<HealthEventEntity>> health = Map.of(1L, List.of(
                care(10, HealthCareType.DEWORMING, null, TODAY.minusMonths(3), TODAY.minusDays(2)),
                care(11, HealthCareType.VACCINE, "Rabies", TODAY.minusMonths(11), TODAY.plusDays(20))));

        var result = service.build(
                List.of(rex, albert),
                (AnimalEntity a) -> health.getOrDefault(a.getId(), List.of()),
                p -> TODAY.minusDays(7), // arrosée il y a 7 j, tous les 7 j -> aujourd'hui
                List.of(),
                TODAY, 30);

        assertThat(result.alerts()).extracting(AlertResponse::key).containsExactly(
                "HEALTH:10", "WATERING:2", "BIRTHDAY:1:2026", "HEALTH:11");
        var deworming = result.alerts().get(0);
        assertThat(deworming.status()).isEqualTo(AlertStatus.OVERDUE);
        assertThat(deworming.title()).isEqualTo("Deworming");
        assertThat(deworming.action()).isEqualTo(AlertAction.RENEW_CARE);
        assertThat(result.alerts().get(3).title()).isEqualTo("Vaccine · Rabies");
        assertThat(result.alerts().get(2).detail()).isEqualTo("Turns 6");

        assertThat(result.overdue()).isEqualTo(1);
        assertThat(result.today()).isEqualTo(1);
        assertThat(result.soon()).isEqualTo(1); // l'anniversaire
    }

    @Test
    void horizon_les_alertes_trop_lointaines_sont_cachees() {
        var rex = dog(1, "Rex", null);
        var result = service.build(
                List.of(rex),
                a -> List.of(care(10, HealthCareType.VACCINE, null, TODAY, TODAY.plusDays(100))),
                p -> null,
                List.of(),
                TODAY, 30);
        assertThat(result.alerts()).isEmpty();
    }

    @Test
    void plante_jamais_arrosee_a_arroser_aujourd_hui() {
        var result = service.build(List.of(plant(2, "Albert", 5)), a -> List.of(), p -> null, List.of(), TODAY, 30);

        var alert = result.alerts().get(0);
        assertThat(alert.type()).isEqualTo(AlertType.WATERING);
        assertThat(alert.dueOn()).isEqualTo(TODAY);
        assertThat(alert.detail()).isEqualTo("Not tracked yet");
    }

    @Test
    void plante_sans_frequence_pas_d_alerte() {
        var result = service.build(List.of(plant(2, "Albert", null)), a -> List.of(), p -> null, List.of(), TODAY, 30);
        assertThat(result.alerts()).isEmpty();
    }

    @Test
    void souvenirs_une_alerte_par_living_et_par_annee_hors_compteurs_urgents() {
        var memories = List.of(
                new MemoryYear(2025, 1, List.of(
                        new MemoryLiving(1L, "Rex", "/api/photos/a/content",
                                List.of(new MemoryPhoto(UUID.randomUUID(), "/api/photos/a/content", null),
                                        new MemoryPhoto(UUID.randomUUID(), "/api/photos/b/content", null)),
                                List.of()))),
                new MemoryYear(2023, 3, List.of(
                        new MemoryLiving(1L, "Rex", null, List.of(),
                                List.of(new MemoryEntry(5L, FavoriteCategory.TOY, FavoriteSentiment.LOVES,
                                        "Duck", null, LocalDate.of(2023, 12, 5), List.of()))))));

        var result = service.build(List.of(), a -> List.of(), p -> null, memories, TODAY, 30);

        assertThat(result.alerts()).extracting(AlertResponse::key)
                .containsExactly("MEMORY:1:2025", "MEMORY:1:2023");
        var last = result.alerts().get(0);
        assertThat(last.type()).isEqualTo(AlertType.MEMORY);
        assertThat(last.action()).isEqualTo(AlertAction.OPEN_MEMORIES);
        assertThat(last.dueOn()).isEqualTo(TODAY);
        assertThat(last.title()).isEqualTo("1 year ago today");
        assertThat(last.detail()).isEqualTo("2 photos");
        assertThat(last.avatarUrl()).isEqualTo("/api/photos/a/content");
        assertThat(result.alerts().get(1).title()).isEqualTo("3 years ago today");
        assertThat(result.alerts().get(1).detail()).isEqualTo("1 journal entry");

        // Un souvenir n'est pas urgent : la cloche ne passe pas au rouge.
        assertThat(result.today()).isZero();
        assertThat(result.memories()).isEqualTo(2);
    }
}
