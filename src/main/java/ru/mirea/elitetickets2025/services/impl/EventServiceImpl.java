package ru.mirea.elitetickets2025.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.mirea.elitetickets2025.dao.EventDao;
import ru.mirea.elitetickets2025.dto.EventDto;
import ru.mirea.elitetickets2025.dto.SearchRequest;
import ru.mirea.elitetickets2025.dto.SearchResponse;
import ru.mirea.elitetickets2025.entities.Event;
import ru.mirea.elitetickets2025.exceptions.ResourceNotFoundException;
import ru.mirea.elitetickets2025.models.enums.Restrictions;
import ru.mirea.elitetickets2025.services.EventService;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventServiceImpl implements EventService {

    private final EventDao eventDao;

    @Override
    public SearchResponse searchEvents(SearchRequest request) {
        List<Event> events;

        if (request.getCity() != null && !request.getCity().isBlank()) {
            events = eventDao.findUpcomingEventsByCity(request.getCity());
        } else {
            events = eventDao.findAllUpcomingEvents();
        }

        if (request.getAgeRestriction() != null) {
            events = events.stream()
                    .filter(e -> isAgeRestrictionSatisfied(e.getAgeRestriction(), request.getAgeRestriction()))
                    .collect(Collectors.toList());
        }

        if (events.isEmpty()) {
            throw new ResourceNotFoundException("События не найдены");
        }

        List<EventDto> eventDtos = events.stream()
                .map(eventDao::toDto)
                .collect(Collectors.toList());

        return new SearchResponse(eventDtos);
    }

    @Override
    public EventDto getEventById(Integer eventId) {
        Event event = eventDao.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Событие не найдено: " + eventId));

        return eventDao.toDto(event);
    }

    @Override
    public List<EventDto> getAllUpcomingEvents() {
        List<Event> events = eventDao.findAllUpcomingEvents();

        if (events.isEmpty()) {
            throw new ResourceNotFoundException("События не найдены");
        }

        return events.stream()
                .map(eventDao::toDto)
                .collect(Collectors.toList());
    }

    private boolean isAgeRestrictionSatisfied(Restrictions eventRestriction, Restrictions userRestriction) {
        if (eventRestriction == null || eventRestriction == Restrictions.ANYONE) {
            return true;
        }
        if (userRestriction == null) {
            return false;
        }

        int eventAge = Integer.parseInt(eventRestriction.getAgeNumber());
        int userAge = Integer.parseInt(userRestriction.getAgeNumber());

        return userAge >= eventAge;
    }
}
