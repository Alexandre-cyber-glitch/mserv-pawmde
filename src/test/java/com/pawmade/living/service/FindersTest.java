package com.pawmade.living.service;

import com.pawmade.living.exception.LivingNotFoundException;
import com.pawmade.living.exception.NotAPlantException;
import com.pawmade.living.exception.NotAnAnimalException;
import com.pawmade.living.repository.LivingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static com.pawmade.TestLivings.dog;
import static com.pawmade.TestLivings.plant;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FindersTest {

    @Mock
    LivingRepository livingRepository;

    @Test
    void animalFinderReturnsTheDog() {
        var rex = dog(1);
        when(livingRepository.findById(1L)).thenReturn(Optional.of(rex));
        assertThat(new AnimalFinder(livingRepository).findAnimal(1L)).isSameAs(rex);
    }

    @Test
    void animalFinderRejectsAPlant() {
        when(livingRepository.findById(2L)).thenReturn(Optional.of(plant(2)));
        assertThatThrownBy(() -> new AnimalFinder(livingRepository).findAnimal(2L))
                .isInstanceOf(NotAnAnimalException.class);
    }

    @Test
    void plantFinderReturnsThePlant() {
        var albert = plant(2);
        when(livingRepository.findById(2L)).thenReturn(Optional.of(albert));
        assertThat(new PlantFinder(livingRepository).findPlant(2L)).isSameAs(albert);
    }

    @Test
    void plantFinderRejectsADog() {
        when(livingRepository.findById(1L)).thenReturn(Optional.of(dog(1)));
        assertThatThrownBy(() -> new PlantFinder(livingRepository).findPlant(1L))
                .isInstanceOf(NotAPlantException.class);
    }

    @Test
    void unknownLivingIs404() {
        when(livingRepository.findById(9L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> new AnimalFinder(livingRepository).findAnimal(9L))
                .isInstanceOf(LivingNotFoundException.class);
        assertThatThrownBy(() -> new PlantFinder(livingRepository).findPlant(9L))
                .isInstanceOf(LivingNotFoundException.class);
    }
}
