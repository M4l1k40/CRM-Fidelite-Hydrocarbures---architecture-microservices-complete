package com.hydro.crm.card.service;

import com.hydro.crm.card.entity.CardType;
import com.hydro.crm.card.repository.CardTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CardTypeService {

    private final CardTypeRepository cardTypeRepository;

    public List<CardType> getAllActive() {
        return cardTypeRepository.findByActiveTrue();
    }

    public CardType getByCode(String code) {
        return cardTypeRepository.findById(code)
            .orElseThrow(() -> new IllegalArgumentException("Type de carte inconnu: " + code));
    }

    @Transactional
    public CardType save(CardType cardType) {
        return cardTypeRepository.save(cardType);
    }
}
