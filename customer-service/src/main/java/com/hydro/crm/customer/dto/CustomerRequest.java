package com.hydro.crm.customer.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

@Data
public class CustomerRequest {
    @NotBlank private String firstName;
    @NotBlank private String lastName;
    @Email @NotBlank private String email;
    @Pattern(regexp = "^[+]?[0-9]{8,15}$") private String phone;
    private LocalDate birthDate;
    private String identityNumber;
    @NotBlank private String cardTypeCode; // carte attribuée à la création
}
