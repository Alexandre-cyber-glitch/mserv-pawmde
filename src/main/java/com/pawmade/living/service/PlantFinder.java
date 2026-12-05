package com.pawmade.living.service;

import com.pawmade.living.entity.PlantEntity;
import com.pawmade.living.exception.LivingNotFoundException;
import com.pawmade.living.exception.NotAPlantException;
import com.pawmade.living.repository.LivingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Retrouve une plante par l'id de son living (arrosage…) :
 * 404 si elle n'existe pas, 400 si c'est un animal. Pendant de AnimalFinder.
 */
@Component
@RequiredArgsConstructor
public class PlantFinder {

    private final LivingRepository livingRepository;

    public PlantEntity findPlant(Long livingId) {
        var living = livingRepository.findById(livingId)
                .orElseThrow(() -> new LivingNotFoundException(livingId));
        if (living instanceof PlantEntity plant) return plant;
        throw new NotAPlantException(livingId, living.getType());
    }
}
