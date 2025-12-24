package ru.mirea.elitetickets2025.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TierInfoDto {
    private Integer tierId;
    private String tierTitle;
    private Integer price;
    private String tierDesc;
}
