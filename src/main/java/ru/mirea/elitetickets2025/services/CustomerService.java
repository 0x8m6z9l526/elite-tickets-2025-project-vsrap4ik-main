package ru.mirea.elitetickets2025.services;

import ru.mirea.elitetickets2025.dto.CustomerModel;
import ru.mirea.elitetickets2025.dto.CustomerUpdateRequest;

import java.util.UUID;

public interface CustomerService {
    CustomerModel getCustomerByEmail(String email);
    CustomerModel updateCustomer(String email, CustomerUpdateRequest request, String currentUserEmail);
    CustomerModel getCustomerById(UUID customerId);
}
