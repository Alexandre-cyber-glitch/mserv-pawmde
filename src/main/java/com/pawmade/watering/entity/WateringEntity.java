package com.pawmade.watering.entity;

import com.pawmade.living.entity.PlantEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Un arrosage d'une plante. Le prochain arrosage se calcule :
 * dernier arrosage + PlantEntity.wateringFrequencyDays.
 */
@Entity
@Table(name = "watering", indexes = @Index(columnList = "plant_id, watered_on"))
@Getter
@Setter
@NoArgsConstructor
public class WateringEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plant_id", nullable = false)
    private PlantEntity plant;

    @Column(nullable = false)
    private LocalDate wateredOn;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public WateringEntity(PlantEntity plant, LocalDate wateredOn) {
        this.plant = plant;
        this.wateredOn = wateredOn;
    }

    @PrePersist
    void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }
}
