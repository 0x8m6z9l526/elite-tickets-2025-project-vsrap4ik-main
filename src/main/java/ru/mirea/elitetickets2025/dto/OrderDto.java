package ru.mirea.elitetickets2025.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.mirea.elitetickets2025.models.enums.OrderStatuses;

import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderDto {
    private UUID ticketId;
    private Integer eventId;
    private String eventTitle;
    private Instant orderTime;
    private OrderStatuses status;
    private TierInfoDto tier;
}
