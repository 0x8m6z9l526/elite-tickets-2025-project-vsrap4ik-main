package ru.mirea.elitetickets2025.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.mirea.elitetickets2025.models.enums.Gender;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerModel {
    private String accountEmail;
    private String lastName;
    private String firstName;
    private LocalDate birthday;
    private Gender gender;
}

