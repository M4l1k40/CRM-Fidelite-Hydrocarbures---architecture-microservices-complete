package com.hydro.crm.points.service;

import com.hydro.crm.points.dto.FuelPurchaseRequest;
import com.hydro.crm.points.entity.*;
import com.hydro.crm.points.repository.PointsTransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PointsService {

    private final PointsTransactionRepository transactionRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    /** Taux de points par litre selon le type de carte */
    private static final Map<String, BigDecimal> POINTS_RATE = Map.of(
        "SILVER",   new BigDecimal("1.0"),
        "GOLD",     new BigDecimal("1.5"),
        "PLATINUM", new BigDecimal("2.0")
    );

    public PointsTransaction recordFuelPurchase(FuelPurchaseRequest req) {
        // Récupérer le solde actuel
        int currentBalance = transactionRepository
            .findTopByCardNumberOrderByTransactionDateDesc(req.getCardNumber())
            .map(PointsTransaction::getPointsBalance)
            .orElse(0);

        // Calcul des points: litres × taux selon niveau de carte
        BigDecimal rate = POINTS_RATE.getOrDefault(req.getCardTypeCode(), BigDecimal.ONE);
        int pointsEarned = req.getLiters().multiply(rate)
            .setScale(0, RoundingMode.DOWN).intValue();

        int newBalance = currentBalance + pointsEarned;

        PointsTransaction tx = PointsTransaction.builder()
            .cardNumber(req.getCardNumber())
            .customerId(req.getCustomerId())
            .type(TransactionType.FUEL_PURCHASE)
            .liters(req.getLiters())
            .amountMad(req.getAmountMad())
            .fuelType(req.getFuelType())
            .stationCode(req.getStationCode())
            .pointsEarned(pointsEarned)
            .pointsBalance(newBalance)
            .build();

        tx = transactionRepository.save(tx);

        // Event Kafka → reward-service peut vérifier si upgrade droit
        kafkaTemplate.send("points-earned", req.getCustomerId(),
            Map.of("customerId", req.getCustomerId(),
                   "cardNumber", req.getCardNumber(),
                   "pointsEarned", pointsEarned,
                   "newBalance", newBalance,
                   "liters", req.getLiters()));

        log.info("Points enregistrés: {} pts pour carte {} (solde: {})",
                 pointsEarned, req.getCardNumber(), newBalance);
        return tx;
    }

    @Transactional(readOnly = true)
    public int getCurrentBalance(String cardNumber) {
        return transactionRepository
            .findTopByCardNumberOrderByTransactionDateDesc(cardNumber)
            .map(PointsTransaction::getPointsBalance)
            .orElse(0);
    }

    @Transactional(readOnly = true)
    public Page<PointsTransaction> getHistory(String cardNumber, Pageable pageable) {
        return transactionRepository
            .findByCardNumberOrderByTransactionDateDesc(cardNumber, pageable);
    }
}
