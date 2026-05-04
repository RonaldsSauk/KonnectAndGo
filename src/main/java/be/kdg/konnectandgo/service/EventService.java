package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.Event;
import be.kdg.konnectandgo.domain.EventType;
import be.kdg.konnectandgo.domain.Location;
import be.kdg.konnectandgo.repository.EventRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EventService {

    private final EventRepository eventRepository;

    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    public List<Event> getVerifiedEvents() {
        return eventRepository.findAllByVerifiedTrue();
    }

    public List<Event> getEventsByHost(String hostedBy) {
        return eventRepository.findAllByHostedBy(hostedBy);
    }

    public List<Event> getEventsByOwner(String ownerId) {
        return eventRepository.findAllByOwnerId(ownerId);
    }

    public Optional<Event> getEventById(Long eventId) {
        return eventRepository.findById(eventId);
    }

    public Event createEvent(EventType eventType, String hostedBy, String description, Location location, String ownerId) {
        var event = new Event(eventType, hostedBy, description, location, ownerId);
        return eventRepository.save(event);
    }

    public boolean updateEvent(Long eventId, EventType eventType, String hostedBy, String description, Location location) {
        var eventOptional = eventRepository.findById(eventId);
        if (eventOptional.isEmpty()) {
            return false;
        }
        var event = eventOptional.get();
        event.setEventType(eventType);
        event.setHostedBy(hostedBy);
        event.setDescription(description);
        event.setLocation(location);
        event.setVerified(false); // by default if an event gets changed, then it needs to get verified again
        eventRepository.save(event);
        return true;
    }

    public boolean updateEventVerification(Long eventId) {
        var eventOptional = eventRepository.findById(eventId);
        if (eventOptional.isEmpty()) {
            return false;
        }

        var event = eventOptional.get();
        event.setVerified(true);
        eventRepository.save(event);
        return true;
    }

    public void deleteEventById(Long eventId) {
        eventRepository.deleteById(eventId);
    }
}
