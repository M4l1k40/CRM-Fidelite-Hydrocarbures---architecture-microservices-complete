package com.hydro.crm.customer.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "fidelity_cards")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class FidelityCard {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false, unique = true, length = 20)
    private String cardNumber;

    /** SILVER | GOLD | PLATINUM — référencé depuis card-service */
    @Column(nullable = false)
    private String cardTypeCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    @ToString.Exclude
    private Customer customer;

    @Builder.Default
    private Integer totalPoints = 0;

    @Builder.Default
    private LocalDate issueDate = LocalDate.now();

    private LocalDate expiryDate;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private CardStatus status = CardStatus.ACTIVE;

    @Column(nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
