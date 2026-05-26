package com.hydro.crm.points.controller;

import com.hydro.crm.points.dto.FuelPurchaseRequest;
import com.hydro.crm.points.entity.PointsTransaction;
import com.hydro.crm.points.service.PointsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/points")
@RequiredArgsConstructor
public class PointsController {

    private final PointsService pointsService;

    @PostMapping("/fuel-purchase")
    @PreAuthorize("hasRole('crm-station') or hasRole('crm-admin')")
    public ResponseEntity<PointsTransaction> recordPurchase(
            @Valid @RequestBody FuelPurchaseRequest req) {
        return ResponseEntity.ok(pointsService.recordFuelPurchase(req));
    }

    @GetMapping("/balance/{cardNumber}")
    public ResponseEntity<Integer> getBalance(@PathVariable String cardNumber) {
        return ResponseEntity.ok(pointsService.getCurrentBalance(cardNumber));
    }

    @GetMapping("/history/{cardNumber}")
    public ResponseEntity<Page<PointsTransaction>> getHistory(
            @PathVariable String cardNumber, Pageable pageable) {
        return ResponseEntity.ok(pointsService.getHistory(cardNumber, pageable));
    }
}
