package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.Event;
import be.kdg.konnectandgo.domain.EventType;
import be.kdg.konnectandgo.domain.Location;
import be.kdg.konnectandgo.repository.EventRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test")
class EventServiceUnitTest {

    @Autowired
    private EventService sut;

    @MockitoBean
    private EventRepository eventRepository;

    @Test
    void shouldReturnFalseWhenDecliningNonExistentEvent() {
        // Arrange
        given(eventRepository.findById(9999L)).willReturn(Optional.empty());

        // Act
        var result = sut.declineEvent(9999L);

        // Assert
        assertFalse(result);
        verify(eventRepository, never()).deleteById(any());
    }

    @Test
    void shouldDeclineEventAndDeleteIt() {
        // Arrange
        var event = new Event(EventType.LECTURE, "Host", "Desc", new Location("Addr", 51.2, 4.4), null,
                java.time.LocalDateTime.now().plusDays(1),
                java.time.LocalDateTime.now().plusDays(1).plusHours(2));
        given(eventRepository.findById(678L)).willReturn(Optional.of(event));

        // Act
        var result = sut.declineEvent(678L);

        // Assert
        assertTrue(result);
        verify(eventRepository).deleteById(678L);
    }

    @Test
    void shouldUpdateEventAndSetVerifiedToFalse() {
        // Arrange
        var event = new Event(EventType.LECTURE, "OldHost", "OldDesc", new Location("OldAddr", 51.2, 4.4), null,
                java.time.LocalDateTime.now().plusDays(1),
                java.time.LocalDateTime.now().plusDays(1).plusHours(2));
        event.setVerified(true);
        given(eventRepository.findById(678L)).willReturn(Optional.of(event));
        given(eventRepository.save(any())).willAnswer(inv -> inv.getArgument(0));

        // Act
        sut.updateEvent(678L, EventType.PARTY, "NewHost", "NewDesc", new Location("NewAddr", 51.3, 4.5));

        // Assert
        ArgumentCaptor<Event> captor = ArgumentCaptor.forClass(Event.class);
        verify(eventRepository).save(captor.capture());
        assertFalse(captor.getValue().isVerified());
        assertEquals(EventType.PARTY, captor.getValue().getEventType());
    }

    @Test
    void shouldReturnFalseWhenVerifyingNonExistentEvent() {
        // Arrange
        given(eventRepository.findById(9999L)).willReturn(Optional.empty());

        // Act
        var result = sut.updateEventVerification(9999L);

        // Assert
        assertFalse(result);
        verify(eventRepository, never()).save(any());
    }

}
