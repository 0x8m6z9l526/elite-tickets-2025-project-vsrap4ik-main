package ru.mirea.elitetickets2025.dao;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.mirea.elitetickets2025.dto.CustomerModel;
import ru.mirea.elitetickets2025.entities.Account;
import ru.mirea.elitetickets2025.entities.Customer;
import ru.mirea.elitetickets2025.repositories.CustomerRepository;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CustomerDao {

    private final CustomerRepository customerRepository;

    public Optional<Customer> findById(UUID accountId) {
        return customerRepository.findById(accountId);
    }

    public Customer save(Customer customer) {
        return customerRepository.save(customer);
    }

    public Customer createCustomer(Account account) {
        Customer customer = new Customer();
        customer.setAccount(account);
        customer.setId(account.getId());
        return customerRepository.save(customer);
    }

    public CustomerModel toModel(Customer customer) {
        CustomerModel model = new CustomerModel();
        model.setAccountEmail(customer.getAccount().getEmail());
        model.setLastName(customer.getLastName());
        model.setFirstName(customer.getFirstName());
        model.setBirthday(customer.getBirthday());
        model.setGender(customer.getGender());
        return model;
    }
}

