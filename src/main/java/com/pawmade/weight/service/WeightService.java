package com.pawmade.weight.service;

import com.pawmade.living.entity.AnimalEntity;
import com.pawmade.living.exception.LivingNotFoundException;
import com.pawmade.living.repository.LivingRepository;
import com.pawmade.weight.dto.CreateWeightEntryRequest;
import com.pawmade.weight.dto.GetWeightHistoryResponse;
import com.pawmade.weight.dto.WeightEntryResponse;
import com.pawmade.weight.entity.WeightEntryEntity;
import com.pawmade.weight.exception.NotAnAnimalException;
import com.pawmade.weight.exception.WeightEntryNotFoundException;
import com.pawmade.weight.repository.WeightEntryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class WeightService {

    private final LivingRepository livingRepository;
    private final WeightEntryRepository weightEntryRepository;

    @Transactional(readOnly = true)
    public GetWeightHistoryResponse findAll(Long livingId) {
        var animal = findAnimal(livingId);
        var entries = weightEntryRepository.findByAnimalIdOrderByMeasuredOnAscIdAsc(animal.getId())
                .stream()
                .map(WeightEntryResponse::from)
                .toList();
        return new GetWeightHistoryResponse(entries);
    }

    @Transactional
    public WeightEntryResponse add(Long livingId, CreateWeightEntryRequest request) {
        var animal = findAnimal(livingId);
        var note = request.note() == null || request.note().isBlank() ? null : request.note().trim();
        var saved = weightEntryRepository.save(
                new WeightEntryEntity(animal, request.weight(), request.measuredOn(), note));
        syncCurrentWeight(animal);
        return WeightEntryResponse.from(saved);
    }

    @Transactional
    public void delete(Long livingId, Long entryId) {
        var animal = findAnimal(livingId);
        // On vérifie que la pesée appartient bien à CET animal
        // (sinon on pourrait supprimer celle d'un autre en changeant l'URL).
        var entry = weightEntryRepository.findById(entryId)
                .filter(e -> e.getAnimal().getId().equals(animal.getId()))
                .orElseThrow(() -> new WeightEntryNotFoundException(livingId, entryId));
        weightEntryRepository.delete(entry);
        weightEntryRepository.flush();
        syncCurrentWeight(animal);
    }

    /**
     * Appelé quand le poids est modifié depuis la fiche (PUT /api/living/{id}) :
     * le changement est aussi enregistré comme une pesée du jour,
     * pour que le graphique reste cohérent avec la carte.
     */
    @Transactional
    public void recordProfileChange(AnimalEntity animal, BigDecimal previousWeight) {
        var weight = animal.getWeight();
        if (weight == null) return;
        if (previousWeight != null && previousWeight.compareTo(weight) == 0) return;
        weightEntryRepository.save(new WeightEntryEntity(animal, weight, LocalDate.now(), null));
    }

    /** Le poids affiché sur la carte = celui de la pesée la plus récente. */
    private void syncCurrentWeight(AnimalEntity animal) {
        weightEntryRepository.findFirstByAnimalIdOrderByMeasuredOnDescIdDesc(animal.getId())
                .ifPresent(latest -> animal.setWeight(latest.getWeight()));
    }

    private AnimalEntity findAnimal(Long livingId) {
        var living = livingRepository.findById(livingId)
                .orElseThrow(() -> new LivingNotFoundException(livingId));
        if (living instanceof AnimalEntity animal) return animal;
        throw new NotAnAnimalException(livingId, living.getType());
    }
}
