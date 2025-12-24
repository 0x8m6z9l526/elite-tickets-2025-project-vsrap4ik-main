package ru.mirea.elitetickets2025.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseRequest {
    private Integer eventId;
    private Integer tierId;
    private int quantity;
}

