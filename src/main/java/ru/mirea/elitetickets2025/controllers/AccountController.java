package ru.mirea.elitetickets2025.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.mirea.elitetickets2025.dto.AccountResponse;
import ru.mirea.elitetickets2025.dto.AuthRequest;
import ru.mirea.elitetickets2025.dto.AuthResponse;
import ru.mirea.elitetickets2025.dto.RegistrationRequest;
import ru.mirea.elitetickets2025.services.AccountService;

@RestController
@RequestMapping("/api/v1/account")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @PostMapping("/register")
    public ResponseEntity<AccountResponse> register(@RequestBody RegistrationRequest request) {
        AccountResponse response = accountService.registerAccount(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
        AuthResponse response = accountService.login(request);
        return ResponseEntity.ok(response);
    }
}
