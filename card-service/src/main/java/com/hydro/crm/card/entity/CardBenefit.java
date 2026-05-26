package com.hydro.crm.card.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "card_benefits")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class CardBenefit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "card_type_code", nullable = false)
    @ToString.Exclude
    private CardType cardType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BenefitType type;

    @Column(nullable = false)
    private String description;

    /** Valeur numérique de l'avantage (%, montant MAD, points bonus) */
    private Double value;
}
