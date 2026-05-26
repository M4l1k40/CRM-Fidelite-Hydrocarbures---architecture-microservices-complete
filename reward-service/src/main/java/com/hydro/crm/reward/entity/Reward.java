package com.hydro.crm.reward.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "rewards")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Reward {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String name;

    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RewardCategory category;

    /** Coût en points pour échanger cette récompense */
    @Column(nullable = false)
    private Integer pointsCost;

    /** Stock disponible (-1 = illimité) */
    @Builder.Default
    private Integer stock = -1;

    /** Carte minimale requise: SILVER, GOLD, PLATINUM */
    @Column(nullable = false)
    private String minCardType;

    @Builder.Default
    private boolean active = true;

    private LocalDate validUntil;
}
