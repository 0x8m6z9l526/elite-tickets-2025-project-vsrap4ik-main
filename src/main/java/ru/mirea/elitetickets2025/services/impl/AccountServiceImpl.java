package ru.mirea.elitetickets2025.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mirea.elitetickets2025.dao.AccountDao;
import ru.mirea.elitetickets2025.dao.AuthorityDao;
import ru.mirea.elitetickets2025.dto.AccountResponse;
import ru.mirea.elitetickets2025.dto.AuthRequest;
import ru.mirea.elitetickets2025.dto.AuthResponse;
import ru.mirea.elitetickets2025.dto.RegistrationRequest;
import ru.mirea.elitetickets2025.entities.Account;
import ru.mirea.elitetickets2025.entities.Authority;
import ru.mirea.elitetickets2025.entities.UserAuthority;
import ru.mirea.elitetickets2025.models.enums.Roles;
import ru.mirea.elitetickets2025.services.AccountService;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountDao accountDao;
    private final AuthorityDao authorityDao;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public AccountResponse registerAccount(RegistrationRequest request) {
        if (accountDao.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already exists: " + request.getEmail());
        }

        String hashedPassword = passwordEncoder.encode(request.getPassword());
        Account account = accountDao.createAccount(request.getEmail(), hashedPassword);

        Roles role = request.getRole() != null ? request.getRole() : Roles.USER;
        Authority authority = authorityDao.findByRole(role)
                .orElseThrow(() -> new IllegalArgumentException("Role not found: " + role));
        authorityDao.createUserAuthority(account.getId(), authority.getId());

        return new AccountResponse(account.getId(), account.getEmail());
    }

    @Override
    public AuthResponse login(AuthRequest request) {
        Account account = accountDao.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), account.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        String token = UUID.randomUUID().toString();
        long expiresIn = 3600L;

        return new AuthResponse(token, expiresIn);
    }

    @Override
    public Roles getUserRole(UUID accountId) {
        List<UserAuthority> userAuthorities = authorityDao.findUserAuthoritiesByAccountId(accountId);
        if (userAuthorities.isEmpty()) {
            return Roles.USER;
        }

        UserAuthority userAuthority = userAuthorities.get(0);
        return authorityDao.findByRole(Roles.USER)
                .map(Authority::getAuthority)
                .orElse(Roles.USER);
    }
}
