package be.kdg.konnectandgo.repository;

import be.kdg.konnectandgo.domain.Event;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository extends JpaRepository<Event, Long> {
}
