package ru.mirea.elitetickets2025.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mirea.elitetickets2025.dao.EventDao;
import ru.mirea.elitetickets2025.entities.Event;
import ru.mirea.elitetickets2025.exceptions.ResourceNotFoundException;
import ru.mirea.elitetickets2025.services.AdminService;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final EventDao eventDao;

    @Override
    @Transactional
    public Event createEvent(Event event) {
        return eventDao.save(event);
    }

    @Override
    @Transactional
    public Event updateEvent(Integer eventId, Event updatedEvent) {
        Event existingEvent = eventDao.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Событие не найдено: " + eventId));

        if (updatedEvent.getTitle() != null) {
            existingEvent.setTitle(updatedEvent.getTitle());
        }
        if (updatedEvent.getDescription() != null) {
            existingEvent.setDescription(updatedEvent.getDescription());
        }
        if (updatedEvent.getStartTime() != null) {
            existingEvent.setStartTime(updatedEvent.getStartTime());
        }
        if (updatedEvent.getEndTime() != null) {
            existingEvent.setEndTime(updatedEvent.getEndTime());
        }
        if (updatedEvent.getAgeRestriction() != null) {
            existingEvent.setAgeRestriction(updatedEvent.getAgeRestriction());
        }
        if (updatedEvent.getDocumentRequired() != null) {
            existingEvent.setDocumentRequired(updatedEvent.getDocumentRequired());
        }
        if (updatedEvent.getTicketLimit() != null) {
            existingEvent.setTicketLimit(updatedEvent.getTicketLimit());
        }

        return eventDao.save(existingEvent);
    }

    @Override
    @Transactional
    public void deleteEvent(Integer eventId) {
        Event event = eventDao.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Событие не найдено: " + eventId));

        // В реальном приложении нужна проверка на наличие проданных билетов
        // и соответствующая логика отмены
    }
}
