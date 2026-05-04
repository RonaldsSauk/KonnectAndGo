package be.kdg.konnectandgo.repository;

import be.kdg.konnectandgo.domain.Event;
import be.kdg.konnectandgo.domain.TransportType;
import be.kdg.konnectandgo.domain.TravelGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TravelGroupRepository extends JpaRepository<TravelGroup, Long> {

    @Query("SELECT DISTINCT g FROM TravelGroup g " +
           "LEFT JOIN FETCH g.members m " +
           "LEFT JOIN FETCH m.user " +
           "LEFT JOIN FETCH g.host " +
           "LEFT JOIN FETCH g.groupChat " +
           "WHERE g.endAddress = :endAddress AND g.transportType = :transportType")
    List<TravelGroup> findByEndAddressAndTransportType(@Param("endAddress") String endAddress,
                                                        @Param("transportType") TransportType transportType);


    @Query("SELECT DISTINCT g FROM TravelGroup g " +
           "LEFT JOIN FETCH g.members m " +
           "LEFT JOIN FETCH m.user " +
           "LEFT JOIN FETCH g.host " +
           "LEFT JOIN FETCH g.groupChat " +
           "WHERE g.event = :event AND g.transportType = :transportType")
    List<TravelGroup> findByEventAndTransportType(@Param("event") Event event,
                                                   @Param("transportType") TransportType transportType);

    @Query("SELECT DISTINCT g FROM TravelGroup g " +
           "LEFT JOIN FETCH g.members m " +
           "LEFT JOIN FETCH m.user " +
           "LEFT JOIN FETCH g.host " +
           "LEFT JOIN FETCH g.groupChat " +
           "WHERE g.startAddress = :startAddress AND g.transportType = :transportType")
    List<TravelGroup> findByStartAddressAndTransportType(@Param("startAddress") String startAddress,
                                                          @Param("transportType") TransportType transportType);

    @Query("SELECT DISTINCT g FROM TravelGroup g " +
           "LEFT JOIN FETCH g.members m " +
           "LEFT JOIN FETCH m.user " +
           "LEFT JOIN FETCH g.host " +
           "LEFT JOIN FETCH g.groupChat " +
           "WHERE g.host.userId = :userId")
    List<TravelGroup> findByHostUserId(@Param("userId") Long userId);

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
}
