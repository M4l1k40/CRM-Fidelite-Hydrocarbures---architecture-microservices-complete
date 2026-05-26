package com.hydro.crm.customer.repository;

import com.hydro.crm.customer.entity.CardStatus;
import com.hydro.crm.customer.entity.FidelityCard;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface FidelityCardRepository extends JpaRepository<FidelityCard, String> {
    Optional<FidelityCard> findByCardNumber(String cardNumber);
    List<FidelityCard> findByCustomerId(String customerId);
    boolean existsByCardNumber(String cardNumber);
    List<FidelityCard> findByCustomerIdAndStatus(String customerId, CardStatus status);
}
