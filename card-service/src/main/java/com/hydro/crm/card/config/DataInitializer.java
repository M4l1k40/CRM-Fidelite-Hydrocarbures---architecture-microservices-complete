package com.hydro.crm.card.config;

import com.hydro.crm.card.entity.*;
import com.hydro.crm.card.repository.CardTypeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.List;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataInitializer {

    private final CardTypeRepository cardTypeRepository;

    @Bean
    public CommandLineRunner initCardTypes() {
        return args -> {
            if (cardTypeRepository.count() > 0) {
                log.info("Types de cartes déjà initialisés — skip");
                return;
            }

            // ─── SILVER ───────────────────────────────────────────────
            CardType silver = CardType.builder()
                .code("SILVER")
                .name("Carte Silver")
                .description("Carte d'entrée — pour tout client hydrocarbures")
                .pointsPerLiter(new BigDecimal("1.0"))
                .discountPercent(new BigDecimal("0.0"))
                .minLitersPerMonth(0)
                .active(true)
                .build();

            silver.setBenefits(List.of(
                CardBenefit.builder().cardType(silver)
                    .type(BenefitType.BONUS_POINTS)
                    .description("1 point par litre de carburant")
                    .value(1.0).build(),
                CardBenefit.builder().cardType(silver)
                    .type(BenefitType.PARTNER_DISCOUNT)
                    .description("5% de remise chez les partenaires auto")
                    .value(5.0).build()
            ));

            // ─── GOLD ──────────────────────────────────────────────────
            CardType gold = CardType.builder()
                .code("GOLD")
                .name("Carte Gold")
                .description("Carte intermédiaire — à partir de 500L/mois")
                .pointsPerLiter(new BigDecimal("1.5"))
                .discountPercent(new BigDecimal("2.0"))
                .minLitersPerMonth(500)
                .active(true)
                .build();

            gold.setBenefits(List.of(
                CardBenefit.builder().cardType(gold)
                    .type(BenefitType.FUEL_DISCOUNT)
                    .description("2% de remise sur chaque plein")
                    .value(2.0).build(),
                CardBenefit.builder().cardType(gold)
                    .type(BenefitType.BONUS_POINTS)
                    .description("1.5 points par litre de carburant")
                    .value(1.5).build(),
                CardBenefit.builder().cardType(gold)
                    .type(BenefitType.FREE_SERVICE)
                    .description("1 lavage gratuit par mois")
                    .value(1.0).build(),
                CardBenefit.builder().cardType(gold)
                    .type(BenefitType.PARTNER_DISCOUNT)
                    .description("10% de remise chez les partenaires auto")
                    .value(10.0).build()
            ));

            // ─── PLATINUM ──────────────────────────────────────────────
            CardType platinum = CardType.builder()
                .code("PLATINUM")
                .name("Carte Platinum")
                .description("Carte premium — à partir de 1000L/mois")
                .pointsPerLiter(new BigDecimal("2.0"))
                .discountPercent(new BigDecimal("5.0"))
                .minLitersPerMonth(1000)
                .active(true)
                .build();

            platinum.setBenefits(List.of(
                CardBenefit.builder().cardType(platinum)
                    .type(BenefitType.FUEL_DISCOUNT)
                    .description("5% de remise sur chaque plein")
                    .value(5.0).build(),
                CardBenefit.builder().cardType(platinum)
                    .type(BenefitType.BONUS_POINTS)
                    .description("2 points par litre de carburant")
                    .value(2.0).build(),
                CardBenefit.builder().cardType(platinum)
                    .type(BenefitType.FREE_SERVICE)
                    .description("Vidange offerte tous les 3 mois")
                    .value(4.0).build(),
                CardBenefit.builder().cardType(platinum)
                    .type(BenefitType.PRIORITY_QUEUE)
                    .description("File prioritaire dans toutes les stations")
                    .value(0.0).build(),
                CardBenefit.builder().cardType(platinum)
                    .type(BenefitType.ROADSIDE_ASSISTANCE)
                    .description("Assistance routière 24h/24 incluse")
                    .value(0.0).build(),
                CardBenefit.builder().cardType(platinum)
                    .type(BenefitType.PARTNER_DISCOUNT)
                    .description("20% de remise chez les partenaires auto")
                    .value(20.0).build()
            ));

            cardTypeRepository.saveAll(List.of(silver, gold, platinum));
            log.info("✓ Types de cartes initialisés: SILVER, GOLD, PLATINUM");
        };
    }
}
