package be.kdg.konnectandgo.controller.api;

import be.kdg.konnectandgo.controller.api.dto.*;
import be.kdg.konnectandgo.security.ModeratorOnly;
import be.kdg.konnectandgo.service.EventService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.http.HttpStatus.CREATED;

@RestController
@RequestMapping("/api/events")
public class EventApiController {

    private final EventService eventService;
    private final EventMapper eventMapper;

    public EventApiController(EventService eventService, EventMapper eventMapper) {
        this.eventService = eventService;
        this.eventMapper = eventMapper;
    }

    @GetMapping("{eventId}")
    public ResponseEntity<EventDto> getOneEvent(@PathVariable long eventId) {
        var event = eventService.getEventById(eventId);

        return event
                .map(e -> ResponseEntity.ok(eventMapper.toEventDto(e)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<EventDto>> getAllEvents() {
        var events = eventService.getAllEvents();

        if (events.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(
                events.stream()
                        .map(eventMapper::toEventDto)
                        .toList()
        );
    }

    @PostMapping
    public ResponseEntity<EventDto> createEvent(
            @RequestBody @Valid NewEventDto dto,
            @AuthenticationPrincipal OidcUser oidcUser) {

        String ownerId = oidcUser != null ? oidcUser.getSubject() : null;

        var createdEvent = eventService.createEvent(
                dto.eventType(),
                dto.hostedBy(),
                dto.description(),
                dto.location(),
                ownerId,
                dto.startTime(),
                dto.endTime()
        );

        return new ResponseEntity<>(
                eventMapper.toEventDto(createdEvent),
                CREATED
        );
    }

    @ModeratorOnly
    @PatchMapping("{eventId}")
    public ResponseEntity<Void> updateEvent(
            @PathVariable long eventId,
            @RequestBody @Valid UpdateEventDto dto) {

        if (eventService.updateEvent(
                eventId,
                dto.eventType(),
                dto.hostedBy(),
                dto.description(),
                dto.location())) {

            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @ModeratorOnly
    @PatchMapping("{eventId}/verify")
    public ResponseEntity<Void> verifyEvent(@PathVariable long eventId) {

        if (eventService.updateEventVerification(eventId)) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @ModeratorOnly
    @PatchMapping("{eventId}/decline")
    public ResponseEntity<Void> declineEvent(@PathVariable long eventId) {

        if (eventService.declineEvent(eventId)) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @ModeratorOnly
    @DeleteMapping("{eventId}")
    public ResponseEntity<Void> deleteEvent(@PathVariable long eventId) {

        var event = eventService.getEventById(eventId);

        if (event.isPresent()) {
            eventService.deleteEventById(eventId);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("{eventId}/edit")
    public ResponseEntity<Void> updateOwnEvent(
            @PathVariable long eventId,
            @RequestBody @Valid UpdateEventDto dto,
            @AuthenticationPrincipal OidcUser oidcUser) {

        var event = eventService.getEventById(eventId);
        if (event.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        var e = event.get();
        String userId = oidcUser != null ? oidcUser.getSubject() : null;
        if (userId == null || !e.getOwnerId().equals(userId)) {
            return ResponseEntity.status(403).build();
        }

        if (eventService.updateEvent(
                eventId,
                dto.eventType(),
                dto.hostedBy(),
                dto.description(),
                dto.location())) {

            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("{eventId}/delete")
    public ResponseEntity<Void> deleteOwnEvent(
            @PathVariable long eventId,
            @AuthenticationPrincipal OidcUser oidcUser) {

        var event = eventService.getEventById(eventId);
        if (event.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        var e = event.get();
        String userId = oidcUser != null ? oidcUser.getSubject() : null;
        if (userId == null || !e.getOwnerId().equals(userId)) {
            return ResponseEntity.status(403).build();
        }

        eventService.deleteEventById(eventId);
        return ResponseEntity.noContent().build();
    }
}