package be.kdg.konnectandgo.repository;

import be.kdg.konnectandgo.domain.JoinRequest;
import be.kdg.konnectandgo.domain.JoinRequestStatus;
import be.kdg.konnectandgo.domain.TravelGroup;
import be.kdg.konnectandgo.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface JoinRequestRepository extends JpaRepository<JoinRequest, Long> {
    List<JoinRequest> findByTravelGroupAndStatus(TravelGroup travelGroup, JoinRequestStatus status);
    List<JoinRequest> findByTravelGroup(TravelGroup travelGroup);
    Optional<JoinRequest> findByTravelGroupAndRequester(TravelGroup travelGroup, User requester);
}

