package ru.mirea.elitetickets2025.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.mirea.elitetickets2025.entities.TicketTier;

@Repository
public interface TicketTierRepository extends JpaRepository<TicketTier, Integer> {
}

