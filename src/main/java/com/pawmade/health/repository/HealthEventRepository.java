package com.pawmade.health.repository;

import com.pawmade.health.entity.HealthEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface HealthEventRepository extends JpaRepository<HealthEventEntity, Long> {

    /** Historique, du soin le plus récent au plus ancien. */
    List<HealthEventEntity> findByAnimalIdOrderByDoneOnDescIdDesc(Long animalId);

    /** Soins d'un animal supprimé, en une seule requête SQL. */
    @Modifying
    @Query("delete from HealthEventEntity e where e.animal.id = :animalId")
    int deleteAllByAnimalId(@Param("animalId") Long animalId);
}
