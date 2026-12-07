package com.pawmade.favorite.repository;

import com.pawmade.favorite.entity.FavoriteEntryEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FavoriteEntryRepository extends JpaRepository<FavoriteEntryEntity, Long> {

    /** Tout le journal d'un living, plus récent d'abord (photos chargées en même temps). */
    @EntityGraph(attributePaths = "photos")
    List<FavoriteEntryEntity> findByLivingIdOrderByNotedOnDescIdDesc(Long livingId);

    Optional<FavoriteEntryEntity> findByIdAndLivingId(Long id, Long livingId);

    /**
     * Détache une photo de toutes les entrées (appelé avant de supprimer la
     * photo de la galerie). Requête SQL directe sur la table de jointure.
     */
    @Modifying
    @Query(value = "delete from favorite_entry_photo where photo_id = :photoId", nativeQuery = true)
    int unlinkPhoto(@Param("photoId") UUID photoId);
}
