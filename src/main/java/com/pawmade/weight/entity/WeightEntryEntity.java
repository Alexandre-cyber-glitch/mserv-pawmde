package com.pawmade.weight.entity;

import com.pawmade.living.entity.AnimalEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Une pesée d'un animal (le poids n'a de sens que pour un animal,
 * d'où le lien vers {@link AnimalEntity} et pas vers LivingEntity).
 * <p>
 * L'historique sert au graphique ; le poids "actuel" affiché sur la carte
 * reste {@code AnimalEntity.weight}, recopié depuis la pesée la plus récente.
 */
@Entity
@Table(name = "weight_entry", indexes = @Index(columnList = "animal_id, measured_on"))
@Getter
@Setter
@NoArgsConstructor
public class WeightEntryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "animal_id", nullable = false)
    private AnimalEntity animal;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal weight;

    /** Jour de la pesée (peut être dans le passé : on saisit une vieille pesée). */
    @Column(nullable = false)
    private LocalDate measuredOn;

    @Column(length = 200)
    private String note;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public WeightEntryEntity(AnimalEntity animal, BigDecimal weight, LocalDate measuredOn, String note) {
        this.animal = animal;
        this.weight = weight;
        this.measuredOn = measuredOn;
        this.note = note;
    }

    @PrePersist
    void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }
}
