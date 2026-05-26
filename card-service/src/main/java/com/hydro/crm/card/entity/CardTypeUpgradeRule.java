package com.hydro.crm.card.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Règles de montée en niveau de carte.
 * Ex: SILVER -> GOLD si > 500 litres/mois pendant 3 mois consécutifs
 */
@Entity
@Table(name = "card_upgrade_rules")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class CardTypeUpgradeRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String fromCardType;

    @Column(nullable = false, length = 20)
    private String toCardType;

    /** Litres mensuels minimum requis */
    private Integer minMonthlyLiters;

    /** Nombre de mois consécutifs requis */
    private Integer consecutiveMonths;

    /** Points totaux requis */
    private Integer minTotalPoints;
}
