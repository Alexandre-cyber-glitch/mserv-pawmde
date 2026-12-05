package com.pawmade.watering.service;

import com.pawmade.living.entity.PlantEntity;
import com.pawmade.living.service.PlantFinder;
import com.pawmade.watering.dto.CreateWateringRequest;
import com.pawmade.watering.dto.GetWateringResponse;
import com.pawmade.watering.dto.WateringResponse;
import com.pawmade.watering.entity.WateringEntity;
import com.pawmade.watering.exception.WateringNotFoundException;
import com.pawmade.watering.repository.WateringRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class WateringService {

    private final PlantFinder plantFinder;
    private final WateringRepository wateringRepository;

    @Transactional(readOnly = true)
    public GetWateringResponse findAll(Long livingId) {
        var plant = plantFinder.findPlant(livingId);
        var entries = wateringRepository.findByPlantIdOrderByWateredOnDescIdDesc(plant.getId());
        var last = entries.isEmpty() ? null : entries.get(0).getWateredOn();
        return new GetWateringResponse(
                entries.stream().map(WateringResponse::from).toList(),
                plant.getWateringFrequencyDays(),
                last,
                nextDueOn(last, plant.getWateringFrequencyDays(), LocalDate.now()));
    }

    @Transactional
    public WateringResponse add(Long livingId, CreateWateringRequest request) {
        var plant = plantFinder.findPlant(livingId);
        return WateringResponse.from(
                wateringRepository.save(new WateringEntity(plant, request.wateredOn())));
    }

    @Transactional
    public void delete(Long livingId, Long wateringId) {
        var plant = plantFinder.findPlant(livingId);
        var watering = wateringRepository.findById(wateringId)
                .filter(w -> w.getPlant().getId().equals(plant.getId()))
                .orElseThrow(() -> new WateringNotFoundException(livingId, wateringId));
        wateringRepository.delete(watering);
    }

    /** Dernier arrosage d'une plante (null si jamais arrosée). */
    @Transactional(readOnly = true)
    public Optional<LocalDate> lastWateredOn(PlantEntity plant) {
        return wateringRepository.findFirstByPlantIdOrderByWateredOnDescIdDesc(plant.getId())
                .map(WateringEntity::getWateredOn);
    }

    /** Supprime tous les arrosages d'une plante (appelé quand elle est supprimée). */
    @Transactional
    public void deleteAllFor(Long plantId) {
        wateringRepository.deleteAllByPlantId(plantId);
    }

    /**
     * Prochain arrosage : dernier + fréquence. Jamais arrosée -> aujourd'hui
     * (pour démarrer le suivi). Pas de fréquence -> pas d'arrosage prévu.
     */
    public static LocalDate nextDueOn(LocalDate lastWateredOn, Integer frequencyDays, LocalDate today) {
        if (frequencyDays == null || frequencyDays < 1) return null;
        return lastWateredOn == null ? today : lastWateredOn.plusDays(frequencyDays);
    }
}
