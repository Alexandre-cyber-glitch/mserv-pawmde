package com.pawmade.health.repository;

import com.pawmade.health.entity.HealthEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HealthEventRepository extends JpaRepository<HealthEventEntity, Long> {

    /** Historique, du soin le plus récent au plus ancien. */
    List<HealthEventEntity> findByAnimalIdOrderByDoneOnDescIdDesc(Long animalId);
}
