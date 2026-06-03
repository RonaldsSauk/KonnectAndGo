package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.*;
import be.kdg.konnectandgo.repository.GroupChatMemberRepository;
import be.kdg.konnectandgo.repository.TravelGroupMemberRepository;
import be.kdg.konnectandgo.repository.TravelGroupRepository;
import be.kdg.konnectandgo.repository.UserRepository;
import be.kdg.konnectandgo.service.dto.ServiceTravelGroupDto;
import be.kdg.konnectandgo.service.transport.TransportTypeStrategyRegistry;
import be.kdg.konnectandgo.util.DistanceCalculator;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class TravelGroupService {

    public record FinishedTripsView(List<TravelGroup> groups, Map<Long, Boolean> confirmationStatus) {}

    private final UserRepository userRepository;
    private final TravelGroupRepository travelGroupRepository;
    private final TravelGroupMemberRepository travelGroupMemberRepository;
    private final JoinRequestService joinRequestService;
    private final GroupChatMemberRepository groupChatMemberRepository;
    private final EventService eventService;
    private final ChatService chatService;
    private final TransportTypeStrategyRegistry transportTypeStrategyRegistry;
    private final RoutingService routingService;

    public TravelGroupService(UserRepository userRepository,
                              TravelGroupRepository travelGroupRepository,
                              TravelGroupMemberRepository travelGroupMemberRepository,
                              JoinRequestService joinRequestService,
                              GroupChatMemberRepository groupChatMemberRepository,
                              EventService eventService, ChatService chatService,
                              TransportTypeStrategyRegistry transportTypeStrategyRegistry,
                              RoutingService routingService) {
        this.userRepository = userRepository;
        this.travelGroupRepository = travelGroupRepository;
        this.travelGroupMemberRepository = travelGroupMemberRepository;
        this.joinRequestService = joinRequestService;
        this.groupChatMemberRepository = groupChatMemberRepository;
        this.eventService = eventService;
        this.chatService = chatService;
        this.transportTypeStrategyRegistry = transportTypeStrategyRegistry;
        this.routingService = routingService;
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

        // If only one event is provided, fetch groups regardless of direction (start or dest)
        if ((startEvent != null && destEvent == null) || (startEvent == null && destEvent != null)) {
            Long eventId = startEvent != null ? startEvent.getEventId() : destEvent.getEventId();
            return travelGroupRepository.findByEventRegardlessOfDirection(eventId, transportType);
        }

        return travelGroupRepository.findFiltered(startEvent, destEvent, transportType);
    }

    public List<TravelGroup> getFinishedFilteredGroups(Long startEventId, Long destEventId, TransportType transportType) {
        Event startEvent = startEventId != null
                ? eventService.getEventById(startEventId).orElse(null)
                : null;
        Event destEvent = destEventId != null
                ? eventService.getEventById(destEventId).orElse(null)
                : null;

        if (startEvent == null && destEvent == null && transportType == null) {
            return travelGroupRepository.findAllFinished();
        }

        // If only one event is provided, fetch groups regardless of direction (start or dest)
        if ((startEvent != null && destEvent == null) || (startEvent == null && destEvent != null)) {
            Long eventId = startEvent != null ? startEvent.getEventId() : destEvent.getEventId();
            return travelGroupRepository.findFinishedByEventRegardlessOfDirection(eventId, transportType);
        }

        return travelGroupRepository.findAllFinished();
    }


    public List<TravelGroup> getFinishedGroupsForUser(Long userId) {
        return travelGroupRepository.findFinishedGroupsByMemberUserId(userId);
    }

    public FinishedTripsView getFinishedGroupsWithConfirmationStatus(Long userId) {
        List<TravelGroup> allFinished = new ArrayList<>(getFinishedGroupsForUser(userId));
        Map<Long, Boolean> confirmationStatus = new LinkedHashMap<>();
        for (TravelGroup group : allFinished) {
            group.getMembers().stream()
                    .filter(m -> m.getUser().getUserId().equals(userId))
                    .findFirst()
                    .ifPresent(m -> confirmationStatus.put(group.getTravelGroupId(), m.getConfirmed()));
        }
        allFinished.sort(Comparator.comparingInt(g -> {
            Boolean status = confirmationStatus.get(g.getTravelGroupId());
            if (status == null) return 0;
            return status ? 1 : 2;
        }));
        return new FinishedTripsView(allFinished, confirmationStatus);
    }

    public Map<Long, String> buildGroupSeatsDisplay(List<TravelGroup> groups, String seatsLabel) {
        Map<Long, String> display = new HashMap<>();
        for (TravelGroup group : groups) {
            if (TransportType.CAR.equals(group.getTransportType()) && group.getAvailableSeats() != null) {
                int available = group.getAvailableSeats() - group.getMembers().size();
                display.put(group.getTravelGroupId(), available + "/" + group.getAvailableSeats() + " " + seatsLabel);
            }
        }
        return display;
    }

    public Optional<TravelGroup> getTravelGroupById(Long groupId) {
        return travelGroupRepository.findById(groupId);
    }


    @Transactional
    public void createTravelGroup(ServiceTravelGroupDto dto, Long userId) {
        User creator = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (dto.startEventId() == null && dto.destEventId() == null) {
            throw new IllegalArgumentException("At least one event (start or destination) must be selected");
        }
        if (dto.startEventId() == null) {
            requireResolvedAddress(dto.startAddress(), dto.startLatitude(), dto.startLongitude(), "start");
        }
        if (dto.destEventId() == null) {
            requireResolvedAddress(dto.destAddress(), dto.destLatitude(), dto.destLongitude(), "destination");
        }

        Event startEvent = dto.startEventId() != null
                ? eventService.getEventById(dto.startEventId())
                  .orElseThrow(() -> new IllegalArgumentException("Start event not found"))
                : null;
        Event destEvent = dto.destEventId() != null
                ? eventService.getEventById(dto.destEventId())
                  .orElseThrow(() -> new IllegalArgumentException("Destination event not found"))
                : null;

        TravelGroup group = new TravelGroup();
        group.setStartEvent(startEvent);
        group.setDestEvent(destEvent);
        group.setTransportType(dto.transport());
        group.setAvailableSeats(dto.transport() == TransportType.CAR ? dto.availableSeats() : null);
        group.setDepartureTime(dto.departureTime());
        group.setNotes(dto.notes());

        // Set vehicle type / occupancy and compute effective co2PerKm
        boolean isCar = dto.transport() == TransportType.CAR;
        boolean isTransit = dto.transport() == TransportType.BUS
                || dto.transport() == TransportType.TRAM;

        double co2PerKm;
        if (isCar) {
            be.kdg.konnectandgo.domain.VehicleType vt = dto.vehicleType() != null
                    ? dto.vehicleType()
                    : be.kdg.konnectandgo.domain.VehicleType.PETROL_DIESEL;
            group.setVehicleType(vt);
            co2PerKm = vt.getCo2PerKm();
        } else {
            co2PerKm = transportTypeStrategyRegistry.forType(dto.transport()).co2PerKm();
            if (isTransit) {
                be.kdg.konnectandgo.domain.OccupancyLevel oc = dto.occupancyLevel() != null
                        ? dto.occupancyLevel()
                        : be.kdg.konnectandgo.domain.OccupancyLevel.AVERAGE;
                group.setOccupancyLevel(oc);
                co2PerKm = co2PerKm * oc.getMultiplier();
            }
        }
        group.setCo2Usage(co2PerKm);

        // Distance: OSRM with Haversine fallback
        Double startLat = startEvent != null ? startEvent.getLocation().getLatitude() : dto.startLatitude();
        Double startLon = startEvent != null ? startEvent.getLocation().getLongitude() : dto.startLongitude();
        Double destLat = destEvent != null ? destEvent.getLocation().getLatitude() : dto.destLatitude();
        Double destLon = destEvent != null ? destEvent.getLocation().getLongitude() : dto.destLongitude();

        if (startLat != null && startLon != null && destLat != null && destLon != null
                && isValidLatitude(startLat) && isValidLongitude(startLon)
                && isValidLatitude(destLat) && isValidLongitude(destLon)) {
            double distance = routingService
                    .getRouteDistanceKm(startLat, startLon, destLat, destLon, dto.transport())
                    .orElse(DistanceCalculator.haversineKm(startLat, startLon, destLat, destLon));
            group.setDistanceKm(distance);
        }

        transportTypeStrategyRegistry.forType(dto.transport()).validate(group);

        TravelGroup savedGroup = travelGroupRepository.save(group);

        Location hostLocation = startEvent == null
                ? new Location(dto.startAddress(), dto.startLatitude(), dto.startLongitude())
                : destEvent == null
                  ? new Location(dto.destAddress(), dto.destLatitude(), dto.destLongitude())
                  : null;

        TravelGroupMember hostMember = hostLocation != null
                ? new TravelGroupMember(creator, savedGroup, hostLocation)
                : new TravelGroupMember(creator, savedGroup);
        hostMember.setConfirmed(true);
        savedGroup.getMembers().add(hostMember);
        savedGroup.setHost(hostMember);
        savedGroup = travelGroupRepository.save(savedGroup);

        String chatTitle = getTitle(dto, startEvent, destEvent);

        GroupChat groupChat = chatService.createAndLinkGroupChat(
                        savedGroup.getTravelGroupId(), chatTitle, dto.availableSeats(), dto.departureTime(), dto.notes())
                .orElseThrow(() -> new IllegalStateException("Failed to create group chat"));
        chatService.addMember(groupChat.getGroupChatId(), userId);

    }

    private static @NonNull String getTitle(ServiceTravelGroupDto dto, Event startEvent, Event destEvent) {
        String startName = startEvent != null
                ? startEvent.getDescription().split(" ", 2)[0]
                : !dto.startAddress().isEmpty()
                  ? dto.startAddress().split(",", 2)[0].trim()
                  : "Start Location";
        String destName = destEvent != null
                ? destEvent.getDescription().split(" ", 2)[0]
                : !dto.destAddress().isEmpty()
                  ? dto.destAddress().split(",", 2)[0].trim()
                  : "Destination";
        return startName + " ➡️ " + destName;
    }

    private static void requireResolvedAddress(String address, Double lat, Double lng, String label) {
        if (address == null || address.isBlank()) {
            throw new IllegalArgumentException("Custom " + label + " address is required when no event is selected");
        }
        if (lat == null || lng == null) {
            throw new IllegalArgumentException("Custom " + label + " address must be validated before submission");
        }
    }


    @Transactional
    public void joinGroup(Long groupId, Long userId) {
        TravelGroup group = travelGroupRepository.findById(groupId)
                .orElseThrow(() -> new IllegalArgumentException("Group not found: " + groupId));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        if (group.getHost().getUser().getUserId().equals(userId)) {
            group.addMember(user);
            travelGroupRepository.save(group);
            return;
        }

        boolean isMember = group.getMembers().stream()
                .anyMatch(m -> m.getUser().getUserId().equals(userId));

        if (isMember) {
            throw new IllegalArgumentException("User is already a member of this group");
        }

        group.addMember(user);
        travelGroupRepository.save(group);

        if (group.getGroupChat() != null) {
            chatService.addMember(group.getGroupChat().getGroupChatId(), userId);
        }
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


    public TravelGroup save(TravelGroup group) {
        return travelGroupRepository.save(group);
    }


    public List<TravelGroup> getPendingConfirmationGroupsForUser(Long userId) {
        return getFinishedGroupsForUser(userId).stream()
                .filter(g -> g.getMembers().stream()
                        .anyMatch(m -> m.getUser().getUserId().equals(userId)
                                && m.getConfirmed() == null))
                .collect(Collectors.toList());
    }

    @Transactional
    public void confirmParticipation(Long groupId, Long userId, boolean confirmed) {
        TravelGroupMember member = travelGroupMemberRepository
                .findByTravelGroup_TravelGroupIdAndUser_UserId(groupId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Membership not found"));
        member.setConfirmed(confirmed);
        travelGroupMemberRepository.save(member);

        if (confirmed) {
            TravelGroup confirmedGroup = travelGroupRepository.findById(groupId)
                    .orElseThrow(() -> new IllegalArgumentException("Group not found"));
            travelGroupRepository.findFinishedGroupsByMemberUserId(userId).stream()
                    .filter(other -> !other.getTravelGroupId().equals(groupId))
                    .filter(other -> conflictsWith(confirmedGroup, other))
                    .forEach(other -> travelGroupMemberRepository
                            .findByTravelGroup_TravelGroupIdAndUser_UserId(other.getTravelGroupId(), userId)
                            .ifPresent(m -> {
                                if (m.getConfirmed() == null) {
                                    m.setConfirmed(false);
                                    travelGroupMemberRepository.save(m);
                                }
                            }));
        }
    }

    private boolean conflictsWith(TravelGroup a, TravelGroup b) {
        if (a.getStartEvent() != null && b.getStartEvent() != null
                && a.getStartEvent().getEventId().equals(b.getStartEvent().getEventId())) {
            return true;
        }
        return a.getDestEvent() != null && b.getDestEvent() != null
                && a.getDestEvent().getEventId().equals(b.getDestEvent().getEventId());
    }

    @Transactional
    public void cancelGroup(Long groupId, Long hostUserId) {
        TravelGroup group = travelGroupRepository.findById(groupId)
                .orElseThrow(() -> new IllegalArgumentException("Group not found: " + groupId));

        if (group.getHost() == null || !group.getHost().getUser().getUserId().equals(hostUserId)) {
            throw new IllegalArgumentException("You are not the host of this group");
        }

        List<JoinRequest> joinRequests = joinRequestService.findByTravelGroup(group);
        joinRequestService.deleteAllByTravelGroup(joinRequests);

        travelGroupRepository.delete(group);
    }

    private boolean isValidLatitude(double lat) {
        return lat >= -90 && lat <= 90;
    }

    private boolean isValidLongitude(double lon) {
        return lon >= -180 && lon <= 180;
    }
}
