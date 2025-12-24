package ru.mirea.elitetickets2025.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.mirea.elitetickets2025.dto.*;
import ru.mirea.elitetickets2025.services.PurchaseService;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/purchase")
@RequiredArgsConstructor
public class PurchaseController {

    private final PurchaseService purchaseService;

    @PostMapping
    public ResponseEntity<PurchaseResponse> purchaseTicket(
            @RequestBody PurchaseRequest request,
            @RequestHeader("X-Customer-Id") UUID customerId) {

        PurchaseResponse response = purchaseService.purchaseTicket(request, customerId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/cancel")
    public ResponseEntity<CancelResponse> cancelOrder(
            @RequestBody CancelRequest request,
            @RequestHeader("X-Customer-Id") UUID customerId) {

        CancelResponse response = purchaseService.cancelOrder(request, customerId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/history")
    public ResponseEntity<HistoryResponse> getHistory(
            @RequestHeader("X-Customer-Id") UUID customerId) {

        HistoryResponse response = purchaseService.getOrderHistory(customerId);
        return ResponseEntity.ok(response);
    }
}
