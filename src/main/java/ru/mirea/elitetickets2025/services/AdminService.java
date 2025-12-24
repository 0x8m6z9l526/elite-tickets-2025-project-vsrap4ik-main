package ru.mirea.elitetickets2025.services;

import ru.mirea.elitetickets2025.dto.EventDto;
import ru.mirea.elitetickets2025.entities.Event;

public interface AdminService {
    Event createEvent(Event event);
    Event updateEvent(Integer eventId, Event event);
    void deleteEvent(Integer eventId);
}
