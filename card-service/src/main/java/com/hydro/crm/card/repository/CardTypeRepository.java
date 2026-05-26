package com.hydro.crm.card.repository;

import com.hydro.crm.card.entity.CardType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CardTypeRepository extends JpaRepository<CardType, String> {
    List<CardType> findByActiveTrue();
}
