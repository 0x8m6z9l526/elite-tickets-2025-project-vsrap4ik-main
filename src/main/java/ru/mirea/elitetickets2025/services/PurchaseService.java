package ru.mirea.elitetickets2025.services;

import ru.mirea.elitetickets2025.dto.*;

import java.util.UUID;

public interface PurchaseService {
    PurchaseResponse purchaseTicket(PurchaseRequest request, UUID customerId);
    CancelResponse cancelOrder(CancelRequest request, UUID customerId);
    HistoryResponse getOrderHistory(UUID customerId);
}
