package ru.mirea.elitetickets2025.dao;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.mirea.elitetickets2025.entities.Customer;
import ru.mirea.elitetickets2025.entities.Event;
import ru.mirea.elitetickets2025.entities.Ticket;
import ru.mirea.elitetickets2025.entities.TicketTier;
import ru.mirea.elitetickets2025.repositories.TicketRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TicketDao {

    private final TicketRepository ticketRepository;

    public Optional<Ticket> findById(UUID id) {
        return ticketRepository.findById(id);
    }

    public List<Ticket> findByCustomerId(UUID customerId) {
        return ticketRepository.findByCustomerId(customerId);
    }

    public List<Ticket> findByEventId(Integer eventId) {
        return ticketRepository.findByEventId(eventId);
    }

    public int countByEventId(Integer eventId) {
        return ticketRepository.countByEventId(eventId);
    }

    public Ticket save(Ticket ticket) {
        return ticketRepository.save(ticket);
    }

    public Ticket createTicket(Event event, Customer customer, TicketTier tier, Integer price) {
        Ticket ticket = new Ticket();
        ticket.setEvent(event);
        ticket.setCustomer(customer);
        ticket.setTier(tier);
        ticket.setPrice(price);
        ticket.setIsRedeem(false);
        return ticketRepository.save(ticket);
    }
}

