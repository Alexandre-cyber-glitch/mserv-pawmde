package com.pawmade.living.service;

import com.pawmade.living.entity.AnimalEntity;
import com.pawmade.living.exception.LivingNotFoundException;
import com.pawmade.living.exception.NotAnAnimalException;
import com.pawmade.living.repository.LivingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Retrouve un animal par l'id de son living, pour les fonctions réservées
 * aux animaux (poids, santé…) : 404 s'il n'existe pas, 400 si c'est une plante.
 */
@Component
@RequiredArgsConstructor
public class AnimalFinder {

    private final LivingRepository livingRepository;

    public AnimalEntity findAnimal(Long livingId) {
        var living = livingRepository.findById(livingId)
                .orElseThrow(() -> new LivingNotFoundException(livingId));
        if (living instanceof AnimalEntity animal) return animal;
        throw new NotAnAnimalException(livingId, living.getType());
    }
}
