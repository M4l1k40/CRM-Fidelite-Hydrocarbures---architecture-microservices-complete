package com.hydro.crm.points.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class FuelPurchaseRequest {
    @NotBlank private String cardNumber;
    @NotBlank private String customerId;
    @NotNull @Positive private BigDecimal liters;
    @NotNull @Positive private BigDecimal amountMad;
    @NotBlank private String fuelType;  // ESSENCE | GASOIL | GPL
    @NotBlank private String stationCode;
    @NotBlank private String cardTypeCode; // pour calcul du taux de points
}
