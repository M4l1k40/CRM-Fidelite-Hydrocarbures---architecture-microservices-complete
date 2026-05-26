package com.hydro.crm.reward.controller;

import com.hydro.crm.reward.entity.*;
import com.hydro.crm.reward.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/rewards")
@RequiredArgsConstructor
public class RewardController {

    private final RewardRepository rewardRepository;
    private final RewardClaimRepository claimRepository;

    @GetMapping("/eligible")
    public ResponseEntity<List<Reward>> getEligible(
            @RequestParam List<String> cardTypes,
            @RequestParam int points) {
        return ResponseEntity.ok(
            rewardRepository.findEligible(LocalDate.now(), cardTypes, points));
    }

    @GetMapping("/claims/{customerId}")
    public ResponseEntity<Page<RewardClaim>> getClaims(
            @PathVariable String customerId, Pageable pageable) {
        return ResponseEntity.ok(
            claimRepository.findByCustomerIdOrderByClaimedAtDesc(customerId, pageable));
    }

    @GetMapping
    @PreAuthorize("hasRole('crm-admin')")
    public ResponseEntity<List<Reward>> getAll() {
        return ResponseEntity.ok(rewardRepository.findAll());
    }
}
