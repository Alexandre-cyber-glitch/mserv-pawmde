package com.pawmade.watering.repository;

import com.pawmade.watering.entity.WateringEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface WateringRepository extends JpaRepository<WateringEntity, Long> {

    /** Historique, du plus récent au plus ancien. */
    List<WateringEntity> findByPlantIdOrderByWateredOnDescIdDesc(Long plantId);

    /** Dernier arrosage (base du prochain). */
    Optional<WateringEntity> findFirstByPlantIdOrderByWateredOnDescIdDesc(Long plantId);

    /** Arrosages d'une plante supprimée, en une seule requête SQL. */
    @Modifying
    @Query("delete from WateringEntity w where w.plant.id = :plantId")
    int deleteAllByPlantId(@Param("plantId") Long plantId);
}
