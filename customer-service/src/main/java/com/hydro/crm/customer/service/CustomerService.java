package com.hydro.crm.customer.service;

import com.hydro.crm.customer.dto.*;
import com.hydro.crm.customer.entity.*;
import com.hydro.crm.customer.event.CustomerCreatedEvent;
import com.hydro.crm.customer.exception.CustomerNotFoundException;
import com.hydro.crm.customer.exception.DuplicateEmailException;
import com.hydro.crm.customer.repository.CustomerRepository;
import com.hydro.crm.customer.repository.FidelityCardRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final FidelityCardRepository cardRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public CustomerResponse createCustomer(CustomerRequest req) {
        if (customerRepository.existsByEmail(req.getEmail())) {
            throw new DuplicateEmailException(req.getEmail());
        }

        Customer customer = Customer.builder()
            .firstName(req.getFirstName())
            .lastName(req.getLastName())
            .email(req.getEmail())
            .phone(req.getPhone())
            .birthDate(req.getBirthDate())
            .identityNumber(req.getIdentityNumber())
            .build();

        customer = customerRepository.save(customer);

        // Créer la carte de fidélité initiale
        FidelityCard card = FidelityCard.builder()
            .cardNumber(generateCardNumber())
            .cardTypeCode(req.getCardTypeCode())
            .customer(customer)
            .expiryDate(LocalDate.now().plusYears(3))
            .build();

        cardRepository.save(card);
        customer.getCards().add(card);

        // Publier event Kafka
        kafkaTemplate.send("customer-created", customer.getId(),
            new CustomerCreatedEvent(customer.getId(), customer.getEmail(),
                                    card.getCardNumber(), req.getCardTypeCode()));

        log.info("Client créé: {} - Carte: {}", customer.getId(), card.getCardNumber());
        return toResponse(customer);
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomer(String id) {
        return toResponse(findById(id));
    }

    @Transactional(readOnly = true)
    public Page<CustomerResponse> searchCustomers(String query, Pageable pageable) {
        if (query == null || query.isBlank()) {
            return customerRepository.findAll(pageable).map(this::toResponse);
        }
        return customerRepository.search(query, pageable).map(this::toResponse);
    }

    public CustomerResponse updateCustomer(String id, CustomerRequest req) {
        Customer customer = findById(id);
        customer.setFirstName(req.getFirstName());
        customer.setLastName(req.getLastName());
        customer.setPhone(req.getPhone());
        customer.setBirthDate(req.getBirthDate());
        return toResponse(customerRepository.save(customer));
    }

    public void suspendCustomer(String id) {
        Customer customer = findById(id);
        customer.setStatus(CustomerStatus.SUSPENDED);
        customerRepository.save(customer);
        log.warn("Client suspendu: {}", id);
    }

    // ---- helpers ----

    private Customer findById(String id) {
        return customerRepository.findById(id)
            .orElseThrow(() -> new CustomerNotFoundException(id));
    }

    private String generateCardNumber() {
        String number;
        do {
            number = "HYD" + String.format("%013d",
                Math.abs(UUID.randomUUID().getMostSignificantBits() % 10_000_000_000_000L));
        } while (cardRepository.existsByCardNumber(number));
        return number;
    }

    private CustomerResponse toResponse(Customer c) {
        CustomerResponse res = new CustomerResponse();
        res.setId(c.getId());
        res.setFirstName(c.getFirstName());
        res.setLastName(c.getLastName());
        res.setEmail(c.getEmail());
        res.setPhone(c.getPhone());
        res.setBirthDate(c.getBirthDate());
        res.setIdentityNumber(c.getIdentityNumber());
        res.setStatus(c.getStatus().name());
        res.setCreatedAt(c.getCreatedAt());
        res.setCards(c.getCards().stream().map(card -> {
            FidelityCardResponse cr = new FidelityCardResponse();
            cr.setId(card.getId());
            cr.setCardNumber(card.getCardNumber());
            cr.setCardTypeCode(card.getCardTypeCode());
            cr.setTotalPoints(card.getTotalPoints());
            cr.setIssueDate(card.getIssueDate());
            cr.setExpiryDate(card.getExpiryDate());
            cr.setStatus(card.getStatus().name());
            return cr;
        }).toList());
        return res;
    }
}
