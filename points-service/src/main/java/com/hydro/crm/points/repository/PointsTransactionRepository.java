package com.hydro.crm.points.repository;
import java.math.BigDecimal;

import com.hydro.crm.points.entity.PointsTransaction;
import com.hydro.crm.points.entity.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.Optional;

public interface PointsTransactionRepository extends JpaRepository<PointsTransaction, String> {
    Page<PointsTransaction> findByCardNumberOrderByTransactionDateDesc(String cardNumber, Pageable p);

    @Query("SELECT COALESCE(SUM(t.liters), 0) FROM PointsTransaction t " +
           "WHERE t.customerId = :cid AND t.type = 'FUEL_PURCHASE' " +
           "AND t.transactionDate >= :from AND t.transactionDate < :to")
    BigDecimal sumLitersByCustomerAndPeriod(@Param("cid") String customerId,
                                            @Param("from") LocalDateTime from,
                                            @Param("to") LocalDateTime to);

    Optional<PointsTransaction> findTopByCardNumberOrderByTransactionDateDesc(String cardNumber);
}
