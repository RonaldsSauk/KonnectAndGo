package be.kdg.konnectandgo.controller.mvc;

import be.kdg.konnectandgo.domain.Event;
import be.kdg.konnectandgo.domain.GroupChat;
import be.kdg.konnectandgo.domain.TransportType;
import be.kdg.konnectandgo.domain.TravelGroup;
import be.kdg.konnectandgo.domain.User;
import be.kdg.konnectandgo.service.ChatService;
import be.kdg.konnectandgo.service.EventService;
import be.kdg.konnectandgo.service.JoinRequestService;
import be.kdg.konnectandgo.service.TravelGroupService;
import be.kdg.konnectandgo.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;


@Controller
@RequestMapping("/groups")
public class GroupsController {

    private final TravelGroupService travelGroupService;
    private final EventService eventService;
    private final UserService userService;
    private final JoinRequestService joinRequestService;
    private final ChatService chatService;

    public GroupsController(TravelGroupService travelGroupService, EventService eventService,
                            UserService userService, JoinRequestService joinRequestService,
                            ChatService chatService) {
        this.travelGroupService = travelGroupService;
        this.eventService = eventService;
        this.userService = userService;
        this.joinRequestService = joinRequestService;
        this.chatService = chatService;
    }


    @GetMapping
    @Transactional
    public String showGroups(
            @RequestParam(required = false) String startingLocation,
            @RequestParam(required = false) String destination,
            @RequestParam(required = false) Long eventId,
            @RequestParam String transport,
            Model model,
            @AuthenticationPrincipal OidcUser oidcUser) {

        User currentUser = userService.getUserByEmail(oidcUser.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Long userId = currentUser.getUserId();

        TransportType transportType = TransportType.valueOf(transport.toUpperCase());
        List<TravelGroup> groups;
        String displayDestination;

        if (eventId != null) {
            groups = new ArrayList<>(travelGroupService.getGroupsByEventAndTransport(eventId, transportType));
            Event event = eventService.getEventById(eventId)
                    .orElseThrow(() -> new IllegalArgumentException("Event not found: " + eventId));
            displayDestination = event.getDescription();
            model.addAttribute("eventId", eventId);
        } else if (destination != null) {
            groups = new ArrayList<>(travelGroupService.getGroupsByAddressAndTransport(destination, transportType));
            displayDestination = destination;
            model.addAttribute("destination", destination);
        } else if (startingLocation != null) {
            groups = new ArrayList<>(travelGroupService.getGroupsByStartAddressAndTransport(startingLocation, transportType));
            displayDestination = startingLocation;
        } else {
            throw new IllegalArgumentException("Either 'destination', 'startingLocation', or 'eventId' must be provided");
        }

        // Always include the user's own hosted group if it matches the transport type,
        // regardless of address match (addresses typed in the form may differ from the campus button label)
        List<TravelGroup> userHostedGroups = travelGroupService.getGroupsHostedByUser(userId);
        Set<Long> existingIds = groups.stream().map(TravelGroup::getTravelGroupId).collect(Collectors.toSet());
        userHostedGroups.stream()
                .filter(g -> g.getTransportType() == transportType)
                .filter(g -> !existingIds.contains(g.getTravelGroupId()))
                .forEach(groups::add);

        // Compute user membership for each group
        Map<Long, Boolean> userInGroupMap = new HashMap<>();
        for (TravelGroup group : groups) {
            Set<Long> memberIds = group.getMembers().stream()
                    .map(member -> member.getUser().getUserId())
                    .collect(Collectors.toSet());
            userInGroupMap.put(group.getTravelGroupId(), memberIds.contains(userId));
        }

        model.addAttribute("groups", groups);
        model.addAttribute("displayDestination", displayDestination);
        model.addAttribute("transportType", transportType);
        model.addAttribute("currentUserId", userId);
        model.addAttribute("startingLocation", startingLocation);
        model.addAttribute("userInGroupMap", userInGroupMap);

        boolean userIsHostingInView = groups.stream()
                .anyMatch(g -> g.getHost() != null && g.getHost().getUserId().equals(userId));
        model.addAttribute("userIsHosting", userIsHostingInView);
        if (userIsHostingInView) {
            groups.stream()
                    .filter(g -> g.getHost() != null && g.getHost().getUserId().equals(userId))
                    .map(TravelGroup::getTravelGroupId)
                    .findFirst()
                    .ifPresent(id -> model.addAttribute("hostingGroupId", id));
        }

        return "groups";
    }


    @GetMapping("/create-form")
    public String showCreateForm(
            @RequestParam(required = false) String startingLocation,
            @RequestParam(required = false) String destination,
            @RequestParam(required = false) String transport,
            Model model) {

        model.addAttribute("startingLocation", startingLocation);
        model.addAttribute("destination", destination);
        model.addAttribute("transport", transport);

        return "create-group-form";
    }


    @PostMapping("/join")
    public String joinGroup(
            @RequestParam Long groupId,
            @RequestParam(required = false) String startingLocation,
            @RequestParam(required = false) String destination,
            @RequestParam(required = false) Long eventId,
            @RequestParam String transport,
            @AuthenticationPrincipal OidcUser oidcUser) {

        User currentUser = userService.getUserByEmail(oidcUser.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        travelGroupService.joinGroup(groupId, currentUser.getUserId());

        if (eventId != null) {
            return "redirect:/groups?eventId=" + eventId + "&transport=" + transport;
        } else {
            return "redirect:/groups?startingLocation=" + startingLocation + "&destination=" + destination + "&transport=" + transport;
        }
    }


    @PostMapping("/create")
    public String createGroup(
            @RequestParam(required = false) String startingLocation,
            @RequestParam(required = false) String destination,
            @RequestParam(required = false) Long eventId,
            @RequestParam String transport,
            @RequestParam(required = false) Integer availableSeats,
            @RequestParam(required = false) String departureTime,
            @RequestParam(required = false) String notes,
            @AuthenticationPrincipal OidcUser oidcUser) {

        User user = userService.getUserByEmail(oidcUser.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Long userId = user.getUserId();

        TransportType transportType = TransportType.valueOf(transport.toUpperCase());

        List<TravelGroup> userHostedGroups = travelGroupService.getGroupsHostedByUser(userId);
        if (!userHostedGroups.isEmpty()) {
            if (eventId != null) {
                return "redirect:/groups?eventId=" + eventId + "&transport=" + transport + "&error=already-hosting";
            } else {
                return "redirect:/groups?startingLocation=" + startingLocation + "&destination=" + destination + "&transport=" + transport + "&error=already-hosting";
            }
        }

        TravelGroup createdGroup;
        String chatTitle;
        if (eventId != null) {
            Event event = eventService.getEventById(eventId)
                    .orElseThrow(() -> new IllegalArgumentException("Event not found: " + eventId));
            createdGroup = travelGroupService.createTravelGroupForEvent(event, transportType, user);
            chatTitle = transportType.name() + " group to " + event.getDescription();
        } else {
            String start = (startingLocation != null && !startingLocation.isEmpty()) ? startingLocation : destination;
            createdGroup = travelGroupService.createTravelGroupForAddress(start, destination, transportType, user);
            chatTitle = transportType.name() + " group to " + destination;
        }

        GroupChat groupChat = chatService.createAndLinkGroupChat(
                createdGroup.getTravelGroupId(), chatTitle, availableSeats, departureTime, notes)
                .orElseThrow(() -> new IllegalStateException("Failed to create group chat"));
        chatService.addMember(groupChat.getGroupChatId(), user.getUserId());

        if (eventId != null) {
            return "redirect:/groups?eventId=" + eventId + "&transport=" + transport;
        } else {
            return "redirect:/groups?startingLocation=" + startingLocation + "&destination=" + destination + "&transport=" + transport;
        }
    }


    @PostMapping("/leave")
    public String leaveGroup(
            @RequestParam Long groupId,
            @RequestParam(required = false) String startingLocation,
            @RequestParam(required = false) String destination,
            @RequestParam(required = false) Long eventId,
            @RequestParam String transport,
            @AuthenticationPrincipal OidcUser oidcUser) {

        User currentUser = userService.getUserByEmail(oidcUser.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        travelGroupService.leaveGroup(groupId, currentUser.getUserId());

        if (eventId != null) {
            return "redirect:/groups?eventId=" + eventId + "&transport=" + transport;
        } else {
            return "redirect:/groups?startingLocation=" + startingLocation + "&destination=" + destination + "&transport=" + transport;
        }
    }


    @PostMapping("/cancel")
    @Transactional
    public String cancelGroup(
            @RequestParam Long groupId,
            @RequestParam(required = false) String startingLocation,
            @RequestParam(required = false) String destination,
            @RequestParam(required = false) Long eventId,
            @RequestParam String transport,
            @AuthenticationPrincipal OidcUser oidcUser) {

        User currentUser = userService.getUserByEmail(oidcUser.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        TravelGroup group = travelGroupService.getTravelGroupById(groupId)
                .orElseThrow(() -> new IllegalArgumentException("Group not found: " + groupId));

        if (group.getHost() == null || !group.getHost().getUserId().equals(currentUser.getUserId())) {
            throw new IllegalArgumentException("You are not the host of this group");
        }

        travelGroupService.cancelGroup(groupId);

        if (eventId != null) {
            return "redirect:/groups?eventId=" + eventId + "&transport=" + transport;
        } else {
            return "redirect:/groups?startingLocation=" + startingLocation + "&destination=" + destination + "&transport=" + transport;
        }
    }
}
