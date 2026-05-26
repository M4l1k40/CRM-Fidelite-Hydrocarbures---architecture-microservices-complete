package com.hydro.crm.customer.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class FidelityCardResponse {
    private String id;
    private String cardNumber;
    private String cardTypeCode;
    private Integer totalPoints;
    private LocalDate issueDate;
    private LocalDate expiryDate;
    private String status;
}
