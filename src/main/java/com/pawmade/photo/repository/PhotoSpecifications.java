package com.pawmade.photo.repository;

import com.pawmade.photo.entity.PhotoEntity;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

/**
 * Morceaux de requête réutilisables pour la recherche de photos.
 * Un filtre non demandé renvoie Specification.unrestricted() (ne filtre
 * rien ; Spring Data 4 refuse les null). On les combine tous sans se soucier
 * de ceux qui manquent : pas besoin d'une requête par combinaison.
 */
public final class PhotoSpecifications {

    private PhotoSpecifications() {
    }

    public static Specification<PhotoEntity> livingIs(Long livingId) {
        return livingId == null ? Specification.unrestricted()
                : (root, query, cb) -> cb.equal(root.get("living").get("id"), livingId);
    }

    /** Prises à partir de [from] (inclus). */
    public static Specification<PhotoEntity> takenFrom(LocalDateTime from) {
        return from == null ? Specification.unrestricted()
                : (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("takenAt"), from);
    }

    /** Prises avant [to] (exclu). */
    public static Specification<PhotoEntity> takenBefore(LocalDateTime to) {
        return to == null ? Specification.unrestricted()
                : (root, query, cb) -> cb.lessThan(root.get("takenAt"), to);
    }
}
