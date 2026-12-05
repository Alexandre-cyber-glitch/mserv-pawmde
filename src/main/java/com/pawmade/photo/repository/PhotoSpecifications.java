package com.pawmade.photo.repository;

import com.pawmade.photo.entity.PhotoEntity;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

/**
 * Morceaux de requête réutilisables pour la recherche de photos.
 * Chaque filtre renvoie null quand il n'est pas demandé : Spring l'ignore,
 * ce qui évite d'écrire une requête par combinaison de filtres.
 */
public final class PhotoSpecifications {

    private PhotoSpecifications() {
    }

    public static Specification<PhotoEntity> livingIs(Long livingId) {
        return livingId == null ? null
                : (root, query, cb) -> cb.equal(root.get("living").get("id"), livingId);
    }

    /** Prises à partir de [from] (inclus). */
    public static Specification<PhotoEntity> takenFrom(LocalDateTime from) {
        return from == null ? null
                : (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("takenAt"), from);
    }

    /** Prises avant [to] (exclu). */
    public static Specification<PhotoEntity> takenBefore(LocalDateTime to) {
        return to == null ? null
                : (root, query, cb) -> cb.lessThan(root.get("takenAt"), to);
    }
}
