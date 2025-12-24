package ru.mirea.elitetickets2025.dao;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.mirea.elitetickets2025.entities.Account;
import ru.mirea.elitetickets2025.repositories.AccountRepository;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class AccountDao {

    private final AccountRepository accountRepository;

    public Optional<Account> findByEmail(String email) {
        return accountRepository.findByEmail(email);
    }

    public Optional<Account> findById(UUID id) {
        return accountRepository.findById(id);
    }

    public boolean existsByEmail(String email) {
        return accountRepository.existsByEmail(email);
    }

    public Account save(Account account) {
        return accountRepository.save(account);
    }

    public Account createAccount(String email, String hashedPassword) {
        Account account = new Account();
        account.setId(UUID.randomUUID());
        account.setEmail(email);
        account.setPassword(hashedPassword);
        return accountRepository.save(account);
    }
}
