package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.Event;
import be.kdg.konnectandgo.domain.EventType;
import be.kdg.konnectandgo.domain.Location;
import be.kdg.konnectandgo.domain.TravelGroup;
import be.kdg.konnectandgo.repository.EventRepository;
import be.kdg.konnectandgo.repository.TravelGroupRepository;
import be.kdg.konnectandgo.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final TravelGroupRepository travelGroupRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public EventService(EventRepository eventRepository, TravelGroupRepository travelGroupRepository,
                        UserRepository userRepository, NotificationService notificationService) {
        this.eventRepository = eventRepository;
        this.travelGroupRepository = travelGroupRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Event> getVerifiedEvents() {
        return eventRepository.findAllByVerifiedTrueAndFinishedFalse();
    }

    @Transactional(readOnly = true)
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

    public boolean declineEvent(Long eventId) {
        var eventOptional = eventRepository.findById(eventId);
        if (eventOptional.isEmpty()) {
            return false;
        }

        var event = eventOptional.get();
        userRepository.findByOriginalId(event.getOwnerId()).ifPresent(owner ->
                notificationService.createNotification(owner,
                        "Your event \"" + event.getDescription() + "\" was not approved."));

        eventRepository.deleteById(eventId);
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

        userRepository.findByOriginalId(event.getOwnerId()).ifPresent(owner ->
                notificationService.createNotification(owner,
                        "Your event \"" + event.getDescription() + "\" has been approved!"));

        return true;
    }

    @Transactional
    public void updateOwnEvent(long eventId, String ownerId, EventType eventType, String hostedBy, String description, Location location) {
        var event = eventRepository.findById(eventId)
                .orElseThrow(() -> new NoSuchElementException("Event not found: " + eventId));
        if (!event.getOwnerId().equals(ownerId)) {
            throw new IllegalStateException("Forbidden");
        }
        event.setEventType(eventType);
        event.setHostedBy(hostedBy);
        event.setDescription(description);
        event.setLocation(location);
        event.setVerified(false);
        eventRepository.save(event);
    }

    @Transactional
    public void deleteOwnEvent(long eventId, String ownerId) {
        var event = eventRepository.findById(eventId)
                .orElseThrow(() -> new NoSuchElementException("Event not found: " + eventId));
        if (!event.getOwnerId().equals(ownerId)) {
            throw new IllegalStateException("Forbidden");
        }
        var travelGroups = travelGroupRepository.findByEventRegardlessOfDirection(eventId, null);
        travelGroupRepository.deleteAll(travelGroups);
        eventRepository.deleteById(eventId);
    }

    public void deleteEventById(Long eventId) {
        var event = eventRepository.findById(eventId);
        if (event.isPresent()) {
            var travelGroups = travelGroupRepository.findByEventRegardlessOfDirection(eventId, null);
            travelGroupRepository.deleteAll(travelGroups);
            eventRepository.deleteById(eventId);
        }
    }

    // Groups going FROM an event stay active this many hours after the event ends
    private static final int FROM_GROUP_BUFFER_HOURS = 2;

    public void markExpiredEvents() {
        var expiredEvents = eventRepository.findAllByEndTimeBeforeAndFinishedFalse(LocalDateTime.now());
        for (Event event : expiredEvents) {
            event.setFinished(true);
            eventRepository.save(event);

            // Only finish groups traveling TO this event — groups leaving FROM it get a buffer
            var toGroups = travelGroupRepository.findUnfinishedByDestEventId(event.getEventId());
            for (TravelGroup group : toGroups) {
                group.setFinished(true);
                travelGroupRepository.save(group);
            }
        }
    }

    public void markExpiredFromGroups() {
        LocalDateTime threshold = LocalDateTime.now().minusHours(FROM_GROUP_BUFFER_HOURS);
        var fromGroups = travelGroupRepository.findUnfinishedFromGroupsPastBuffer(threshold);
        for (TravelGroup group : fromGroups) {
            group.setFinished(true);
            travelGroupRepository.save(group);
        }
    }
}
