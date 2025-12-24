package ru.mirea.elitetickets2025.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.mirea.elitetickets2025.dto.CustomerModel;
import ru.mirea.elitetickets2025.dto.CustomerUpdateRequest;
import ru.mirea.elitetickets2025.services.CustomerService;

@RestController
@RequestMapping("/api/v1/customer")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping("/{email}")
    public ResponseEntity<CustomerModel> getCustomer(@PathVariable String email) {
        CustomerModel customer = customerService.getCustomerByEmail(email);
        return ResponseEntity.ok(customer);
    }

    @PatchMapping("/{email}")
    public ResponseEntity<CustomerModel> updateCustomer(
            @PathVariable String email,
            @RequestBody CustomerUpdateRequest request,
            @RequestHeader(value = "X-User-Email", required = false) String currentUserEmail) {

        if (currentUserEmail == null) {
            currentUserEmail = email;
        }

        CustomerModel customer = customerService.updateCustomer(email, request, currentUserEmail);
        return ResponseEntity.ok(customer);
    }
}
