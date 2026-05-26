package com.hydro.crm.reward.repository;

import com.hydro.crm.reward.entity.RewardClaim;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RewardClaimRepository extends JpaRepository<RewardClaim, String> {
    Page<RewardClaim> findByCustomerIdOrderByClaimedAtDesc(String customerId, Pageable p);
}
