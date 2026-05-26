package com.hydro.crm.customer.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @AllArgsConstructor @NoArgsConstructor
public class CustomerCreatedEvent {
    private String customerId;
    private String email;
    private String cardNumber;
    private String cardTypeCode;
}
