package be.kdg.konnectandgo.repository;

import be.kdg.konnectandgo.domain.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {
    List<Event> findAllByVerifiedTrue();
    List<Event> findAllByVerifiedTrueAndFinishedFalse();
    List<Event> findAllByHostedBy(String hostedBy);
    List<Event> findAllByOwnerId(String ownerId);
    List<Event> findAllByOwnerIdAndFinishedFalse(String ownerId);

    List<Event> findAllByEndTimeBeforeAndFinishedFalse(LocalDateTime now);
}
