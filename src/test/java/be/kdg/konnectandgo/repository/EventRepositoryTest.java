package be.kdg.konnectandgo.repository;

import be.kdg.konnectandgo.TestHelper;
import be.kdg.konnectandgo.domain.EventType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class EventRepositoryTest {

    @Autowired
    private EventRepository sut;

    @Autowired
    private TestHelper testHelper;

    @Test
    void shouldFindVerifiedAndNotFinishedEvents() {
        // Arrange
        testHelper.createEvent(EventType.LECTURE, "KdG", "Verified Event", null, true);
        testHelper.createEvent(EventType.PARTY, "Social", "Unverified Event", null, false);

        // Act
        var verifiedEvents = sut.findAllByVerifiedTrueAndFinishedFalse();

        // Assert
        assertEquals(1, verifiedEvents.size());
        assertTrue(verifiedEvents.getFirst().isVerified());
    }

    @Test
    void shouldNotReturnFinishedEvents() {
        // Arrange
        var event = testHelper.createEvent(EventType.LECTURE, "KdG", "Old Event", null, true);
        event.setFinished(true);
        sut.save(event);

        // Act
        var activeVerifiedEvents = sut.findAllByVerifiedTrueAndFinishedFalse();

        // Assert
        assertTrue(activeVerifiedEvents.isEmpty());
    }

    @Test
    void shouldFindEventsByOwnerId() {
        // Arrange
        testHelper.createEvent(EventType.LECTURE, "KdG", "My Event", "owner-123", false);
        testHelper.createEvent(EventType.PARTY, "Social", "Other Event", "owner-456", false);

        // Act
        var ownerEvents = sut.findAllByOwnerIdAndFinishedFalse("owner-123");

        // Assert
        assertEquals(1, ownerEvents.size());
        assertEquals("owner-123", ownerEvents.getFirst().getOwnerId());
    }

    @Test
    void shouldFindEventsByHostedBy() {
        // Arrange
        testHelper.createEvent(EventType.LECTURE, "KdG", "KdG Lecture", null, false);
        testHelper.createEvent(EventType.COUNCIL, "Student Council", "Council Meeting", null, false);

        // Act
        var kdgEvents = sut.findAllByHostedBy("KdG");

        // Assert
        assertEquals(1, kdgEvents.size());
        assertEquals("KdG", kdgEvents.getFirst().getHostedBy());
    }

    @Test
    void shouldFindEventsEndedBeforeGivenTime() {
        // Arrange
        var location = new be.kdg.konnectandgo.domain.Location("Addr", 51.2, 4.4);
        var pastEvent = new be.kdg.konnectandgo.domain.Event(
                EventType.OTHER, "Host", "Past Event", location, null,
                LocalDateTime.now().minusDays(2),
                LocalDateTime.now().minusDays(1));
        sut.save(pastEvent);
        testHelper.createEvent(EventType.LECTURE, "KdG", "Future Event", null, false);

        // Act
        var expiredEvents = sut.findAllByEndTimeBeforeAndFinishedFalse(LocalDateTime.now());

        // Assert
        assertEquals(1, expiredEvents.size());
        assertEquals("Past Event", expiredEvents.getFirst().getDescription());
    }

    @AfterEach
    void cleanUp() {
        testHelper.cleanUp();
    }
}
