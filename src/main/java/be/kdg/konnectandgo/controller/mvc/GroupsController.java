package be.kdg.konnectandgo.controller.mvc;

import be.kdg.konnectandgo.controller.api.dto.CreateGroupRequest;
import be.kdg.konnectandgo.controller.mappers.WebToServiceGroupChatMapper;
import be.kdg.konnectandgo.domain.ReviewType;
import be.kdg.konnectandgo.domain.TransportType;
import be.kdg.konnectandgo.domain.TravelGroup;
import be.kdg.konnectandgo.domain.User;
import be.kdg.konnectandgo.service.EventService;
import be.kdg.konnectandgo.service.ReviewService;
import be.kdg.konnectandgo.service.TravelGroupService;
import be.kdg.konnectandgo.service.UserService;
import org.springframework.context.MessageSource;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.util.UriComponentsBuilder;
import jakarta.servlet.http.HttpServletRequest;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;


@Controller
@RequestMapping("/groups")
public class GroupsController {

    private final TravelGroupService travelGroupService;
    private final EventService eventService;
    private final UserService userService;
    private final WebToServiceGroupChatMapper webToServiceGroupChatMapper;
    private final MessageSource messageSource;
    private final LocaleResolver localeResolver;
    private final ReviewService reviewService;

    public GroupsController(TravelGroupService travelGroupService, EventService eventService,
                            UserService userService, WebToServiceGroupChatMapper webToServiceGroupChatMapper,
                            MessageSource messageSource, LocaleResolver localeResolver, ReviewService reviewService) {
        this.travelGroupService = travelGroupService;
        this.eventService = eventService;
        this.userService = userService;
        this.webToServiceGroupChatMapper = webToServiceGroupChatMapper;
        this.messageSource = messageSource;
        this.localeResolver = localeResolver;
        this.reviewService = reviewService;
    }


    @GetMapping
    @Transactional
    public String showGroups(
            @RequestParam(required = false) String start,
            @RequestParam(required = false) String dest,
            @RequestParam(required = false) String transport,
            Model model,
            @AuthenticationPrincipal OidcUser oidcUser,
            HttpServletRequest request) {

        User currentUser = userService.getUserByEmail(oidcUser.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Long userId = currentUser.getUserId();

        GroupEndpoint startEndpoint = GroupEndpoint.parse(start);
        GroupEndpoint destEndpoint = GroupEndpoint.parse(dest);

        TransportType transportType = transport != null && !transport.isEmpty()
                ? TransportType.valueOf(transport.toUpperCase())
                : null;

        List<TravelGroup> groups = travelGroupService.getFilteredGroups(
                startEndpoint.getEventId(), destEndpoint.getEventId(), transportType);

        Locale locale = localeResolver.resolveLocale(request);
        String seatsLeftLabel = messageSource.getMessage("groups.seats.left", null, locale);
        Map<Long, String> groupSeatsDisplay = buildGroupSeatsDisplay(groups, seatsLeftLabel);
        Map<Long, Map<Long, String>> memberRatings = buildMemberRatings(groups);

        model.addAttribute("groups", groups);
        model.addAttribute("memberRatings", memberRatings);
        model.addAttribute("groupSeatsDisplay", groupSeatsDisplay);
        model.addAttribute("start", start);
        model.addAttribute("dest", dest);
        model.addAttribute("startEndpoint", startEndpoint);
        model.addAttribute("destEndpoint", destEndpoint);
        model.addAttribute("transportType", transportType);
        model.addAttribute("currentUserId", userId);
        model.addAttribute("events", eventService.getVerifiedEvents());

        boolean userIsHostingInView = groups.stream()
                .anyMatch(g -> g.getHost() != null && g.getHost().getUser().getUserId().equals(userId));
        model.addAttribute("userIsHosting", userIsHostingInView);
        if (userIsHostingInView) {
            groups.stream()
                    .filter(g -> g.getHost() != null && g.getHost().getUser().getUserId().equals(userId))
                    .map(TravelGroup::getTravelGroupId)
                    .findFirst()
                    .ifPresent(id -> model.addAttribute("hostingGroupId", id));
        }

        return "groups";
    }

    @GetMapping("/past")
    @Transactional
    public String showPastGroups(
            @RequestParam(required = false) String start,
            @RequestParam(required = false) String dest,
            @RequestParam(required = false) String transport,
            Model model,
            @AuthenticationPrincipal OidcUser oidcUser,
            HttpServletRequest request) {

        User currentUser = userService.getUserByEmail(oidcUser.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Long userId = currentUser.getUserId();

        GroupEndpoint startEndpoint = GroupEndpoint.parse(start);
        GroupEndpoint destEndpoint = GroupEndpoint.parse(dest);

        TransportType transportType = transport != null && !transport.isEmpty()
                ? TransportType.valueOf(transport.toUpperCase())
                : null;

        List<TravelGroup> finishedGroups = travelGroupService.getFinishedFilteredGroups(
                startEndpoint.getEventId(), destEndpoint.getEventId(), transportType);

        Locale locale = localeResolver.resolveLocale(request);
        String seatsLeftLabel = messageSource.getMessage("groups.seats.left", null, locale);
        Map<Long, String> groupSeatsDisplay = buildGroupSeatsDisplay(finishedGroups, seatsLeftLabel);
        Map<Long, Map<Long, String>> memberRatings = buildMemberRatings(finishedGroups);

        model.addAttribute("groups", finishedGroups);
        model.addAttribute("memberRatings", memberRatings);
        model.addAttribute("groupSeatsDisplay", groupSeatsDisplay);
        model.addAttribute("start", start);
        model.addAttribute("dest", dest);
        model.addAttribute("startEndpoint", startEndpoint);
        model.addAttribute("destEndpoint", destEndpoint);
        model.addAttribute("transportType", transportType);
        model.addAttribute("currentUserId", userId);
        model.addAttribute("events", eventService.getVerifiedEvents());

        return "past-groups";
    }


    @GetMapping("/create-form")
    public String showCreateForm(
            @RequestParam(required = false) String start,
            @RequestParam(required = false) String dest,
            @RequestParam(required = false) String transport,
            Model model) {

        GroupEndpoint startEndpoint = GroupEndpoint.parse(start);
        GroupEndpoint destEndpoint = GroupEndpoint.parse(dest);

        model.addAttribute("start", start);
        model.addAttribute("dest", dest);
        model.addAttribute("startEndpoint", startEndpoint);
        model.addAttribute("destEndpoint", destEndpoint);
        model.addAttribute("transport", transport);
        model.addAttribute("events", eventService.getVerifiedEvents());
        model.addAttribute("transportTypes", TransportType.values());

        return "create-group-form";
    }


    @PostMapping("/{groupId}/join")
    public String joinGroup(
            @PathVariable Long groupId,
            @RequestParam(required = false) String start,
            @RequestParam(required = false) String dest,
            @RequestParam(required = false) String transport,
            @AuthenticationPrincipal OidcUser oidcUser) {
        User currentUser = userService.getUserByEmail(oidcUser.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        travelGroupService.joinGroup(groupId, currentUser.getUserId());
        return "redirect:" + buildGroupsRedirect(start, dest, transport);
    }


    @PostMapping("/create")
    public String createGroup(@ModelAttribute CreateGroupRequest request,
                              @RequestParam(required = false, name = "ctxStart") String start,
                              @RequestParam(required = false, name = "ctxDest") String dest,
                              @RequestParam(required = false, name = "ctxTransport") String transport,
                              @AuthenticationPrincipal OidcUser oidcUser) {
        User user = userService.getUserByEmail(oidcUser.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        travelGroupService.createTravelGroup(
                webToServiceGroupChatMapper.toServiceDto(request),
                user.getUserId()
        );
        return "redirect:" + buildGroupsRedirect(start, dest, transport);
    }


    @PostMapping("/{groupId}/leave")
    public String leaveGroup(
            @PathVariable Long groupId,
            @RequestParam(required = false) String start,
            @RequestParam(required = false) String dest,
            @RequestParam(required = false) String transport,
            @AuthenticationPrincipal OidcUser oidcUser) {
        User currentUser = userService.getUserByEmail(oidcUser.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        travelGroupService.leaveGroup(groupId, currentUser.getUserId());
        return "redirect:" + buildGroupsRedirect(start, dest, transport);
    }


    @PostMapping("/{groupId}/cancel")
    @Transactional
    public String cancelGroup(
            @PathVariable Long groupId,
            @RequestParam(required = false) String start,
            @RequestParam(required = false) String dest,
            @RequestParam(required = false) String transport,
            @AuthenticationPrincipal OidcUser oidcUser) {
        User currentUser = userService.getUserByEmail(oidcUser.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        TravelGroup group = travelGroupService.getTravelGroupById(groupId)
                .orElseThrow(() -> new IllegalArgumentException("Group not found: " + groupId));

        if (group.getHost() == null
                || !group.getHost().getUser().getUserId().equals(currentUser.getUserId())) {
            throw new IllegalArgumentException("You are not the host of this group");
        }

        travelGroupService.cancelGroup(groupId);
        return "redirect:" + buildGroupsRedirect(start, dest, transport);
    }


    private Map<Long, String> buildGroupSeatsDisplay(List<TravelGroup> groups, String seatsLeftLabel) {
        Map<Long, String> display = new HashMap<>();
        for (TravelGroup group : groups) {
            if (TransportType.CAR.equals(group.getTransportType()) && group.getAvailableSeats() != null) {
                int available = group.getAvailableSeats() - group.getMembers().size();
                display.put(group.getTravelGroupId(),
                        available + "/" + group.getAvailableSeats() + " " + seatsLeftLabel);
            }
        }
        return display;
    }

    private Map<Long, Map<Long, String>> buildMemberRatings(List<TravelGroup> groups) {
        Map<Long, Map<Long, String>> ratings = new HashMap<>();
        for (TravelGroup group : groups) {
            Map<Long, String> groupRatings = new HashMap<>();
            for (var member : group.getMembers()) {
                groupRatings.put(member.getUser().getUserId(),
                        reviewService.getStarRating(member.getUser().getUserId(), ReviewType.TRAVELLER));
            }
            ratings.put(group.getTravelGroupId(), groupRatings);
        }
        return ratings;
    }

    private String buildGroupsRedirect(String start, String dest, String transport) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromPath("/groups");
        if (start != null && !start.isEmpty()) builder.queryParam("start", start);
        if (dest != null && !dest.isEmpty()) builder.queryParam("dest", dest);
        if (transport != null && !transport.isEmpty()) builder.queryParam("transport", transport);
        return builder.toUriString();
    }
}
