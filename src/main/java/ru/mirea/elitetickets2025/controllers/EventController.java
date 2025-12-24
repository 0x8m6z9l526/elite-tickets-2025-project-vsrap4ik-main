package ru.mirea.elitetickets2025.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.mirea.elitetickets2025.dto.EventDto;
import ru.mirea.elitetickets2025.dto.SearchRequest;
import ru.mirea.elitetickets2025.dto.SearchResponse;
import ru.mirea.elitetickets2025.models.enums.Restrictions;
import ru.mirea.elitetickets2025.services.EventService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;

    @GetMapping("/search")
    public ResponseEntity<SearchResponse> searchEvents(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) LocalDate date,
            @RequestParam(required = false) Restrictions ageRestriction) {

        SearchRequest request = new SearchRequest(date, city, ageRestriction);
        SearchResponse response = eventService.searchEvents(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<EventDto>> getAllEvents() {
        List<EventDto> events = eventService.getAllUpcomingEvents();
        return ResponseEntity.ok(events);
    }

    @GetMapping("/{eventId}")
    public ResponseEntity<EventDto> getEvent(@PathVariable Integer eventId) {
        EventDto event = eventService.getEventById(eventId);
        return ResponseEntity.ok(event);
    }
}
