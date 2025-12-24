package ru.mirea.elitetickets2025.services;

import ru.mirea.elitetickets2025.dto.EventDto;
import ru.mirea.elitetickets2025.dto.SearchRequest;
import ru.mirea.elitetickets2025.dto.SearchResponse;

import java.util.List;

public interface EventService {
    SearchResponse searchEvents(SearchRequest request);
    EventDto getEventById(Integer eventId);
    List<EventDto> getAllUpcomingEvents();
}
