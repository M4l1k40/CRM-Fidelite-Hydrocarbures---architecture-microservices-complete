package com.hydro.crm.customer.dto;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class CustomerResponse {
    private String id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private LocalDate birthDate;
    private String identityNumber;
    private String status;
    private LocalDateTime createdAt;
    private List<FidelityCardResponse> cards;
}
