package com.hydro.crm.points.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "points_transactions",
       indexes = @Index(name = "idx_card_date", columnList = "cardNumber,transactionDate"))
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class PointsTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String cardNumber;

    @Column(nullable = false)
    private String customerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;

    /** Litres pompés (pour les transactions carburant) */
    @Column(precision = 10, scale = 3)
    private BigDecimal liters;

    /** Montant en MAD */
    @Column(precision = 10, scale = 2)
    private BigDecimal amountMad;

    /** Type de carburant: ESSENCE, GASOIL, GPL */
    private String fuelType;

    /** Code station service */
    private String stationCode;

    @Column(nullable = false)
    private Integer pointsEarned;

    @Column(nullable = false)
    private Integer pointsBalance; // solde après transaction

    @Column(nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime transactionDate = LocalDateTime.now();

    private String notes;
}
