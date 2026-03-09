package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.Event;
import be.kdg.konnectandgo.repository.EventRepository;
import be.kdg.konnectandgo.repository.TravelGroupRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final TravelGroupRepository travelGroupRepository;

    public EventService(EventRepository eventRepository, TravelGroupRepository travelGroupRepository) {
        this.eventRepository = eventRepository;
        this.travelGroupRepository = travelGroupRepository;
    }


    public Event getEvent(Long eventId) {
        return null;
    }

    public Event UpdateEvent(Long id, Event updatedEvent) {
        return null;
    }

    public void deleteEvent(Long id) {

    }

    public void verifyEvent(Long id) {

    }

    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    public List<Event> getMostPopularEvents() {
        return List.of();
    }
}
