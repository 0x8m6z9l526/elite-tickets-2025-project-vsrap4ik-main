package ru.mirea.elitetickets2025.dao;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.mirea.elitetickets2025.dto.EventDto;
import ru.mirea.elitetickets2025.dto.TierInfoDto;
import ru.mirea.elitetickets2025.entities.Event;
import ru.mirea.elitetickets2025.entities.EventTierInfo;
import ru.mirea.elitetickets2025.entities.TicketTier;
import ru.mirea.elitetickets2025.repositories.EventRepository;
import ru.mirea.elitetickets2025.repositories.EventTierInfoRepository;
import ru.mirea.elitetickets2025.repositories.TicketTierRepository;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class EventDao {

    private final EventRepository eventRepository;
    private final EventTierInfoRepository eventTierInfoRepository;
    private final TicketTierRepository ticketTierRepository;

    public Optional<Event> findById(Integer id) {
        return eventRepository.findById(id);
    }

    public List<Event> findUpcomingEventsByCity(String city) {
        return eventRepository.findUpcomingEventsByCity(Instant.now(), city);
    }

    public List<Event> findAllUpcomingEvents() {
        return eventRepository.findAllUpcomingEvents(Instant.now());
    }

    public Event save(Event event) {
        return eventRepository.save(event);
    }

    public List<EventTierInfo> findTierInfoByEventId(Integer eventId) {
        return eventTierInfoRepository.findByEventId(eventId);
    }

    public Optional<EventTierInfo> findTierInfo(Integer eventId, Integer tierId) {
        return eventTierInfoRepository.findByEventIdAndTierId(eventId, tierId);
    }

    public Optional<TicketTier> findTicketTierById(Integer tierId) {
        return ticketTierRepository.findById(tierId);
    }

    public EventDto toDto(Event event) {
        EventDto dto = new EventDto();
        dto.setEventId(event.getId());
        dto.setTitle(event.getTitle());
        dto.setStartTime(event.getStartTime());
        dto.setAddressName(event.getAddress() != null ? event.getAddress().getAddressName() : null);

        List<TierInfoDto> tiers = new ArrayList<>();
        List<EventTierInfo> tierInfos = findTierInfoByEventId(event.getId());
        for (EventTierInfo tierInfo : tierInfos) {
            TierInfoDto tierDto = new TierInfoDto();
            tierDto.setTierId(tierInfo.getId().getTicketTierId());
            tierDto.setPrice(tierInfo.getPrice());
            tierDto.setTierDesc(tierInfo.getTierDesc());

            Optional<TicketTier> ticketTier = findTicketTierById(tierInfo.getId().getTicketTierId());
            ticketTier.ifPresent(tt -> tierDto.setTierTitle(tt.getTierTitle()));

            tiers.add(tierDto);
        }
        dto.setTiers(tiers);

        return dto;
    }
}

