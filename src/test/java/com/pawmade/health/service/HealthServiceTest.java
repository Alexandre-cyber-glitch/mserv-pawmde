package com.pawmade.health.service;

import com.pawmade.health.constant.HealthCareType;
import com.pawmade.health.dto.SaveHealthEventRequest;
import com.pawmade.health.entity.HealthEventEntity;
import com.pawmade.health.exception.HealthEventNotFoundException;
import com.pawmade.health.exception.InvalidHealthEventException;
import com.pawmade.health.repository.HealthEventRepository;
import com.pawmade.living.service.AnimalFinder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static com.pawmade.TestLivings.dog;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HealthServiceTest {

    @Mock
    AnimalFinder animalFinder;
    @Mock
    HealthEventRepository healthEventRepository;
    @InjectMocks
    HealthService service;

    private static final LocalDate DONE = LocalDate.of(2026, 12, 1);

    private static SaveHealthEventRequest vaccine(LocalDate nextDueOn) {
        return new SaveHealthEventRequest(HealthCareType.VACCINE, "  Rabies ", DONE, nextDueOn, "   ");
    }

    @Test
    void addCleansTextFields() {
        when(animalFinder.findAnimal(1L)).thenReturn(dog(1));
        when(healthEventRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        var response = service.add(1L, vaccine(DONE.plusYears(1)));

        assertThat(response.label()).isEqualTo("Rabies");
        assertThat(response.note()).isNull();
        assertThat(response.nextDueOn()).isEqualTo(DONE.plusYears(1));
    }

    @Test
    void reminderMustBeAfterTheCare() {
        when(animalFinder.findAnimal(1L)).thenReturn(dog(1));

        assertThatThrownBy(() -> service.add(1L, vaccine(DONE)))
                .isInstanceOf(InvalidHealthEventException.class);
        verify(healthEventRepository, never()).save(any());
    }

    @Test
    void historyAndUpcomingReminders() {
        var rex = dog(1);
        when(animalFinder.findAnimal(1L)).thenReturn(rex);
        var event = new HealthEventEntity(rex);
        event.setId(3L);
        event.setType(HealthCareType.DEWORMING);
        event.setDoneOn(DONE);
        event.setNextDueOn(DONE.plusMonths(3));
        when(healthEventRepository.findByAnimalIdOrderByDoneOnDescIdDesc(1L)).thenReturn(List.of(event));

        var response = service.findAll(1L);

        assertThat(response.history()).singleElement().extracting(h -> h.id()).isEqualTo(3L);
        assertThat(response.upcoming()).singleElement().extracting(u -> u.dueOn()).isEqualTo(DONE.plusMonths(3));
    }

    @Test
    void cannotUpdateAnotherAnimalsCare() {
        when(animalFinder.findAnimal(1L)).thenReturn(dog(1));
        var other = new HealthEventEntity(dog(2));
        other.setId(3L);
        when(healthEventRepository.findById(3L)).thenReturn(Optional.of(other));

        assertThatThrownBy(() -> service.update(1L, 3L, vaccine(null)))
                .isInstanceOf(HealthEventNotFoundException.class);
    }

    @Test
    void deleteOwnCare() {
        var rex = dog(1);
        when(animalFinder.findAnimal(1L)).thenReturn(rex);
        var event = new HealthEventEntity(rex);
        event.setId(3L);
        when(healthEventRepository.findById(3L)).thenReturn(Optional.of(event));

        service.delete(1L, 3L);

        verify(healthEventRepository).delete(event);
    }
}
