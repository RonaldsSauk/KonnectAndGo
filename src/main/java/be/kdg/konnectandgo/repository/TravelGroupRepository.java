package be.kdg.konnectandgo.repository;

import be.kdg.konnectandgo.domain.Event;
import be.kdg.konnectandgo.domain.TransportType;
import be.kdg.konnectandgo.domain.TravelGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface TravelGroupRepository extends JpaRepository<TravelGroup, Long> {

    @Query("SELECT DISTINCT g FROM TravelGroup g " +
           "LEFT JOIN FETCH g.members m " +
           "LEFT JOIN FETCH m.user " +
           "LEFT JOIN FETCH g.host " +
           "LEFT JOIN FETCH g.groupChat " +
           "LEFT JOIN FETCH g.startEvent " +
           "LEFT JOIN FETCH g.destEvent " +
           "WHERE (:transportType IS NULL OR g.transportType = :transportType) " +
           "AND (:startEvent IS NULL OR g.startEvent = :startEvent) " +
           "AND (:destEvent IS NULL OR g.destEvent = :destEvent)")
    List<TravelGroup> findFiltered(@Param("startEvent") Event startEvent,
                                   @Param("destEvent") Event destEvent,
                                   @Param("transportType") TransportType transportType);

    @Query("SELECT DISTINCT g FROM TravelGroup g " +
           "LEFT JOIN FETCH g.members m " +
           "LEFT JOIN FETCH m.user " +
           "LEFT JOIN FETCH g.host " +
           "LEFT JOIN FETCH g.groupChat " +
           "LEFT JOIN FETCH g.startEvent " +
           "LEFT JOIN FETCH g.destEvent")
    List<TravelGroup> findAllWithDetails();

    @Query("SELECT DISTINCT g FROM TravelGroup g " +
           "LEFT JOIN FETCH g.members m " +
           "LEFT JOIN FETCH m.user " +
           "LEFT JOIN FETCH g.host " +
           "WHERE g.host.userId = :userId")
    List<TravelGroup> findByHostUserId(@Param("userId") Long userId);

    List<TravelGroup> getTravelGroupsByStartEventAndTransportType(Event startEvent, TransportType transportType);

    boolean existsTravelGroupByStartEventAndTransportType(Event startEvent, TransportType transportType);

    boolean existsTravelGroupByStartEventAndDestEventAndDepartureTimeAndTransportType(Event startEvent, Event destEvent, LocalDateTime departureTime, TransportType transportType);

    @Query("SELECT DISTINCT g FROM TravelGroup g " +
           "JOIN g.members m " +
           "LEFT JOIN FETCH g.members m2 " +
           "LEFT JOIN FETCH m2.user " +
           "LEFT JOIN FETCH g.host " +
           "WHERE m.user.userId = :userId AND g.host.userId <> :userId")
    List<TravelGroup> findJoinedByUserId(@Param("userId") Long userId);

    @Query("SELECT DISTINCT g FROM TravelGroup g " +
           "LEFT JOIN FETCH g.members m " +
           "LEFT JOIN FETCH m.user " +
           "LEFT JOIN FETCH g.host " +
           "LEFT JOIN FETCH g.event")
    List<TravelGroup> findAllWithDetails();
    boolean existsByStartEventAndDestEventAndDepartureTimeAndTransportType(
            Event startEvent, Event destEvent, LocalDateTime departureTime, TransportType transportType);
}
