package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.TestHelper;
import be.kdg.konnectandgo.domain.EventType;
import be.kdg.konnectandgo.domain.Location;
import be.kdg.konnectandgo.repository.EventRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class EventServiceTest {

    @Autowired
    private EventService sut;

    @Autowired
    private TestHelper testHelper;

    @Autowired
    private EventRepository eventRepository;

    @Test
    void shouldCreateEvent() {
        // Arrange
        var location = new Location("Campus Square", 51.2, 4.4);

        // Act
        var event = sut.createEvent(EventType.LECTURE, "KdG", "Guest Lecture", location, null,
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(1).plusHours(2));

        // Assert
        assertNotNull(event.getEventId());
        assertEquals(EventType.LECTURE, event.getEventType());
        assertEquals("KdG", event.getHostedBy());
        assertEquals("Guest Lecture", event.getDescription());
        assertFalse(event.isVerified());
        assertTrue(eventRepository.findById(event.getEventId()).isPresent());
    }

    @Test
    void shouldGetAllEvents() {
        // Arrange
        testHelper.createEvent(EventType.LECTURE, "KdG", "Lecture", null, false);
        testHelper.createEvent(EventType.PARTY, "Social", "Party", null, false);

        // Act
        var events = sut.getAllEvents();

        // Assert
        assertEquals(2, events.size());
    }

    @Test
    void shouldGetVerifiedEvents() {
        // Arrange
        testHelper.createEvent(EventType.LECTURE, "KdG", "Verified", null, true);
        testHelper.createEvent(EventType.PARTY, "Social", "Unverified", null, false);

        // Act
        var verifiedEvents = sut.getVerifiedEvents();

        // Assert
        assertEquals(1, verifiedEvents.size());
        assertTrue(verifiedEvents.getFirst().isVerified());
    }

    @Test
    void shouldUpdateEvent() {
        // Arrange
        var event = testHelper.createEvent(EventType.LECTURE, "OldHost", "Old Description", null, false);
        var newLocation = new Location("New Address", 51.3, 4.5);

        // Act
        var result = sut.updateEvent(event.getEventId(), EventType.PARTY, "NewHost", "New Description", newLocation);

        // Assert
        assertTrue(result);
        var updated = eventRepository.findById(event.getEventId()).orElseThrow();
        assertEquals(EventType.PARTY, updated.getEventType());
        assertEquals("NewHost", updated.getHostedBy());
        assertEquals("New Description", updated.getDescription());
        assertFalse(updated.isVerified());
    }

    @Test
    void shouldReturnFalseWhenUpdatingNonExistentEvent() {
        // Arrange

        // Act
        var result = sut.updateEvent(9999L, EventType.LECTURE, "Host", "Desc", new Location("Addr", 51.2, 4.4));

        // Assert
        assertFalse(result);
    }

    @Test
    void shouldDeleteEventById() {
        // Arrange
        var event = testHelper.createEvent(EventType.OTHER, "Host", "To Be Deleted", null, false);

        // Act
        sut.deleteEventById(event.getEventId());

        // Assert
        assertTrue(eventRepository.findById(event.getEventId()).isEmpty());
    }

    @Test
    void shouldVerifyEvent() {
        // Arrange
        var event = testHelper.createEvent(EventType.COUNCIL, "Council", "Meeting", null, false);

        // Act
        var result = sut.updateEventVerification(event.getEventId());

        // Assert
        assertTrue(result);
        var verified = eventRepository.findById(event.getEventId()).orElseThrow();
        assertTrue(verified.isVerified());
    }

    @AfterEach
    void cleanUp() {
        testHelper.cleanUp();
    }
}
