package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.JoinRequest;
import be.kdg.konnectandgo.domain.JoinRequestStatus;
import be.kdg.konnectandgo.domain.TravelGroup;
import be.kdg.konnectandgo.domain.User;
import be.kdg.konnectandgo.repository.JoinRequestRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class JoinRequestService {
    private final JoinRequestRepository joinRequestRepository;

    public JoinRequestService(JoinRequestRepository joinRequestRepository) {
        this.joinRequestRepository = joinRequestRepository;
    }

    /**
     * Find a join request by travel group and requester
     */
    public Optional<JoinRequest> findByTravelGroupAndRequester(TravelGroup travelGroup, User requester) {
        return joinRequestRepository.findByTravelGroupAndRequester(travelGroup, requester);
    }

    /**
     * Create a new join request
     */
    public JoinRequest createJoinRequest(TravelGroup travelGroup, User requester) {
        JoinRequest request = new JoinRequest(travelGroup, requester);
        return joinRequestRepository.save(request);
    }

    /**
     * Find all pending requests for a travel group
     */
    public List<JoinRequest> findPendingRequestsByTravelGroup(TravelGroup travelGroup) {
        return joinRequestRepository.findByTravelGroupAndStatus(travelGroup, JoinRequestStatus.PENDING);
    }

    /**
     * Find all requests for a travel group
     */
    public List<JoinRequest> findByTravelGroup(TravelGroup travelGroup) {
        return joinRequestRepository.findByTravelGroup(travelGroup);
    }

    /**
     * Find a join request by ID
     */
    public Optional<JoinRequest> findById(Long requestId) {
        return joinRequestRepository.findById(requestId);
    }

    /**
     * Accept a join request
     */
    public void acceptRequest(JoinRequest request) {
        request.setStatus(JoinRequestStatus.ACCEPTED);
        request.setRespondedAt(LocalDateTime.now());
        joinRequestRepository.save(request);
    }

    /**
     * Reject a join request
     */
    public void rejectRequest(JoinRequest request) {
        request.setStatus(JoinRequestStatus.REJECTED);
        request.setRespondedAt(LocalDateTime.now());
        joinRequestRepository.save(request);
    }

    /**
     * Delete all join requests for a travel group
     */
    public void deleteAllByTravelGroup(List<JoinRequest> joinRequests) {
        joinRequestRepository.deleteAll(joinRequests);
    }
}

