package com.hydro.crm.card.controller;

import com.hydro.crm.card.entity.CardType;
import com.hydro.crm.card.service.CardTypeService;
import com.hydro.crm.card.service.CardUpgradeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cards")
@RequiredArgsConstructor
public class CardTypeController {

    private final CardTypeService cardTypeService;
    private final CardUpgradeService cardUpgradeService;

    /** Liste tous les types de cartes actifs avec leurs avantages */
    @GetMapping("/types")
    public ResponseEntity<List<CardType>> getAllTypes() {
        return ResponseEntity.ok(cardTypeService.getAllActive());
    }

    /** Détail d'un type de carte */
    @GetMapping("/types/{code}")
    public ResponseEntity<CardType> getByCode(@PathVariable String code) {
        return ResponseEntity.ok(cardTypeService.getByCode(code));
    }

    /** Créer/modifier un type de carte (admin seulement) */
    @PostMapping("/types")
    @PreAuthorize("hasRole('crm-admin')")
    public ResponseEntity<CardType> create(@RequestBody CardType cardType) {
        return ResponseEntity.ok(cardTypeService.save(cardType));
    }

    /**
     * Vérifie si un client est éligible à une montée en niveau.
     * Appelé par points-service après chaque transaction.
     */
    @GetMapping("/upgrade-check")
    public ResponseEntity<Map<String, Object>> checkUpgrade(
            @RequestParam String currentCardType,
            @RequestParam int monthlyLiters,
            @RequestParam int totalPoints) {

        return cardUpgradeService
            .checkEligibleUpgrade(currentCardType, monthlyLiters, totalPoints)
            .map(newType -> ResponseEntity.ok(Map.of(
                "eligible", true,
                "currentType", currentCardType,
                "newType", newType.getCode(),
                "newTypeName", newType.getName()
            )))
            .orElse(ResponseEntity.ok(Map.of(
                "eligible", false,
                "currentType", currentCardType
            )));
    }

    /** Hiérarchie complète pour affichage front */
    @GetMapping("/hierarchy")
    public ResponseEntity<List<CardType>> getHierarchy() {
        return ResponseEntity.ok(cardUpgradeService.getCardHierarchy());
    }
}
