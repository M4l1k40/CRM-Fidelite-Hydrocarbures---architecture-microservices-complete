package com.hydro.crm.card.repository;

import com.hydro.crm.card.entity.CardTypeUpgradeRule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CardTypeUpgradeRuleRepository extends JpaRepository<CardTypeUpgradeRule, Long> {
    List<CardTypeUpgradeRule> findByFromCardType(String fromCardType);
}
