package be.kdg.konnectandgo.controller.mvc;

import be.kdg.konnectandgo.controller.api.dto.UserDto;
import be.kdg.konnectandgo.controller.api.dto.GroupChatDto;
import be.kdg.konnectandgo.service.ChatService;
import be.kdg.konnectandgo.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

@Controller
public class FriendsController {

    private final UserService userService;
    private final ChatService chatService;

    public FriendsController(UserService userService, ChatService chatService) {
        this.userService = userService;
        this.chatService = chatService;
    }

    @GetMapping("/friends")
    @Transactional(readOnly = true)
    public ModelAndView friendsPage(@AuthenticationPrincipal OidcUser oidcUser) {
        var mav = new ModelAndView("friends");
        var currentUser = userService.getUserByEmail(oidcUser.getEmail()).orElseThrow();
        var directChats = chatService.getDirectChatsForUser(oidcUser.getEmail());

        var directChatDtos = directChats.stream()
                .map(chat -> {
                    var otherUser = chat.getMembers().stream()
                            .filter(m -> !m.getUser().getUserId().equals(currentUser.getUserId()))
                            .findFirst()
                            .map(m -> m.getUser());
                    if (otherUser.isPresent()) {
                        var u = otherUser.get();
                        return new GroupChatDto(chat.getGroupChatId(), u.getFirstName() + " " + u.getLastName());
                    }
                    return null;
                })
                .filter(dto -> dto != null)
                .toList();

        var existingChatUserIds = directChats.stream()
                .flatMap(chat -> chat.getMembers().stream())
                .map(m -> m.getUser().getUserId())
                .filter(id -> !id.equals(currentUser.getUserId()))
                .toList();

        mav.addObject("chats", directChatDtos);
        mav.addObject("existingChatUserIds", existingChatUserIds);
        return mav;
    }

    @GetMapping("/dm/{userId}")
    public ModelAndView dmPage(@PathVariable Long userId,
                               @AuthenticationPrincipal OidcUser oidcUser) {
        var currentUser = userService.getUserByEmail(oidcUser.getEmail()).orElseThrow();

        if (userId.equals(currentUser.getUserId())) {
            return new ModelAndView("redirect:/friends");
        }

        var otherUser = userService.getUserById(userId);
        if (otherUser.isEmpty()) {
            return new ModelAndView("redirect:/friends");
        }

        var dmChat = chatService.getOrCreateDmChat(currentUser.getUserId(), userId);
        return new ModelAndView("redirect:/chat/" + dmChat.getGroupChatId());
    }
}
