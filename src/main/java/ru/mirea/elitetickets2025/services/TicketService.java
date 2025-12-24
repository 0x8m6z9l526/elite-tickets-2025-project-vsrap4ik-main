package ru.mirea.elitetickets2025.services;

import ru.mirea.elitetickets2025.dto.RedeemRequest;
import ru.mirea.elitetickets2025.dto.RedeemResponse;
import ru.mirea.elitetickets2025.dto.TicketRequest;
import ru.mirea.elitetickets2025.dto.TicketResponse;

import java.util.UUID;

public interface TicketService {
    TicketResponse getTicket(TicketRequest request);
    RedeemResponse redeemTicket(RedeemRequest request);
    byte[] generateTicketImage(UUID ticketId);
}
