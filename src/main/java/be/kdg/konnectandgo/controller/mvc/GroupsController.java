package be.kdg.konnectandgo.controller.mvc;

import be.kdg.konnectandgo.controller.api.dto.CreateGroupRequest;
import be.kdg.konnectandgo.controller.mappers.WebToServiceGroupChatMapper;
import be.kdg.konnectandgo.domain.TransportType;
import be.kdg.konnectandgo.domain.TravelGroup;
import be.kdg.konnectandgo.domain.User;
import be.kdg.konnectandgo.service.EventService;
import be.kdg.konnectandgo.service.TravelGroupService;
import be.kdg.konnectandgo.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@Controller
@RequestMapping("/groups")
public class GroupsController {

    private final TravelGroupService travelGroupService;
    private final EventService eventService;
    private final UserService userService;
    private final WebToServiceGroupChatMapper webToServiceGroupChatMapper;

    public GroupsController(TravelGroupService travelGroupService, EventService eventService,
                            UserService userService, WebToServiceGroupChatMapper webToServiceGroupChatMapper) {
        this.travelGroupService = travelGroupService;
        this.eventService = eventService;
        this.userService = userService;
        this.webToServiceGroupChatMapper = webToServiceGroupChatMapper;
    }


    @GetMapping
    @Transactional
    public String showGroups(
            @RequestParam(required = false) Long startEventId,
            @RequestParam(required = false) Long destEventId,
            @RequestParam(required = false) String transport,
            Model model,
            @AuthenticationPrincipal OidcUser oidcUser) {

        User currentUser = userService.getUserByEmail(oidcUser.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Long userId = currentUser.getUserId();

        TransportType transportType = transport != null
                ? TransportType.valueOf(transport.toUpperCase())
                : null;

        List<TravelGroup> groups = travelGroupService.getFilteredGroups(startEventId, destEventId, transportType);

        model.addAttribute("groups", groups);
        model.addAttribute("transportType", transportType);
        model.addAttribute("currentUserId", userId);
        model.addAttribute("startEventId", startEventId);
        model.addAttribute("destEventId", destEventId);
        model.addAttribute("events", eventService.getAllEvents());

        List<TravelGroup> userHostedGroups = travelGroupService.getGroupsHostedByUser(userId);
        model.addAttribute("userIsHosting", !userHostedGroups.isEmpty());
        if (!userHostedGroups.isEmpty()) {
            model.addAttribute("hostingGroupId", userHostedGroups.get(0).getTravelGroupId());
        }

        return "groups";
    }


    @GetMapping("/create-form")
    public String showCreateForm(
            @RequestParam(required = false) Long startEventId,
            @RequestParam(required = false) Long destEventId,
            @RequestParam(required = false) String transport,
            Model model) {

        model.addAttribute("startEventId", startEventId);
        model.addAttribute("destEventId", destEventId);
        model.addAttribute("transport", transport);
        model.addAttribute("events", eventService.getAllEvents());

        return "create-group-form";
    }


    @PostMapping("/join")
    public String joinGroup(
            @RequestParam Long groupId,
            @RequestParam(required = false) Long startEventId,
            @RequestParam(required = false) Long destEventId,
            @RequestParam(required = false) String transport,
            @AuthenticationPrincipal OidcUser oidcUser) {

        User currentUser = userService.getUserByEmail(oidcUser.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        travelGroupService.joinGroup(groupId, currentUser.getUserId());

        return "redirect:/groups";
    }


    @PostMapping("/create")
    public String createGroup(
            @ModelAttribute CreateGroupRequest request,
            @AuthenticationPrincipal OidcUser oidcUser) {

        User user = userService.getUserByEmail(oidcUser.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        travelGroupService.createTravelGroupForEvent(
                webToServiceGroupChatMapper.toServiceDto(request),
                user.getUserId()
        );

        return "redirect:/groups";
    }


    @PostMapping("/leave")
    public String leaveGroup(
            @RequestParam Long groupId,
            @RequestParam(required = false) Long startEventId,
            @RequestParam(required = false) Long destEventId,
            @RequestParam(required = false) String transport,
            @AuthenticationPrincipal OidcUser oidcUser) {

        User currentUser = userService.getUserByEmail(oidcUser.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        travelGroupService.leaveGroup(groupId, currentUser.getUserId());

        return "redirect:/groups";
    }


    @PostMapping("/cancel")
    @Transactional
    public String cancelGroup(
            @RequestParam Long groupId,
            @RequestParam(required = false) Long startEventId,
            @RequestParam(required = false) Long destEventId,
            @RequestParam(required = false) String transport,
            @AuthenticationPrincipal OidcUser oidcUser) {

        User currentUser = userService.getUserByEmail(oidcUser.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        TravelGroup group = travelGroupService.getTravelGroupById(groupId)
                .orElseThrow(() -> new IllegalArgumentException("Group not found: " + groupId));

        if (group.getHost() == null || !group.getHost().getUser().getUserId().equals(currentUser.getUserId())) {
            throw new IllegalArgumentException("You are not the host of this group");
        }

        travelGroupService.cancelGroup(groupId);

        return "redirect:/groups";
    }
}
