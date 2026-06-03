package be.kdg.konnectandgo;

import be.kdg.konnectandgo.domain.*;
import be.kdg.konnectandgo.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class TestHelper {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    public User createUser(String originalId, String email, UserRole role) {
        var user = new User(originalId, "First", "Last", LocalDate.of(2000, 1, 1), email, "Applied Informatics");
        user.setRole(role);
        userRepository.save(user);
        return user;
    }

    public Event createEvent(EventType eventType, String hostedBy, String description, String ownerId, boolean verified) {
        var location = new Location("Test Address", 51.2, 4.4);
        var event = new Event(eventType, hostedBy, description, location, ownerId,
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(1).plusHours(2));
        event.setVerified(verified);
        eventRepository.save(event);
        return event;
    }

    public void cleanUp() {
        reviewRepository.deleteAll();
        notificationRepository.deleteAll();
        eventRepository.deleteAll();
        userRepository.deleteAll();
    }
}
