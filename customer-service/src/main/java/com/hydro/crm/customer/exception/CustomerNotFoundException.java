package com.hydro.crm.customer.exception;

public class CustomerNotFoundException extends RuntimeException {
    public CustomerNotFoundException(String id) {
        super("Client introuvable: " + id);
    }
}
