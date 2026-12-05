package com.pawmade.photo.repository;

import com.pawmade.photo.entity.PhotoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

/**
 * JpaSpecificationExecutor : permet la recherche "All photos" avec des
 * filtres facultatifs (animal, dates) combinés à la volée, voir PhotoSpecifications.
 */
public interface PhotoRepository extends JpaRepository<PhotoEntity, UUID>, JpaSpecificationExecutor<PhotoEntity> {

    /** Galerie d'un animal, la plus récente d'abord. */
    List<PhotoEntity> findByLivingIdOrderByTakenAtDescCreatedAtDesc(Long livingId);

    /** Années qui ont au moins une photo, la plus récente d'abord. */
    @Query("""
            select distinct extract(year from p.takenAt)
            from PhotoEntity p
            where p.takenAt is not null
            order by extract(year from p.takenAt) desc
            """)
    List<Integer> findYears();
}
