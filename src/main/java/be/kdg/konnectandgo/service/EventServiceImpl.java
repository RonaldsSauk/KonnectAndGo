package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.Event;
import be.kdg.konnectandgo.repository.EventRepository;
import be.kdg.konnectandgo.repository.TravelGroupRepository;

import java.util.List;

public class EventServiceImpl implements EventService{

    private final EventRepository eventRepository;
    private final TravelGroupRepository travelGroupRepository;

    public EventServiceImpl(EventRepository eventRepository, TravelGroupRepository travelGroupRepository) {
        this.eventRepository = eventRepository;
        this.travelGroupRepository = travelGroupRepository;
    }


    @Override
    public Event getEvent(Long EventId) {
        return null;
    }

    @Override
    public Event UpdateEvent(Long id, Event updatedEvent) {
        return null;
    }

    @Override
    public void deleteEvent(Long id) {

    }

    @Override
    public void verifyEvent(Long id) {

    }

    @Override
    public List<Event> getMostPopularEvents() {
        return List.of();
    }
}
