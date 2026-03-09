package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.Event;

import java.util.List;

public interface EventService {

    Event getEvent(Long EventId);
    Event UpdateEvent(Long id, Event updatedEvent);
    void deleteEvent(Long id);
    void verifyEvent(Long id);
    List<Event> getMostPopularEvents();
}
