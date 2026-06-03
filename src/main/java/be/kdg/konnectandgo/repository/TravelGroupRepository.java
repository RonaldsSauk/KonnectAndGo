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
           "AND (:destEvent IS NULL OR g.destEvent = :destEvent) " +
           "AND g.finished = false")
    List<TravelGroup> findFiltered(@Param("startEvent") Event startEvent,
                                   @Param("destEvent") Event destEvent,
                                   @Param("transportType") TransportType transportType);

    @Query("SELECT DISTINCT g FROM TravelGroup g " +
           "LEFT JOIN FETCH g.members m " +
           "LEFT JOIN FETCH m.user " +
           "LEFT JOIN FETCH g.host " +
           "LEFT JOIN FETCH g.groupChat " +
           "LEFT JOIN FETCH g.startEvent " +
           "LEFT JOIN FETCH g.destEvent " +
           "WHERE g.finished = false")
    List<TravelGroup> findAllWithDetails();

    @Query("SELECT DISTINCT g FROM TravelGroup g " +
           "LEFT JOIN FETCH g.members m " +
           "LEFT JOIN FETCH m.user " +
           "LEFT JOIN FETCH g.host " +
           "LEFT JOIN FETCH g.startEvent " +
           "LEFT JOIN FETCH g.destEvent")
    List<TravelGroup> findAllForAnalytics();

    @Query("SELECT DISTINCT g FROM TravelGroup g " +
           "LEFT JOIN FETCH g.members m " +
           "LEFT JOIN FETCH m.user " +
           "LEFT JOIN FETCH g.host " +
           "LEFT JOIN FETCH g.host.user " +
           "WHERE g.host.user.userId = :userId")
    List<TravelGroup> findByHostUserId(@Param("userId") Long userId);

    List<TravelGroup> getTravelGroupsByStartEventAndTransportType(Event startEvent, TransportType transportType);

    boolean existsTravelGroupByStartEventAndTransportType(Event startEvent, TransportType transportType);

    @Query("SELECT DISTINCT g FROM TravelGroup g " +
           "JOIN g.members m " +
           "LEFT JOIN FETCH g.members m2 " +
           "LEFT JOIN FETCH m2.user " +
           "LEFT JOIN FETCH g.host " +
           "LEFT JOIN FETCH g.host.user " +
           "WHERE m.user.userId = :userId AND g.host.user.userId <> :userId")
    List<TravelGroup> findJoinedByUserId(@Param("userId") Long userId);

    @Query("SELECT DISTINCT g FROM TravelGroup g " +
           "LEFT JOIN FETCH g.members m " +
           "LEFT JOIN FETCH m.user " +
           "LEFT JOIN FETCH g.host " +
           "LEFT JOIN FETCH g.groupChat " +
           "LEFT JOIN FETCH g.startEvent " +
           "LEFT JOIN FETCH g.destEvent " +
           "WHERE (g.startEvent.eventId = :eventId OR g.destEvent.eventId = :eventId) " +
           "AND (:transportType IS NULL OR g.transportType = :transportType) " +
           "AND g.finished = false")
    List<TravelGroup> findByEventRegardlessOfDirection(@Param("eventId") Long eventId,
                                                        @Param("transportType") TransportType transportType);

    @Query("SELECT DISTINCT g FROM TravelGroup g " +
           "LEFT JOIN FETCH g.members m " +
           "LEFT JOIN FETCH m.user " +
           "LEFT JOIN FETCH g.host " +
           "LEFT JOIN FETCH g.host.user " +
           "WHERE g.host.user.userId = :userId " +
           "AND g.finished = false")
    List<TravelGroup> findActiveByHostUserId(@Param("userId") Long userId);

    @Query("SELECT DISTINCT g FROM TravelGroup g " +
           "LEFT JOIN FETCH g.members m " +
           "LEFT JOIN FETCH m.user " +
           "LEFT JOIN FETCH g.host " +
           "LEFT JOIN FETCH g.groupChat " +
           "LEFT JOIN FETCH g.startEvent " +
           "LEFT JOIN FETCH g.destEvent " +
           "WHERE g.finished = true")
    List<TravelGroup> findAllFinished();

    @Query("SELECT DISTINCT g FROM TravelGroup g " +
           "LEFT JOIN FETCH g.members m " +
           "LEFT JOIN FETCH m.user " +
           "LEFT JOIN FETCH g.host " +
           "LEFT JOIN FETCH g.groupChat " +
           "LEFT JOIN FETCH g.startEvent " +
           "LEFT JOIN FETCH g.destEvent " +
           "WHERE (g.startEvent.eventId = :eventId OR g.destEvent.eventId = :eventId) " +
           "AND (:transportType IS NULL OR g.transportType = :transportType) " +
           "AND g.finished = true")
    List<TravelGroup> findFinishedByEventRegardlessOfDirection(@Param("eventId") Long eventId,
                                                               @Param("transportType") TransportType transportType);

    @Query("SELECT g FROM TravelGroup g " +
           "WHERE g.startEvent.eventId = :eventId OR g.destEvent.eventId = :eventId")
    List<TravelGroup> findAllByEventRegardlessOfDirection(@Param("eventId") Long eventId);

    @Query("SELECT g FROM TravelGroup g " +
           "WHERE g.destEvent.eventId = :eventId AND g.finished = false")
    List<TravelGroup> findUnfinishedByDestEventId(@Param("eventId") Long eventId);

    @Query("SELECT g FROM TravelGroup g " +
           "WHERE g.startEvent IS NOT NULL AND g.startEvent.endTime < :threshold AND g.finished = false")
    List<TravelGroup> findUnfinishedFromGroupsPastBuffer(@Param("threshold") LocalDateTime threshold);

    @Query("SELECT DISTINCT g FROM TravelGroup g " +
           "LEFT JOIN FETCH g.members m " +
           "LEFT JOIN FETCH m.user " +
           "LEFT JOIN FETCH g.host " +
           "LEFT JOIN FETCH g.host.user " +
           "LEFT JOIN FETCH g.startEvent " +
           "LEFT JOIN FETCH g.destEvent " +
           "WHERE g IN (SELECT DISTINCT tg FROM TravelGroup tg JOIN tg.members tm WHERE tm.user.userId = :userId) " +
           "AND g.finished = true")
    List<TravelGroup> findFinishedGroupsByMemberUserId(@Param("userId") Long userId);

}
