package be.kdg.konnectandgo.controller.mvc;

import be.kdg.konnectandgo.controller.api.dto.GroupChatDto;
import be.kdg.konnectandgo.controller.api.dto.MessageDto;
import be.kdg.konnectandgo.domain.GroupChat;
import be.kdg.konnectandgo.service.ChatService;
import be.kdg.konnectandgo.service.UserService;
import be.kdg.konnectandgo.util.TimeFormatter;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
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
    public ModelAndView chatsPage(@AuthenticationPrincipal OidcUser oidcUser) {
        var mav = new ModelAndView("chats");
        var chats = chatService.getGroupChatsForUser(oidcUser.getGivenName()).stream()
                .map(gc -> new GroupChatDto(gc.getGroupChatId(), gc.getGroupTitle()))
                .toList();
        mav.addObject("chats", chats);
        return mav;
    }

    @GetMapping("/chat/{groupChatId}")
    public ModelAndView chatPage(@PathVariable Long groupChatId,
                                 @AuthenticationPrincipal OidcUser oidcUser) {
        if (!chatService.isUserMemberOfChat(oidcUser.getGivenName(), groupChatId)) {
            return new ModelAndView("redirect:/chats");
        }

        var currentUser = userService.getUserByEmail(oidcUser.getGivenName()).orElseThrow();

        var mav = new ModelAndView("chat");

        var messages = chatService.getMessages(groupChatId).stream()
                .map(m -> new MessageDto(
                        m.getMessageId(),
                        m.getSender().getUserId(),
                        m.getSender().getFirstName(),
                        m.getContent(),
                        TimeFormatter.format(m.getSentAt())
                ))
                .toList();

        var groupTitle = chatService.getGroupChat(groupChatId)
                .map(GroupChat::getGroupTitle)
                .orElse("Group Chat");

        mav.addObject("groupChatId", groupChatId);
        mav.addObject("groupTitle", groupTitle);
        mav.addObject("currentUserId", currentUser.getUserId());
        mav.addObject("messages", messages);
        return mav;
    }
}
