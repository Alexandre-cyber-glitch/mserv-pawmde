package com.pawmade.weight.service;

import com.pawmade.living.entity.DogEntity;
import com.pawmade.living.service.AnimalFinder;
import com.pawmade.weight.dto.CreateWeightEntryRequest;
import com.pawmade.weight.entity.WeightEntryEntity;
import com.pawmade.weight.exception.WeightEntryNotFoundException;
import com.pawmade.weight.repository.WeightEntryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static com.pawmade.TestLivings.dog;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WeightServiceTest {

    @Mock
    AnimalFinder animalFinder;
    @Mock
    WeightEntryRepository weightEntryRepository;
    @InjectMocks
    WeightService service;

    private static WeightEntryEntity entry(long id, DogEntity dog, String kg, LocalDate on) {
        var e = new WeightEntryEntity(dog, new BigDecimal(kg), on, null);
        e.setId(id);
        return e;
    }

    @Test
    void addTrimsTheNoteAndUpdatesTheCardWeight() {
        var rex = dog(1);
        when(animalFinder.findAnimal(1L)).thenReturn(rex);
        when(weightEntryRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        var latest = entry(7, rex, "13.20", LocalDate.now());
        when(weightEntryRepository.findFirstByAnimalIdOrderByMeasuredOnDescIdDesc(1L))
                .thenReturn(Optional.of(latest));

        var response = service.add(1L,
                new CreateWeightEntryRequest(new BigDecimal("13.20"), LocalDate.now(), "  after walk "));

        assertThat(response.note()).isEqualTo("after walk");
        assertThat(rex.getWeight()).isEqualByComparingTo("13.20");
    }

    @Test
    void blankNoteBecomesNull() {
        var rex = dog(1);
        when(animalFinder.findAnimal(1L)).thenReturn(rex);
        when(weightEntryRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        var response = service.add(1L,
                new CreateWeightEntryRequest(new BigDecimal("12"), LocalDate.now(), "   "));

        assertThat(response.note()).isNull();
    }

    @Test
    void deleteRestoresTheCardWeightFromTheLatestEntry() {
        var rex = dog(1);
        when(animalFinder.findAnimal(1L)).thenReturn(rex);
        var removed = entry(8, rex, "15.00", LocalDate.now());
        when(weightEntryRepository.findById(8L)).thenReturn(Optional.of(removed));
        when(weightEntryRepository.findFirstByAnimalIdOrderByMeasuredOnDescIdDesc(1L))
                .thenReturn(Optional.of(entry(7, rex, "11.80", LocalDate.now().minusDays(3))));

        service.delete(1L, 8L);

        verify(weightEntryRepository).delete(removed);
        assertThat(rex.getWeight()).isEqualByComparingTo("11.80");
    }

    @Test
    void cannotDeleteAnotherAnimalsEntry() {
        when(animalFinder.findAnimal(1L)).thenReturn(dog(1));
        when(weightEntryRepository.findById(8L))
                .thenReturn(Optional.of(entry(8, dog(2), "15.00", LocalDate.now())));

        assertThatThrownBy(() -> service.delete(1L, 8L)).isInstanceOf(WeightEntryNotFoundException.class);
        verify(weightEntryRepository, never()).delete(any());
    }

    @Test
    void profileChangeIsRecordedAsTodaysEntry() {
        var rex = dog(1); // 12.50
        service.recordProfileChange(rex, new BigDecimal("12.00"));
        verify(weightEntryRepository).save(argThat(e ->
                e.getMeasuredOn().equals(LocalDate.now()) && e.getWeight().compareTo(new BigDecimal("12.50")) == 0));
    }

    @Test
    void sameWeightOrNoWeightRecordsNothing() {
        var rex = dog(1);
        service.recordProfileChange(rex, new BigDecimal("12.500"));
        rex.setWeight(null);
        service.recordProfileChange(rex, new BigDecimal("12.50"));
        verifyNoInteractions(weightEntryRepository);
    }
}
