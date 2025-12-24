package ru.mirea.elitetickets2025.services;

import ru.mirea.elitetickets2025.dto.AccountResponse;
import ru.mirea.elitetickets2025.dto.AuthRequest;
import ru.mirea.elitetickets2025.dto.AuthResponse;
import ru.mirea.elitetickets2025.dto.RegistrationRequest;
import ru.mirea.elitetickets2025.models.enums.Roles;

import java.util.UUID;

public interface AccountService {
    AccountResponse registerAccount(RegistrationRequest request);
    AuthResponse login(AuthRequest request);
    Roles getUserRole(UUID accountId);
}

