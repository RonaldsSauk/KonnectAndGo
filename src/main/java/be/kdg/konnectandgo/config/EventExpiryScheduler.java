package be.kdg.konnectandgo.config;

import be.kdg.konnectandgo.service.EventService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class EventExpiryScheduler {

    private final EventService eventService;

    public EventExpiryScheduler(EventService eventService) {
        this.eventService = eventService;
    }

    @Scheduled(fixedRate = 60000)
    public void expireEvents() {
        eventService.markExpiredEvents();
        eventService.markExpiredFromGroups();
    }
}
