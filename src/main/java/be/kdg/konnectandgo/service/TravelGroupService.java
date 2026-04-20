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
                              GroupChatMemberRepository groupChatMemberRepository, GroupChatRepository groupChatRepository,
                              EventService eventService, ChatService chatService) {
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
        this.travelGroupRepository = travelGroupRepository;
        this.joinRequestService = joinRequestService;
        this.groupChatMemberRepository = groupChatMemberRepository;
        this.groupChatRepository = groupChatRepository;
        this.eventService = eventService;
        this.chatService = chatService;
    }

    public List<TravelGroup> getFilteredGroups(Long startEventId, Long destEventId, TransportType transportType) {
        Event startEvent = startEventId != null
                ? eventService.getEventById(startEventId).orElse(null)
                : null;
        Event destEvent = destEventId != null
                ? eventService.getEventById(destEventId).orElse(null)
                : null;

        if (startEvent == null && destEvent == null && transportType == null) {
            return travelGroupRepository.findAllWithDetails();
        }

        return travelGroupRepository.findFiltered(startEvent, destEvent, transportType);
    }


    public List<TravelGroup> getGroupsHostedByUser(Long userId) {
        return travelGroupRepository.findByHostUserId(userId);
    }


    public Optional<TravelGroup> getTravelGroupById(Long groupId) {
        return travelGroupRepository.findById(groupId);
    }


    @Transactional
    public TravelGroup createTravelGroupForEvent(ServiceTravelGroupDto dto, Long userId) {
        User creator = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Event startEvent = dto.startEventId() != null
                ? eventService.getEventById(dto.startEventId()).orElse(null)
                : null;
        Event destEvent = dto.destEventId() != null
                ? eventService.getEventById(dto.destEventId()).orElse(null)
                : null;

        if (startEvent == null && destEvent == null) {
            throw new IllegalArgumentException("At least one event must be provided");
        }

        if (startEvent != null && destEvent != null
                && travelGroupRepository.existsByStartEventAndDestEventAndDepartureTimeAndTransportType(
                    startEvent, destEvent, dto.departureTime(), dto.transport())) {
            throw new IllegalArgumentException("A group for this route and transport type already exists");
        }

        TravelGroup group = new TravelGroup();
        group.setStartEvent(startEvent);
        group.setDestEvent(destEvent);
        group.setTransportType(dto.transport());
        group.setCo2Usage(getCo2UsageForTransport(dto.transport()));
        group.setHost(creator);
        group.setAvailableSeats(dto.availableSeats());
        group.setDepartureTime(dto.departureTime());
        group.setNotes(dto.notes());
        group.addMember(creator);

        TravelGroup savedGroup = travelGroupRepository.save(group);

        String chatTitle = dto.transport().name();
        if (startEvent != null) chatTitle += " from " + startEvent.getDescription();
        if (destEvent != null) chatTitle += " to " + destEvent.getDescription();

        GroupChat groupChat = chatService.createAndLinkGroupChat(
                savedGroup.getTravelGroupId(), chatTitle, dto.availableSeats(), dto.departureTime(), dto.notes())
                .orElseThrow(() -> new IllegalStateException("Failed to create group chat"));
        chatService.addMember(groupChat.getGroupChatId(), userId);

        return savedGroup;
    }


    @Transactional
    public void joinGroup(Long groupId, Long userId) {
        TravelGroup group = travelGroupRepository.findById(groupId)
            .orElseThrow(() -> new IllegalArgumentException("Group not found: " + groupId));
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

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

        if (group.getGroupChat() != null) {
            Long chatId = group.getGroupChat().getGroupChatId();
            if (!groupChatMemberRepository.existsByGroupChat_GroupChatIdAndUser_UserId(chatId, request.getRequester().getUserId())) {
                groupChatMemberRepository.save(new GroupChatMember(request.getRequester(), group.getGroupChat()));
            }
        }

        joinRequestService.acceptRequest(request);
        travelGroupRepository.save(group);
    }

    @Transactional
    public void rejectJoinRequest(Long requestId, Long hostUserId) {
        JoinRequest request = joinRequestService.findById(requestId)
            .orElseThrow(() -> new IllegalArgumentException("Join request not found: " + requestId));

        TravelGroup group = request.getTravelGroup();

        if (!group.getHost().getUserId().equals(hostUserId)) {
            throw new IllegalArgumentException("Only the group host can reject join requests");
        }

        joinRequestService.rejectRequest(request);
    }
}
