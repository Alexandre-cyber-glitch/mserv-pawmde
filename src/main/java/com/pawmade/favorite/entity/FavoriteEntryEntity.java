package com.pawmade.favorite.entity;

import com.pawmade.favorite.constant.FavoriteCategory;
import com.pawmade.favorite.constant.FavoriteSentiment;
import com.pawmade.living.entity.LivingEntity;
import com.pawmade.photo.entity.PhotoEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Une entrée du journal des préférences : "aujourd'hui, son jouet préféré
 * c'est le canard qui couine" (LOVES) ou "il déteste l'aspirateur" (DISLIKES).
 *
 * Les photos sont de vraies photos de la galerie du living : elles sont
 * seulement reliées à l'entrée (table de jointure favorite_entry_photo).
 * Supprimer l'entrée ne supprime pas les photos.
 */
@Entity
@Table(name = "favorite_entry", indexes = @Index(columnList = "living_id, noted_on"))
@Getter
@Setter
@NoArgsConstructor
public class FavoriteEntryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "living_id", nullable = false)
    private LivingEntity living;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FavoriteCategory category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private FavoriteSentiment sentiment;

    /** La préférée elle-même : "Squeaky duck", "The beach", "Vacuum"… */
    @Column(nullable = false, length = 100)
    private String title;

    /** Texte libre facultatif. */
    @Column(length = 1000)
    private String note;

    /** Jour de l'observation (aujourd'hui par défaut, modifiable). */
    @Column(nullable = false)
    private LocalDate notedOn;

    @ManyToMany
    @JoinTable(name = "favorite_entry_photo",
            joinColumns = @JoinColumn(name = "entry_id"),
            inverseJoinColumns = @JoinColumn(name = "photo_id"))
    @OrderColumn(name = "position")
    private List<PhotoEntity> photos = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }
}
