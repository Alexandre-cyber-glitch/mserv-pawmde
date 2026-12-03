package com.pawmade.health.entity;

import com.pawmade.health.constant.HealthCareType;
import com.pawmade.living.entity.AnimalEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Un soin fait à un animal (vaccin, vermifuge, antipuce, visite véto…),
 * avec éventuellement la date du prochain rappel.
 * <p>
 * Pas de table séparée pour les rappels : le rappel "actif" d'un soin
 * est celui de sa dernière occurrence (voir HealthService.upcoming).
 */
@Entity
@Table(name = "health_event", indexes = @Index(columnList = "animal_id, done_on"))
@Getter
@Setter
@NoArgsConstructor
public class HealthEventEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "animal_id", nullable = false)
    private AnimalEntity animal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private HealthCareType type;

    /** Précision libre : nom du vaccin ("Rage", "CHPPiL"), du produit… */
    @Column(length = 100)
    private String label;

    @Column(nullable = false)
    private LocalDate doneOn;

    /** Date du prochain rappel, null = pas de rappel. */
    private LocalDate nextDueOn;

    @Column(length = 300)
    private String note;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public HealthEventEntity(AnimalEntity animal) {
        this.animal = animal;
    }

    @PrePersist
    void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }
}
