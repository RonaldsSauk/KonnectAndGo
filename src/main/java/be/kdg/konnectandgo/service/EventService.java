package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.Event;
import be.kdg.konnectandgo.domain.EventType;
import be.kdg.konnectandgo.domain.Location;
import be.kdg.konnectandgo.domain.TravelGroup;
import be.kdg.konnectandgo.repository.EventRepository;
import be.kdg.konnectandgo.repository.TravelGroupRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final TravelGroupRepository travelGroupRepository;

    public EventService(EventRepository eventRepository, TravelGroupRepository travelGroupRepository) {
        this.eventRepository = eventRepository;
        this.travelGroupRepository = travelGroupRepository;
    }

    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    public List<Event> getVerifiedEvents() {
        return eventRepository.findAllByVerifiedTrueAndFinishedFalse();
    }

    public List<Event> getEventsByHost(String hostedBy) {
        return eventRepository.findAllByHostedBy(hostedBy);
    }

    public List<Event> getEventsByOwner(String ownerId) {
        return eventRepository.findAllByOwnerIdAndFinishedFalse(ownerId);
    }

    public Optional<Event> getEventById(Long eventId) {
        return eventRepository.findById(eventId);
    }

    public Event createEvent(EventType eventType, String hostedBy, String description, Location location, String ownerId, LocalDateTime startTime, LocalDateTime endTime) {
        var event = new Event(eventType, hostedBy, description, location, ownerId, startTime, endTime);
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
        var event = eventRepository.findById(eventId);
        if (event.isPresent()) {
            var travelGroups = travelGroupRepository.findByEventRegardlessOfDirection(eventId, null);
            for (TravelGroup group : travelGroups) {
                travelGroupRepository.delete(group);
            }
            eventRepository.deleteById(eventId);
        }
    }

    public void markExpiredEvents() {
        var expiredEvents = eventRepository.findAllByEndTimeBeforeAndFinishedFalse(LocalDateTime.now());
        for (Event event : expiredEvents) {
            event.setFinished(true);
            eventRepository.save(event);

            var relatedGroups = travelGroupRepository.findAllByEventRegardlessOfDirection(event.getEventId());
            for (TravelGroup group : relatedGroups) {
                group.setFinished(true);
                travelGroupRepository.save(group);
            }
        }
    }
}
