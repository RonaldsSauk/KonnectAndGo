package be.kdg.konnectandgo.repository;

import be.kdg.konnectandgo.domain.Event;
import be.kdg.konnectandgo.domain.TransportType;
import be.kdg.konnectandgo.domain.TravelGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TravelGroupRepository extends JpaRepository<TravelGroup, Long> {
    /**
     * Find all travel groups going to the same address with the same transport type.
     * Used when user selects a direct address destination.
     * Uses JOIN FETCH to eagerly load members and their user data.
     */
    @Query("SELECT DISTINCT g FROM TravelGroup g " +
           "LEFT JOIN FETCH g.members m " +
           "LEFT JOIN FETCH m.user " +
           "WHERE g.endAddress = :endAddress AND g.transportType = :transportType")
    List<TravelGroup> findByEndAddressAndTransportType(@Param("endAddress") String endAddress,
                                                        @Param("transportType") TransportType transportType);

    /**
     * Find all travel groups for a specific event with the same transport type.
     * Used when user selects an event destination.
     * Uses JOIN FETCH to eagerly load members and their user data.
     */
    @Query("SELECT DISTINCT g FROM TravelGroup g " +
           "LEFT JOIN FETCH g.members m " +
           "LEFT JOIN FETCH m.user " +
           "WHERE g.event = :event AND g.transportType = :transportType")
    List<TravelGroup> findByEventAndTransportType(@Param("event") Event event,
                                                   @Param("transportType") TransportType transportType);
}
