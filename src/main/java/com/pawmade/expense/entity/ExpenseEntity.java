package com.pawmade.expense.entity;

import com.pawmade.expense.constant.ExpenseCategory;
import com.pawmade.living.entity.LivingEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Une dépense pour un living (chien ou plante). Montant en euros. */
@Entity
@Table(name = "expense", indexes = {
        @Index(columnList = "living_id, spent_on"),
        @Index(columnList = "spent_on")
})
@Getter
@Setter
@NoArgsConstructor
public class ExpenseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "living_id", nullable = false)
    private LivingEntity living;

    /** Toujours > 0, 2 décimales (ex. 42.90). */
    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ExpenseCategory category;

    /** Libellé libre : "Croquettes 12 kg", "Vaccin rage"… */
    @Column(length = 100)
    private String label;

    @Column(nullable = false)
    private LocalDate spentOn;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }
}
