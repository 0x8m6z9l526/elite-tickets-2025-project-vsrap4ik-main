package ru.mirea.elitetickets2025.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mirea.elitetickets2025.dao.AccountDao;
import ru.mirea.elitetickets2025.dao.CustomerDao;
import ru.mirea.elitetickets2025.dto.CustomerModel;
import ru.mirea.elitetickets2025.dto.CustomerUpdateRequest;
import ru.mirea.elitetickets2025.entities.Account;
import ru.mirea.elitetickets2025.entities.Customer;
import ru.mirea.elitetickets2025.exceptions.BadRequestException;
import ru.mirea.elitetickets2025.exceptions.ForbiddenException;
import ru.mirea.elitetickets2025.exceptions.ResourceNotFoundException;
import ru.mirea.elitetickets2025.exceptions.ValidationException;
import ru.mirea.elitetickets2025.models.enums.Gender;
import ru.mirea.elitetickets2025.services.CustomerService;

import java.time.LocalDate;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerDao customerDao;
    private final AccountDao accountDao;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"
    );

    @Override
    public CustomerModel getCustomerByEmail(String email) {
        String normalizedEmail = validateAndNormalizeEmail(email);

        Account account = accountDao.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Аккаунт не найден: " + email));

        Customer customer = customerDao.findById(account.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Клиент не найден"));

        return customerDao.toModel(customer);
    }

    @Override
    @Transactional
    public CustomerModel updateCustomer(String email, CustomerUpdateRequest request, String currentUserEmail) {
        String normalizedEmail = validateAndNormalizeEmail(email);

        // Проверка авторизации
        if (!normalizedEmail.equals(currentUserEmail.toLowerCase().trim())) {
            throw new ForbiddenException("Нельзя обновить чужой профиль");
        }

        Account account = accountDao.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Аккаунт не найден: " + email));

        Customer customer = customerDao.findById(account.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Клиент не найден"));

        // Валидация и обновление полей
        if (request.getLastName() != null) {
            validateName(request.getLastName(), "lastName");
            customer.setLastName(request.getLastName());
        }

        if (request.getFirstName() != null) {
            validateName(request.getFirstName(), "firstName");
            customer.setFirstName(request.getFirstName());
        }

        if (request.getBirthday() != null) {
            validateBirthday(request.getBirthday());
            customer.setBirthday(request.getBirthday());
        }

        if (request.getGender() != null) {
            validateGender(request.getGender());
            customer.setGender(request.getGender());
        }

        Customer savedCustomer = customerDao.save(customer);

        // Очистка кэша Redis
        String cacheKey = "customer:email:" + normalizedEmail;
        redisTemplate.delete(cacheKey);

        return customerDao.toModel(savedCustomer);
    }

    @Override
    public CustomerModel getCustomerById(UUID customerId) {
        Customer customer = customerDao.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Клиент не найден: " + customerId));

        return customerDao.toModel(customer);
    }

    private String validateAndNormalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new BadRequestException("Email не может быть пустым");
        }

        String normalized = email.toLowerCase().trim();

        if (!EMAIL_PATTERN.matcher(normalized).matches()) {
            throw new BadRequestException("Некорректный формат email: " + email);
        }

        return normalized;
    }

    private void validateName(String name, String fieldName) {
        if (name.isBlank()) {
            throw new ValidationException(fieldName, "Имя не может быть пустым");
        }
        if (name.length() > 255) {
            throw new ValidationException(fieldName, "Длина имени не должна превышать 255 символов");
        }
    }

    private void validateBirthday(LocalDate birthday) {
        if (birthday.isAfter(LocalDate.now())) {
            throw new ValidationException("birthday", "Дата рождения не может быть в будущем");
        }
    }

    private void validateGender(Gender gender) {
        try {
            Gender.valueOf(gender.name());
        } catch (IllegalArgumentException e) {
            throw new ValidationException("gender", "Некорректное значение пола");
        }
    }
}

