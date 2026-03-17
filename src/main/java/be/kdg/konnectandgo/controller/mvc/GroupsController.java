package be.kdg.konnectandgo.controller.mvc;

import be.kdg.konnectandgo.domain.Event;
import be.kdg.konnectandgo.domain.TransportType;
import be.kdg.konnectandgo.domain.TravelGroup;
import be.kdg.konnectandgo.domain.User;
import be.kdg.konnectandgo.domain.JoinRequest;
import be.kdg.konnectandgo.repository.JoinRequestRepository;
import be.kdg.konnectandgo.service.EventService;
import be.kdg.konnectandgo.service.TravelGroupService;
import be.kdg.konnectandgo.service.UserService;
import be.kdg.konnectandgo.security.AppUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller handling the Groups page where users can:
 * 1. View all groups matching their destination + transport selection
 * 2. Join existing groups
 * 3. Create a new group if none exist
 *
 * DECISION: Separated from other controllers for clarity and maintainability.
 * Uses query parameters for stateless URL design (no session needed).
 */
@Controller
@RequestMapping("/groups")
public class GroupsController {

    private final TravelGroupService travelGroupService;
    private final EventService eventService;
    private final UserService userService;
    private final JoinRequestRepository joinRequestRepository;

    public GroupsController(TravelGroupService travelGroupService, EventService eventService, UserService userService, JoinRequestRepository joinRequestRepository) {
        this.travelGroupService = travelGroupService;
        this.eventService = eventService;
        this.userService = userService;
        this.joinRequestRepository = joinRequestRepository;
    }

    /**
     * GET /groups?destination=<address>&transport=<type>
     * GET /groups?eventId=<id>&transport=<type>
     *
     * Displays all groups matching the destination and transport type.
     * Shows create group form if no groups exist.
     *
     * DECISION: We support two scenarios:
     * 1. Direct address: destination=<address> (e.g., "Zuid")
     * 2. Event: eventId=<id> (e.g., eventId=1)
     * Both require transport parameter.
     */
    @GetMapping
    public String showGroups(
            @RequestParam(required = false) String startingLocation,
            @RequestParam(required = false) String destination,
            @RequestParam(required = false) Long eventId,
            @RequestParam String transport,
            Model model,
            Authentication authentication) {

        AppUserDetails userDetails = (AppUserDetails) authentication.getPrincipal();
        Long userId = userDetails.getUserId();

        // Verify user exists in database
        if (!userService.getUserById(userId).isPresent()) {
            // User session is stale - user was deleted or database was reset
            return "redirect:/login?error=user-not-found";
        }

        TransportType transportType = TransportType.valueOf(transport.toUpperCase());
        List<TravelGroup> groups;
        String displayDestination;

        // Determine which type of search (address or event)
        if (eventId != null) {
            // Event-based search
            groups = travelGroupService.getGroupsByEventAndTransport(eventId, transportType);
            Event event = eventService.getEventById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found: " + eventId));
            displayDestination = event.getDescription();
            model.addAttribute("eventId", eventId);
        } else if (destination != null) {
            // Address-based search
            groups = travelGroupService.getGroupsByAddressAndTransport(destination, transportType);
            displayDestination = destination;
            model.addAttribute("destination", destination);
        } else {
            throw new IllegalArgumentException("Either 'destination' or 'eventId' must be provided");
        }

        // Add data to model for template rendering
        model.addAttribute("groups", groups);
        model.addAttribute("displayDestination", displayDestination);
        model.addAttribute("transportType", transportType);
        model.addAttribute("currentUserId", userId);
        model.addAttribute("startingLocation", startingLocation);

        // Check if user is already hosting a group
        List<TravelGroup> userHostedGroups = travelGroupService.getGroupsHostedByUser(userId);
        model.addAttribute("userIsHosting", !userHostedGroups.isEmpty());
        if (!userHostedGroups.isEmpty()) {
            model.addAttribute("hostingGroupId", userHostedGroups.get(0).getTravelGroupId());
        }

        return "groups";
    }

    /**
     * GET /groups/create-form
     * 
     * Shows the form to create a new travel group with options for:
     * - Starting location
     * - Destination
     * - Transport mode
     * - Available seats (for cars)
     * - Departure time
     * - Optional notes
     */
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

    /**
     * POST /groups/join
     *
     * User requests to join a group. Sends a notification to the host.
     * The host can then accept or reject the request.
     */
    @PostMapping("/join")
    public String requestJoinGroup(
            @RequestParam Long groupId,
            @RequestParam(required = false) String startingLocation,
            @RequestParam(required = false) String destination,
            @RequestParam(required = false) Long eventId,
            @RequestParam String transport,
            Authentication authentication) {

        AppUserDetails userDetails = (AppUserDetails) authentication.getPrincipal();
        Long userId = userDetails.getUserId();

        TravelGroup group = travelGroupService.getTravelGroupById(groupId)
            .orElseThrow(() -> new IllegalArgumentException("Group not found: " + groupId));

        User requester = userService.getUserById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        // Check if request already exists
        var existingRequest = joinRequestRepository.findByTravelGroupAndRequester(group, requester);
        if (existingRequest.isEmpty()) {
            // Create new join request
            JoinRequest request = new JoinRequest(group, requester);
            joinRequestRepository.save(request);
        }

        // Redirect back to groups page
        if (eventId != null) {
            return "redirect:/groups?eventId=" + eventId + "&transport=" + transport;
        } else {
            return "redirect:/groups?startingLocation=" + startingLocation + "&destination=" + destination + "&transport=" + transport;
        }
    }

    /**
     * POST /groups/create
     *
     * Creates a new travel group for the given destination and transport.
     * The current user automatically becomes the first member.
     * DECISION: Redirects to groups page after creation to show new group.
     */
    @PostMapping("/create")
    public String createGroup(
            @RequestParam(required = false) String startingLocation,
            @RequestParam(required = false) String destination,
            @RequestParam(required = false) Long eventId,
            @RequestParam String transport,
            @RequestParam(required = false) Integer availableSeats,
            @RequestParam(required = false) String departureTime,
            @RequestParam(required = false) String notes,
            Authentication authentication) {

        AppUserDetails userDetails = (AppUserDetails) authentication.getPrincipal();
        Long userId = userDetails.getUserId();

        TransportType transportType = TransportType.valueOf(transport.toUpperCase());

        // Get current user from database
        User user = userService.getUserById(userId)
            .orElseThrow(() -> new IllegalArgumentException(
                "User not found in database. User ID: " + userId +
                ". Please log out and log back in. If the error persists, the user record may have been deleted."));

        // Check if user is already hosting a group
        List<TravelGroup> userHostedGroups = travelGroupService.getGroupsHostedByUser(userId);
        if (!userHostedGroups.isEmpty()) {
            // User is already hosting a group, redirect back with error
            if (eventId != null) {
                return "redirect:/groups?eventId=" + eventId + "&transport=" + transport + "&error=already-hosting";
            } else {
                return "redirect:/groups?startingLocation=" + startingLocation + "&destination=" + destination + "&transport=" + transport + "&error=already-hosting";
            }
        }

        // Create group based on destination type
        TravelGroup createdGroup;
        if (eventId != null) {
            Event event = eventService.getEventById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found: " + eventId));
            createdGroup = travelGroupService.createTravelGroupForEvent(event, transportType, user);
        } else {
            // Use the starting location provided, fallback to destination if not provided
            String start = (startingLocation != null && !startingLocation.isEmpty()) ? startingLocation : destination;
            createdGroup = travelGroupService.createTravelGroupForAddress(start, destination, transportType, user);
        }

        // Set additional group details
        if (availableSeats != null) {
            createdGroup.setAvailableSeats(availableSeats);
        }
        if (departureTime != null && !departureTime.isEmpty()) {
            createdGroup.setDepartureTime(departureTime);
        }
        if (notes != null && !notes.isEmpty()) {
            createdGroup.setNotes(notes);
        }
        travelGroupService.save(createdGroup);

        // Redirect back to groups page
        if (eventId != null) {
            return "redirect:/groups?eventId=" + eventId + "&transport=" + transport;
        } else {
            return "redirect:/groups?startingLocation=" + startingLocation + "&destination=" + destination + "&transport=" + transport;
        }
    }

    /**
     * POST /groups/leave?groupId=<id>
     *
     * User leaves an existing group.
     */
    @PostMapping("/leave")
    public String leaveGroup(
            @RequestParam Long groupId,
            @RequestParam(required = false) String startingLocation,
            @RequestParam(required = false) String destination,
            @RequestParam(required = false) Long eventId,
            @RequestParam String transport,
            Authentication authentication) {

        AppUserDetails userDetails = (AppUserDetails) authentication.getPrincipal();
        Long userId = userDetails.getUserId();

        travelGroupService.leaveGroup(groupId, userId);

        // Redirect back to groups page
        if (eventId != null) {
            return "redirect:/groups?eventId=" + eventId + "&transport=" + transport;
        } else {
            return "redirect:/groups?startingLocation=" + startingLocation + "&destination=" + destination + "&transport=" + transport;
        }
    }

    /**
     * POST /groups/cancel?groupId=<id>
     *
     * Host cancels and disbands a travel group.
     * - Verifies the user is the host
     * - Removes all members from the group
     * - Deletes the group from the database
     * - Members get notified that the group is cancelled
     */
    @PostMapping("/cancel")
    public String cancelGroup(
            @RequestParam Long groupId,
            @RequestParam(required = false) String startingLocation,
            @RequestParam(required = false) String destination,
            @RequestParam(required = false) Long eventId,
            @RequestParam String transport,
            Authentication authentication) {

        AppUserDetails userDetails = (AppUserDetails) authentication.getPrincipal();
        Long userId = userDetails.getUserId();

        TravelGroup group = travelGroupService.getTravelGroupById(groupId)
            .orElseThrow(() -> new IllegalArgumentException("Group not found: " + groupId));

        // Verify user is the host
        if (group.getHost() == null || !group.getHost().getUserId().equals(userId)) {
            throw new IllegalArgumentException("You are not the host of this group");
        }

        // Cancel the group (this will remove all members and delete the group)
        travelGroupService.cancelGroup(groupId);

        // Redirect back to groups page
        if (eventId != null) {
            return "redirect:/groups?eventId=" + eventId + "&transport=" + transport;
        } else {
            return "redirect:/groups?startingLocation=" + startingLocation + "&destination=" + destination + "&transport=" + transport;
        }
    }
}





