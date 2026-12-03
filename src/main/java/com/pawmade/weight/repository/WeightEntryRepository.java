package com.pawmade.weight.repository;

import com.pawmade.weight.entity.WeightEntryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Requêtes dérivées du nom des méthodes : Spring Data lit
 * "findBy Animal.Id OrderBy MeasuredOn Asc, Id Asc" et génère le SQL.
 * L'id sert de départage quand il y a plusieurs pesées le même jour
 * (la dernière saisie gagne).
 */
public interface WeightEntryRepository extends JpaRepository<WeightEntryEntity, Long> {

    /** Historique complet, du plus ancien au plus récent (ordre du graphique). */
    List<WeightEntryEntity> findByAnimalIdOrderByMeasuredOnAscIdAsc(Long animalId);

    /** Pesée la plus récente (= poids actuel). */
    Optional<WeightEntryEntity> findFirstByAnimalIdOrderByMeasuredOnDescIdDesc(Long animalId);
}
