package ru.mirea.elitetickets2025.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.mirea.elitetickets2025.entities.Event;
import ru.mirea.elitetickets2025.models.enums.Restrictions;

import java.time.Instant;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Integer> {

    @Query("SELECT e FROM Event e JOIN FETCH e.address WHERE e.startTime >= :now AND e.address.city = :city")
    List<Event> findUpcomingEventsByCity(@Param("now") Instant now, @Param("city") String city);

    @Query("SELECT e FROM Event e JOIN FETCH e.address WHERE e.startTime >= :now")
    List<Event> findAllUpcomingEvents(@Param("now") Instant now);
}

