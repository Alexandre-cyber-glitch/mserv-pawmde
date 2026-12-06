package com.pawmade.expense.repository;

import com.pawmade.expense.entity.ExpenseEntity;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

public interface ExpenseRepository extends JpaRepository<ExpenseEntity, Long>, JpaSpecificationExecutor<ExpenseEntity> {

    /** Dépenses d'un living supprimé, en une seule requête SQL. */
    @Modifying
    @Query("delete from ExpenseEntity e where e.living.id = :livingId")
    int deleteAllByLivingId(@Param("livingId") Long livingId);

    /** Filtre facultatif par living (unrestricted = tous les livings). */
    static Specification<ExpenseEntity> livingIs(Long livingId) {
        return livingId == null ? Specification.unrestricted()
                : (root, query, cb) -> cb.equal(root.get("living").get("id"), livingId);
    }

    /** Dépensées entre [from] (inclus) et [to] (exclu). */
    static Specification<ExpenseEntity> spentBetween(LocalDate from, LocalDate to) {
        return (root, query, cb) -> cb.and(
                cb.greaterThanOrEqualTo(root.get("spentOn"), from),
                cb.lessThan(root.get("spentOn"), to));
    }
}
