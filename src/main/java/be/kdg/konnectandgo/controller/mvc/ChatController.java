package be.kdg.konnectandgo.controller.mvc;

import be.kdg.konnectandgo.controller.api.dto.GroupChatDto;
import be.kdg.konnectandgo.controller.api.dto.MessageDto;
import be.kdg.konnectandgo.domain.GroupChat;
import be.kdg.konnectandgo.security.AppUserDetails;
import be.kdg.konnectandgo.service.ChatService;
import be.kdg.konnectandgo.service.UserService;
import be.kdg.konnectandgo.util.TimeFormatter;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class ChatController {

    private final ChatService chatService;
    private final UserService userService;

    public ChatController(ChatService chatService, UserService userService) {
        this.chatService = chatService;
        this.userService = userService;
    }

    @GetMapping("/chats")
    public ModelAndView chatsPage(@AuthenticationPrincipal AppUserDetails userDetails) {
        var mav = new ModelAndView("chats");
        var chats = chatService.getGroupChatsForUser(userDetails.getUsername()).stream()
                .map(gc -> new GroupChatDto(gc.getGroupChatId(), gc.getGroupTitle()))
                .toList();
        mav.addObject("chats", chats);
        return mav;
    }

    @GetMapping("/chat/{groupChatId}")
    public ModelAndView chatPage(@PathVariable Long groupChatId,
                                 @AuthenticationPrincipal AppUserDetails userDetails) {
        if (!chatService.isUserMemberOfChat(userDetails.getUsername(), groupChatId)) {
            return new ModelAndView("redirect:/chats");
        }

        var currentUser = userService.getUserByEmail(userDetails.getUsername()).orElseThrow();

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
