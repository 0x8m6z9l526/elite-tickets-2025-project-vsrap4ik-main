package ru.mirea.elitetickets2025.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.mirea.elitetickets2025.entities.OrderHistory;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderHistoryRepository extends JpaRepository<OrderHistory, UUID> {
    List<OrderHistory> findByCustomerId(UUID customerId);
    Optional<OrderHistory> findByTicketId(UUID ticketId);
}

