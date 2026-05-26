package com.hydro.crm.customer.controller;

import com.hydro.crm.customer.dto.*;
import com.hydro.crm.customer.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping
    @PreAuthorize("hasRole('crm-agent') or hasRole('crm-admin')")
    public ResponseEntity<CustomerResponse> create(@Valid @RequestBody CustomerRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(customerService.createCustomer(req));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('crm-agent') or hasRole('crm-admin') or hasRole('crm-customer')")
    public ResponseEntity<CustomerResponse> getById(@PathVariable String id) {
        return ResponseEntity.ok(customerService.getCustomer(id));
    }

    @GetMapping
    @PreAuthorize("hasRole('crm-agent') or hasRole('crm-admin')")
    public ResponseEntity<Page<CustomerResponse>> search(
            @RequestParam(required = false) String q,
            @PageableDefault(size = 20, sort = "lastName") Pageable pageable) {
        return ResponseEntity.ok(customerService.searchCustomers(q, pageable));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('crm-agent') or hasRole('crm-admin')")
    public ResponseEntity<CustomerResponse> update(
            @PathVariable String id,
            @Valid @RequestBody CustomerRequest req) {
        return ResponseEntity.ok(customerService.updateCustomer(id, req));
    }

    @PatchMapping("/{id}/suspend")
    @PreAuthorize("hasRole('crm-admin')")
    public ResponseEntity<Void> suspend(@PathVariable String id) {
        customerService.suspendCustomer(id);
        return ResponseEntity.noContent().build();
    }
}
