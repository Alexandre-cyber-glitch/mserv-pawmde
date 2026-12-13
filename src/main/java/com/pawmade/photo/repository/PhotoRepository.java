package com.pawmade.photo.repository;

import com.pawmade.photo.entity.PhotoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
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

    /**
     * Souvenirs : photos prises tel mois, l'un de ces jours, avant telle année
     * (toutes années précédentes confondues). Le living est chargé avec.
     */
    @Query("""
            select p from PhotoEntity p join fetch p.living
            where extract(month from p.takenAt) = :month
              and extract(day from p.takenAt) in :days
              and extract(year from p.takenAt) < :beforeYear
            """)
    List<PhotoEntity> findOnDay(@Param("month") int month, @Param("days") Collection<Integer> days,
                                @Param("beforeYear") int beforeYear);
}
