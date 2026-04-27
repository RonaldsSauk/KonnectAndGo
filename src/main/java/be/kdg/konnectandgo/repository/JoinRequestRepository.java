package be.kdg.konnectandgo.repository;

import be.kdg.konnectandgo.domain.JoinRequest;
import be.kdg.konnectandgo.domain.JoinRequestStatus;
import be.kdg.konnectandgo.domain.TravelGroup;
import be.kdg.konnectandgo.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface JoinRequestRepository extends JpaRepository<JoinRequest, Long> {

    @Query("SELECT DISTINCT jr FROM JoinRequest jr " +
           "LEFT JOIN FETCH jr.travelGroup " +
           "LEFT JOIN FETCH jr.requester " +
           "WHERE jr.travelGroup = :travelGroup AND jr.status = :status")
    List<JoinRequest> findByTravelGroupAndStatus(@Param("travelGroup") TravelGroup travelGroup,
                                                  @Param("status") JoinRequestStatus status);

    @Query("SELECT DISTINCT jr FROM JoinRequest jr " +
           "LEFT JOIN FETCH jr.travelGroup " +
           "LEFT JOIN FETCH jr.requester " +
           "WHERE jr.travelGroup = :travelGroup")
    List<JoinRequest> findByTravelGroup(@Param("travelGroup") TravelGroup travelGroup);

    @Query("SELECT jr FROM JoinRequest jr " +
           "LEFT JOIN FETCH jr.travelGroup " +
           "LEFT JOIN FETCH jr.requester " +
           "WHERE jr.travelGroup = :travelGroup AND jr.requester = :requester")
    Optional<JoinRequest> findByTravelGroupAndRequester(@Param("travelGroup") TravelGroup travelGroup,
                                                        @Param("requester") User requester);

    @Query("SELECT jr FROM JoinRequest jr " +
           "LEFT JOIN FETCH jr.travelGroup " +
           "LEFT JOIN FETCH jr.requester " +
           "WHERE jr.joinRequestId = :id")
    Optional<JoinRequest> findById(@Param("id") Long id);

    @Modifying(clearAutomatically = true)
    @Query("DELETE FROM JoinRequest jr WHERE jr.requester.userId = :userId")
    void deleteByRequesterUserId(@Param("userId") Long userId);
}

