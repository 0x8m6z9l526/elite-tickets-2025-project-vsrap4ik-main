package ru.mirea.elitetickets2025.dao;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.mirea.elitetickets2025.entities.*;
import ru.mirea.elitetickets2025.models.enums.OrderStatuses;
import ru.mirea.elitetickets2025.repositories.OrderHistoryRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class OrderHistoryDao {

    private final OrderHistoryRepository orderHistoryRepository;

    public Optional<OrderHistory> findById(UUID id) {
        return orderHistoryRepository.findById(id);
    }

    public Optional<OrderHistory> findByTicketId(UUID ticketId) {
        return orderHistoryRepository.findByTicketId(ticketId);
    }

    public List<OrderHistory> findByCustomerId(UUID customerId) {
        return orderHistoryRepository.findByCustomerId(customerId);
    }

    public OrderHistory save(OrderHistory orderHistory) {
        return orderHistoryRepository.save(orderHistory);
    }

    public OrderHistory createOrderHistory(Event event, Customer customer, Ticket ticket, OrderStatuses status) {
        OrderHistory orderHistory = new OrderHistory();
        orderHistory.setEvent(event);
        orderHistory.setCustomer(customer);
        orderHistory.setTicket(ticket);
        orderHistory.setOrderTime(Instant.now());
        orderHistory.setOrderStatus(status);
        return orderHistoryRepository.save(orderHistory);
    }
}

