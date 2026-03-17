package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.*;
import be.kdg.konnectandgo.repository.EventRepository;
import be.kdg.konnectandgo.repository.JoinRequestRepository;
import be.kdg.konnectandgo.repository.TravelGroupRepository;
import be.kdg.konnectandgo.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class TravelGroupService {

    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final TravelGroupRepository travelGroupRepository;
    private final JoinRequestRepository joinRequestRepository;

    public TravelGroupService(UserRepository userRepository, EventRepository eventRepository,
                            TravelGroupRepository travelGroupRepository, JoinRequestRepository joinRequestRepository) {
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
        this.travelGroupRepository = travelGroupRepository;
        this.joinRequestRepository = joinRequestRepository;
    }

    /**
     * Find all travel groups going to a specific address with a specific transport type.
     * DECISION: Uses direct address matching. If user selected a direct address destination,
     * this queries all groups going to that same address with the same transport mode.
     */
    public List<TravelGroup> getGroupsByAddressAndTransport(String address, TransportType transportType) {
        return travelGroupRepository.findByEndAddressAndTransportType(address, transportType);
    }

    /**
     * Find all travel groups for a specific event with a specific transport type.
     * DECISION: Uses event matching. If user selected an event destination,
     * this queries all groups going to that event with the same transport mode.
     */
    public List<TravelGroup> getGroupsByEventAndTransport(Long eventId, TransportType transportType) {
        Event event = eventRepository.findById(eventId)
            .orElseThrow(() -> new IllegalArgumentException("Event not found: " + eventId));
        return travelGroupRepository.findByEventAndTransportType(event, transportType);
    }

    /**
     * Find all groups hosted by a specific user.
     */
    public List<TravelGroup> getGroupsHostedByUser(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        // Get all groups where this user is the host
        List<TravelGroup> allGroups = travelGroupRepository.findAll();
        return allGroups.stream()
            .filter(group -> group.getHost() != null && group.getHost().getUserId().equals(userId))
            .toList();
    }

    /**
     * Get a travel group by ID.
     */
    public Optional<TravelGroup> getTravelGroupById(Long groupId) {
        return travelGroupRepository.findById(groupId);
    }

    /**
     * Create a new travel group.
     * DECISION: Creates a group without a chat initially. Chat creation is handled separately
     * since ChatService requires the group ID (which we don't have until it's saved).
     * The creator automatically becomes the first member.
     */
    public TravelGroup createTravelGroupForAddress(String startAddress, String endAddress,
                                                   TransportType transportType, User creator) {
        TravelGroup group = new TravelGroup();
        group.setStartAddress(startAddress);
        group.setEndAddress(endAddress);
        group.setTransportType(transportType);
        group.setCo2Usage(getCo2UsageForTransport(transportType));
        group.setHost(creator);  // Set the host to the creator

        // Save the group first (without chat)
        TravelGroup savedGroup = travelGroupRepository.save(group);

        // Add creator as first member
        savedGroup.addMember(creator);
        return travelGroupRepository.save(savedGroup);
    }

    /**
     * Create a new travel group for an event.
     * Similar to address-based groups but associated with an event.
     */
    public TravelGroup createTravelGroupForEvent(Event event, TransportType transportType, User creator) {
        TravelGroup group = new TravelGroup();
        group.setEvent(event);
        group.setEndAddress(event.getAddress());
        group.setTransportType(transportType);
        group.setCo2Usage(getCo2UsageForTransport(transportType));
        group.setHost(creator);  // Set the host to the creator

        // Save and add creator
        TravelGroup savedGroup = travelGroupRepository.save(group);
        savedGroup.addMember(creator);
        return travelGroupRepository.save(savedGroup);
    }

    /**
     * Add a user to an existing travel group.
     * DECISION: Adds user as a member and joins them to the group's chat if one exists.
     */
    public void joinGroup(Long groupId, Long userId) {
        TravelGroup group = travelGroupRepository.findById(groupId)
            .orElseThrow(() -> new IllegalArgumentException("Group not found: " + groupId));
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        // Add to group
        group.addMember(user);

        // Add to group chat if it exists
        if (group.getGroupChat() != null) {
            user.joinChat(group.getGroupChat());
        }

        travelGroupRepository.save(group);
        userRepository.save(user);
    }

    /**
     * Remove a user from a travel group.
     */
    public void leaveGroup(Long groupId, Long userId) {
        TravelGroup group = travelGroupRepository.findById(groupId)
            .orElseThrow(() -> new IllegalArgumentException("Group not found: " + groupId));
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        group.removeMember(user);

        // Remove from group chat if it exists
        if (group.getGroupChat() != null) {
            user.leaveChat(group.getGroupChat());
        }

        travelGroupRepository.save(group);
        userRepository.save(user);
    }

    /**
     * Calculate total CO2 for a trip based on distance and group size.
     */
    public Double calculateTripCO2(Long groupId, Double distanceKm) {
        TravelGroup group = travelGroupRepository.findById(groupId)
            .orElseThrow(() -> new IllegalArgumentException("Group not found: " + groupId));

        int groupSize = group.getMembers().size();
        return group.calculateGroupCO2(distanceKm, groupSize);
    }

    /**
     * Get average group size across all groups.
     */
    public Double getAverageGroupSize() {
        List<TravelGroup> allGroups = travelGroupRepository.findAll();
        if (allGroups.isEmpty()) {
            return 0.0;
        }
        return allGroups.stream()
            .mapToInt(g -> g.getMembers().size())
            .average()
            .orElse(0.0);
    }

    /**
     * Save a travel group to the database.
     */
    public TravelGroup save(TravelGroup group) {
        return travelGroupRepository.save(group);
    }

    /**
     * Get the most popular transport type.
     */
    public TransportType getMostPopularTransport() {
        List<TravelGroup> allGroups = travelGroupRepository.findAll();
        return allGroups.stream()
            .map(TravelGroup::getTransportType)
            .reduce((a, b) -> a)
            .orElse(null);
    }

    /**
     * Get peak travel times (placeholder implementation).
     */
    public Map<String, Integer> getPeakTravelTimes() {
        return Map.of();
    }

    /**
     * Helper method to get CO2 usage for different transport types.
     * DECISION: Hard-coded values based on environmental data.
     * Format: kg CO2 per km per person
     */
    private double getCo2UsageForTransport(TransportType transportType) {
        return switch(transportType) {
            case CAR -> 0.25;      // Car: 250g per km
            case TRAM -> 0.06;     // Tram: 60g per km
            case BUS -> 0.06;      // Bus: 60g per km
            case TRAIN -> 0.05;    // Train: 50g per km
            case BICYCLE -> 0.0;   // Bicycle: 0g
            case WALK -> 0.0;      // Walking: 0g
        };
    }

    /**
     * Cancel and disband a travel group.
     * - Deletes all join requests associated with the group
     * - Clears all members from the group
     * - Deletes the group from the database
     */
    public void cancelGroup(Long groupId) {
        TravelGroup group = travelGroupRepository.findById(groupId)
            .orElseThrow(() -> new IllegalArgumentException("Group not found: " + groupId));

        // Delete all join requests first (to avoid foreign key constraint violations)
        List<JoinRequest> joinRequests = joinRequestRepository.findByTravelGroup(group);
        joinRequestRepository.deleteAll(joinRequests);

        // Clear all members from the group
        group.getMembers().clear();

        // Delete the group from database
        travelGroupRepository.delete(group);
    }
}
