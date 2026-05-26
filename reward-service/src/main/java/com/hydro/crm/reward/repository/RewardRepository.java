package com.hydro.crm.reward.repository;

import com.hydro.crm.reward.entity.Reward;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface RewardRepository extends JpaRepository<Reward, String> {
    @Query("SELECT r FROM Reward r WHERE r.active = true " +
           "AND (r.validUntil IS NULL OR r.validUntil >= :today) " +
           "AND r.minCardType IN :eligibleTypes " +
           "AND r.pointsCost <= :maxPoints")
    List<Reward> findEligible(@Param("today") LocalDate today,
                              @Param("eligibleTypes") List<String> eligibleTypes,
                              @Param("maxPoints") int maxPoints);
}
