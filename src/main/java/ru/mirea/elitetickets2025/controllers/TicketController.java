package ru.mirea.elitetickets2025.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.mirea.elitetickets2025.dto.RedeemRequest;
import ru.mirea.elitetickets2025.dto.RedeemResponse;
import ru.mirea.elitetickets2025.dto.TicketRequest;
import ru.mirea.elitetickets2025.dto.TicketResponse;
import ru.mirea.elitetickets2025.services.TicketService;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;

    @GetMapping("/{ticketId}")
    public ResponseEntity<TicketResponse> getTicket(
            @PathVariable UUID ticketId,
            @RequestParam Integer eventId,
            @RequestHeader("X-Account-Id") UUID accountId) {

        TicketRequest request = new TicketRequest(accountId, ticketId, eventId);
        TicketResponse response = ticketService.getTicket(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{ticketId}/image")
    public ResponseEntity<byte[]> getTicketImage(
            @PathVariable UUID ticketId,
            @RequestParam Integer eventId,
            @RequestHeader("X-Account-Id") UUID accountId) {

        TicketRequest request = new TicketRequest(accountId, ticketId, eventId);
        TicketResponse response = ticketService.getTicket(request);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.IMAGE_PNG);
        headers.setContentLength(response.getImageData().length);

        return new ResponseEntity<>(response.getImageData(), headers, HttpStatus.OK);
    }

    @PostMapping("/redeem")
    public ResponseEntity<RedeemResponse> redeemTicket(@RequestBody RedeemRequest request) {
        RedeemResponse response = ticketService.redeemTicket(request);
        return ResponseEntity.ok(response);
    }
}
