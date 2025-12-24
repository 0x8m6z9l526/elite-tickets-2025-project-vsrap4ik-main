package ru.mirea.elitetickets2025.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.mirea.elitetickets2025.entities.EventTierInfo;
import ru.mirea.elitetickets2025.entities.EventTierInfoId;

import java.util.List;
import java.util.Optional;

@Repository
public interface EventTierInfoRepository extends JpaRepository<EventTierInfo, EventTierInfoId> {

    @Query("SELECT eti FROM EventTierInfo eti WHERE eti.id.eventId = :eventId")
    List<EventTierInfo> findByEventId(@Param("eventId") Integer eventId);

    @Query("SELECT eti FROM EventTierInfo eti WHERE eti.id.eventId = :eventId AND eti.id.ticketTierId = :tierId")
    Optional<EventTierInfo> findByEventIdAndTierId(@Param("eventId") Integer eventId, @Param("tierId") Integer tierId);
}

