package be.kdg.konnectandgo.controller.mvc;

import be.kdg.konnectandgo.controller.api.dto.GroupChatDto;
import be.kdg.konnectandgo.controller.api.dto.MessageDto;
import be.kdg.konnectandgo.domain.GroupChat;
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
public class ChatController {

    private final ChatService chatService;
    private final UserService userService;

    public ChatController(ChatService chatService, UserService userService) {
        this.chatService = chatService;
        this.userService = userService;
    }

    @GetMapping("/chats")
    public ModelAndView chatsHub() {
        return new ModelAndView("chats");
    }

    @GetMapping("/groupchats")
    public ModelAndView groupChatsPage(@AuthenticationPrincipal OidcUser oidcUser) {
        var currentUser = userService.getUserByEmail(oidcUser.getEmail()).orElseThrow();
        var mav = new ModelAndView("groupchats");
        var chats = chatService.getGroupChatsForUser(oidcUser.getEmail()).stream()
                .map(gc -> new GroupChatDto(gc.getGroupChatId(), gc.getGroupTitle()))
                .toList();
        mav.addObject("chats", chats);
        mav.addObject("currentUserId", currentUser.getUserId());
        return mav;
    }

    @GetMapping("/chat/{groupChatId}")
    @Transactional(readOnly = true)
    public ModelAndView chatPage(@PathVariable Long groupChatId,
                                 @AuthenticationPrincipal OidcUser oidcUser) {
        if (!chatService.isUserMemberOfChat(oidcUser.getEmail(), groupChatId)) {
            return new ModelAndView("redirect:/groupchats");
        }

        var currentUser = userService.getUserByEmail(oidcUser.getEmail()).orElseThrow();

        var mav = new ModelAndView("chat");

        var messages = chatService.getMessages(groupChatId).stream()
                .map(MessageDto::from)
                .toList();

        var groupChat = chatService.getGroupChat(groupChatId).orElseThrow();
        var groupTitle = groupChat.isDirect() ?
                groupChat.getMembers().stream()
                        .filter(m -> !m.getUser().getUserId().equals(currentUser.getUserId()))
                        .findFirst()
                        .map(m -> m.getUser().getFirstName() + " " + m.getUser().getLastName())
                        .orElse("Direct Message")
                : groupChat.getGroupTitle();

        mav.addObject("groupChatId", groupChatId);
        mav.addObject("groupTitle", groupTitle);
        mav.addObject("currentUserId", currentUser.getUserId());
        mav.addObject("messages", messages);
        return mav;
    }
}
