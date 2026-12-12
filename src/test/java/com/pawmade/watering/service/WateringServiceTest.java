package com.pawmade.watering.service;

import com.pawmade.living.entity.PlantEntity;
import com.pawmade.living.service.PlantFinder;
import com.pawmade.watering.dto.CreateWateringRequest;
import com.pawmade.watering.entity.WateringEntity;
import com.pawmade.watering.exception.WateringNotFoundException;
import com.pawmade.watering.repository.WateringRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static com.pawmade.TestLivings.plant;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WateringServiceTest {

    @Mock
    PlantFinder plantFinder;
    @Mock
    WateringRepository wateringRepository;
    @InjectMocks
    WateringService service;

    PlantEntity albert;

    @BeforeEach
    void setUp() {
        albert = plant(2);
        when(plantFinder.findPlant(2L)).thenReturn(albert);
    }

    private WateringEntity watering(long id, PlantEntity plant, LocalDate on) {
        var w = new WateringEntity(plant, on);
        w.setId(id);
        return w;
    }

    @Test
    void historyGivesLastWateringAndNextDueDate() {
        var last = LocalDate.now().minusDays(2);
        when(wateringRepository.findByPlantIdOrderByWateredOnDescIdDesc(2L)).thenReturn(List.of(
                watering(5, albert, last), watering(4, albert, last.minusDays(7))));

        var response = service.findAll(2L);

        assertThat(response.entries()).extracting(e -> e.id()).containsExactly(5L, 4L);
        assertThat(response.frequencyDays()).isEqualTo(7);
        assertThat(response.lastWateredOn()).isEqualTo(last);
        assertThat(response.nextDueOn()).isEqualTo(last.plusDays(7));
    }

    @Test
    void neverWateredIsDueToday() {
        when(wateringRepository.findByPlantIdOrderByWateredOnDescIdDesc(2L)).thenReturn(List.of());

        var response = service.findAll(2L);

        assertThat(response.lastWateredOn()).isNull();
        assertThat(response.nextDueOn()).isEqualTo(LocalDate.now());
    }

    @Test
    void addSavesForThePlant() {
        var day = LocalDate.of(2026, 12, 1);
        when(wateringRepository.save(any())).thenAnswer(i -> {
            WateringEntity w = i.getArgument(0);
            w.setId(10L);
            return w;
        });

        var response = service.add(2L, new CreateWateringRequest(day));

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.wateredOn()).isEqualTo(day);
        verify(wateringRepository).save(argThat(w -> w.getPlant() == albert));
    }

    @Test
    void deleteOwnWatering() {
        var w = watering(5, albert, LocalDate.now());
        when(wateringRepository.findById(5L)).thenReturn(Optional.of(w));

        service.delete(2L, 5L);

        verify(wateringRepository).delete(w);
    }

    @Test
    void cannotDeleteAnotherPlantsWatering() {
        when(wateringRepository.findById(5L))
                .thenReturn(Optional.of(watering(5, plant(3), LocalDate.now())));

        assertThatThrownBy(() -> service.delete(2L, 5L)).isInstanceOf(WateringNotFoundException.class);
        verify(wateringRepository, never()).delete(any());
    }
}
