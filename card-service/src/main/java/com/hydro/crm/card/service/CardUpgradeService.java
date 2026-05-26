package com.hydro.crm.card.service;

import com.hydro.crm.card.entity.CardType;
import com.hydro.crm.card.entity.CardTypeUpgradeRule;
import com.hydro.crm.card.repository.CardTypeRepository;
import com.hydro.crm.card.repository.CardTypeUpgradeRuleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class CardUpgradeService {

    private final CardTypeRepository cardTypeRepository;
    private final CardTypeUpgradeRuleRepository upgradeRuleRepository;

    /**
     * Vérifie si un client est éligible à une montée en niveau de carte.
     * @param currentCardType  type actuel (ex: SILVER)
     * @param monthlyLiters    litres consommés ce mois
     * @param totalPoints      points totaux accumulés
     * @return le nouveau type de carte si upgrade possible, empty sinon
     */
    public Optional<CardType> checkEligibleUpgrade(
            String currentCardType, int monthlyLiters, int totalPoints) {

        List<CardTypeUpgradeRule> rules = upgradeRuleRepository
            .findByFromCardType(currentCardType);

        for (CardTypeUpgradeRule rule : rules) {
            boolean litersOk = rule.getMinMonthlyLiters() == null
                || monthlyLiters >= rule.getMinMonthlyLiters();
            boolean pointsOk = rule.getMinTotalPoints() == null
                || totalPoints >= rule.getMinTotalPoints();

            if (litersOk && pointsOk) {
                return cardTypeRepository.findById(rule.getToCardType());
            }
        }
        return Optional.empty();
    }

    /**
     * Retourne la hiérarchie complète des cartes avec leurs avantages.
     */
    public List<CardType> getCardHierarchy() {
        return cardTypeRepository.findByActiveTrue();
    }
}
