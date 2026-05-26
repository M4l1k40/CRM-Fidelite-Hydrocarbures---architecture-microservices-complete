package com.hydro.crm.card.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "card_types")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class CardType {

    @Id
    @Column(length = 20)
    private String code; // SILVER, GOLD, PLATINUM

    @Column(nullable = false)
    private String name;

    private String description;

    /** Points gagnés par litre de carburant */
    @Column(nullable = false, precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal pointsPerLiter = BigDecimal.ONE;

    /** Remise en % sur le prix à la pompe */
    @Column(precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal discountPercent = BigDecimal.ZERO;

    /** Seuil minimum de litres par mois pour garder le niveau */
    @Builder.Default
    private Integer minLitersPerMonth = 0;

    @Builder.Default
    private boolean active = true;

    @OneToMany(mappedBy = "cardType", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CardBenefit> benefits = new ArrayList<>();
}
