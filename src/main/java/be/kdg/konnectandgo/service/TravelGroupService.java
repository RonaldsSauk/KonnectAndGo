package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.*;
import be.kdg.konnectandgo.repository.EventRepository;
import be.kdg.konnectandgo.repository.GroupChatMemberRepository;
import be.kdg.konnectandgo.repository.GroupChatRepository;
import be.kdg.konnectandgo.repository.TravelGroupRepository;
import be.kdg.konnectandgo.repository.UserRepository;
import be.kdg.konnectandgo.service.dto.ServiceTravelGroupDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class TravelGroupService {

    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final TravelGroupRepository travelGroupRepository;
    private final JoinRequestService joinRequestService;
    private final GroupChatMemberRepository groupChatMemberRepository;
    private final GroupChatRepository groupChatRepository;
    private final EventService eventService;
    private final ChatService chatService;

    public TravelGroupService(UserRepository userRepository, EventRepository eventRepository,
                              TravelGroupRepository travelGroupRepository, JoinRequestService joinRequestService,
                              GroupChatMemberRepository groupChatMemberRepository, GroupChatRepository groupChatRepository, EventService eventService, ChatService chatService) {
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
        this.travelGroupRepository = travelGroupRepository;
        this.joinRequestService = joinRequestService;
        this.groupChatMemberRepository = groupChatMemberRepository;
        this.groupChatRepository = groupChatRepository;
        this.eventService = eventService;
        this.chatService = chatService;
    }


    public List<TravelGroup> getGroupsByAddressAndTransport(String address, TransportType transportType) {
        return travelGroupRepository.findByEndAddressAndTransportType(address, transportType);
    }


    public List<TravelGroup> getGroupsByEventAndTransport(Long eventId, TransportType transportType) {
        Event event = eventRepository.findById(eventId)
            .orElseThrow(() -> new IllegalArgumentException("Event not found: " + eventId));
        return travelGroupRepository.findByEventAndTransportType(event, transportType);
    }


    public List<TravelGroup> getGroupsHostedByUser(Long userId) {
        return travelGroupRepository.findByHostUserId(userId);
    }


    public Optional<TravelGroup> getTravelGroupById(Long groupId) {
        return travelGroupRepository.findById(groupId);
    }

    @Transactional
    public TravelGroup createTravelGroupForEvent(ServiceTravelGroupDto stgdto, Long userId) {
        // double check if user exists (by id)
        User creator = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        TravelGroup createdGroup = new TravelGroup();
        // check if at least one event is given
        var startEventOpt = eventService.getEventById(stgdto.startEventId());
        var destEventOpt = eventService.getEventById(stgdto.destEventId());

        if (startEventOpt.isEmpty() && destEventOpt.isEmpty()) {
            throw new IllegalArgumentException("At least one event must be provided");
        }

        // check if more groups are hosted for event/transport type
        if (travelGroupRepository.existsTravelGroupByStartEventAndDestEventAndDepartureTimeAndTransportType(
                startEventOpt.get(),
                destEventOpt.get(),
                stgdto.departureTime(),
                stgdto.transport()
        ))
        {
            throw new IllegalArgumentException("A group for this event and transport type already exists");
        }

        String chatTitle = stgdto.transport().toString();
        if(!startEventOpt.isEmpty())
            chatTitle+= " from " + startEventOpt.get().getDescription();
        if(!destEventOpt.isEmpty())
            chatTitle+= " to " + destEventOpt.get().getDescription();

        GroupChat groupChat = chatService.createAndLinkGroupChat(
                        createdGroup.getTravelGroupId(), chatTitle, stgdto.availableSeats(), stgdto.departureTime(), stgdto.notes())
                .orElseThrow(() -> new IllegalStateException("Failed to create group chat"));
        chatService.addMember(groupChat.getGroupChatId(), userId);


        createdGroup.setStartEvent(stgdto.startEventId() != null ? startEventOpt.get() : null);
        createdGroup.setDestEvent(stgdto.destEventId() != null ? destEventOpt.get() : null);
        createdGroup.setTransportType(stgdto.transport());
        createdGroup.setCo2Usage(getCo2UsageForTransport(stgdto.transport()));
        createdGroup.setHost(creator);


        TravelGroup savedGroup = travelGroupRepository.save(createdGroup);
        return travelGroupRepository.save(savedGroup);
    }


    @Transactional
    public void joinGroup(Long groupId, Long userId) {
        TravelGroup group = travelGroupRepository.findById(groupId)
            .orElseThrow(() -> new IllegalArgumentException("Group not found: " + groupId));
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        // If user is the host, directly add as member (they created the group)
        if (group.getHost().getUserId().equals(userId)) {
            group.addMember(user);
            travelGroupRepository.save(group);
            return;
        }

        boolean isMember = group.getMembers().stream()
            .anyMatch(m -> m.getUser().getUserId().equals(userId));

        if (isMember) {
            throw new IllegalArgumentException("User is already a member of this group");
        }

        joinRequestService.findByTravelGroupAndRequester(group, user)
            .ifPresent(req -> {
                throw new IllegalArgumentException("Join request already exists");
            });

        // Create a join request for host approval
        joinRequestService.createJoinRequest(group, user);
    }

    @Transactional
    public void leaveGroup(Long groupId, Long userId) {
        TravelGroup group = travelGroupRepository.findById(groupId)
            .orElseThrow(() -> new IllegalArgumentException("Group not found: " + groupId));
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        group.removeMember(user);

        if (group.getGroupChat() != null) {
            Long chatId = group.getGroupChat().getGroupChatId();
            groupChatMemberRepository.deleteByGroupChat_GroupChatIdAndUser_UserId(chatId, userId);
        }

        travelGroupRepository.save(group);
    }


    public Double calculateTripCO2(Long groupId, Double distanceKm) {
        TravelGroup group = travelGroupRepository.findById(groupId)
            .orElseThrow(() -> new IllegalArgumentException("Group not found: " + groupId));

        int groupSize = group.getMembers().size();
        return group.calculateGroupCO2(distanceKm, groupSize);
    }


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


    public TravelGroup save(TravelGroup group) {
        return travelGroupRepository.save(group);
    }


    public TransportType getMostPopularTransport() {
        List<TravelGroup> allGroups = travelGroupRepository.findAll();
        return allGroups.stream()
            .map(TravelGroup::getTransportType)
            .reduce((a, b) -> a)
            .orElse(null);
    }


    public Map<String, Integer> getPeakTravelTimes() {
        return Map.of();
    }


    private double getCo2UsageForTransport(TransportType transportType) {
        return switch(transportType) {
            case CAR -> 0.25;
            case TRAM -> 0.06;
            case BUS -> 0.06;
            case TRAIN -> 0.05;
            case BICYCLE -> 0.0;
            case WALK -> 0.0;
        };
    }


    public void cancelGroup(Long groupId) {
        TravelGroup group = travelGroupRepository.findById(groupId)
            .orElseThrow(() -> new IllegalArgumentException("Group not found: " + groupId));

        List<JoinRequest> joinRequests = joinRequestService.findByTravelGroup(group);
        joinRequestService.deleteAllByTravelGroup(joinRequests);

        travelGroupRepository.delete(group);
    }

    @Transactional
    public void acceptJoinRequest(Long requestId, Long hostUserId) {
        JoinRequest request = joinRequestService.findById(requestId)
            .orElseThrow(() -> new IllegalArgumentException("Join request not found: " + requestId));

        TravelGroup group = request.getTravelGroup();

        if (!group.getHost().getUserId().equals(hostUserId)) {
            throw new IllegalArgumentException("Only the group host can accept join requests");
        }
        group.addMember(request.getRequester());

        // Add to group chat if it exists
        if (group.getGroupChat() != null) {
            Long chatId = group.getGroupChat().getGroupChatId();
            if (!groupChatMemberRepository.existsByGroupChat_GroupChatIdAndUser_UserId(chatId, request.getRequester().getUserId())) {
                groupChatMemberRepository.save(new GroupChatMember(request.getRequester(), group.getGroupChat()));
            }
        }

        // Mark request as accepted
        joinRequestService.acceptRequest(request);

        // Save group
        travelGroupRepository.save(group);
    }

    @Transactional
    public void rejectJoinRequest(Long requestId, Long hostUserId) {
        JoinRequest request = joinRequestService.findById(requestId)
            .orElseThrow(() -> new IllegalArgumentException("Join request not found: " + requestId));

        TravelGroup group = request.getTravelGroup();

        // Verify the user rejecting is the host
        if (!group.getHost().getUserId().equals(hostUserId)) {
            throw new IllegalArgumentException("Only the group host can reject join requests");
        }

        // Mark request as rejected
        joinRequestService.rejectRequest(request);
    }
}
