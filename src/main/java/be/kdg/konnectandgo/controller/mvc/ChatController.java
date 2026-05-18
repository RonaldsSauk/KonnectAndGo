package be.kdg.konnectandgo.controller.mvc;

import be.kdg.konnectandgo.controller.api.dto.GroupChatDto;
import be.kdg.konnectandgo.controller.api.dto.MessageDto;
import be.kdg.konnectandgo.controller.api.dto.ChatDto;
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

import java.util.ArrayList;
import java.util.List;

@Controller
public class ChatController {

    private final ChatService chatService;
    private final UserService userService;

    public ChatController(ChatService chatService, UserService userService) {
        this.chatService = chatService;
        this.userService = userService;
    }

    @GetMapping("/chats")
    @Transactional(readOnly = true)
    public ModelAndView chatsPage(@AuthenticationPrincipal OidcUser oidcUser) {
        var currentUser = userService.getUserByEmail(oidcUser.getEmail()).orElseThrow();
        var mav = new ModelAndView("chats");

        List<ChatDto> allChats = new ArrayList<>();

        // Add direct messages
        var directChats = chatService.getDirectChatsForUser(oidcUser.getEmail());
        var directChatDtos = directChats.stream()
                .map(chat -> {
                    var otherUser = chat.getMembers().stream()
                            .filter(m -> !m.getUser().getUserId().equals(currentUser.getUserId()))
                            .findFirst()
                            .map(m -> m.getUser());
                    if (otherUser.isPresent()) {
                        var u = otherUser.get();
                        var lastMessageTime = chatService.getLastMessageTime(chat.getGroupChatId());
                        return new ChatDto(chat.getGroupChatId(), u.getFirstName() + " " + u.getLastName(), true, lastMessageTime);
                    }
                    return null;
                })
                .filter(dto -> dto != null)
                .toList();
        allChats.addAll(directChatDtos);

        // Add group chats
        var groupChats = chatService.getGroupChatsForUser(oidcUser.getEmail());
        var groupChatDtos = groupChats.stream()
                .map(gc -> {
                    var lastMessageTime = chatService.getLastMessageTime(gc.getGroupChatId());
                    return new ChatDto(gc.getGroupChatId(), gc.getGroupTitle(), false, lastMessageTime);
                })
                .toList();
        allChats.addAll(groupChatDtos);

        // Sort all chats by last message time (most recent first)
        allChats = allChats.stream()
                .sorted((a, b) -> b.lastMessageTime().compareTo(a.lastMessageTime()))
                .toList();

        var existingChatUserIds = directChats.stream()
                .flatMap(chat -> chat.getMembers().stream())
                .map(m -> m.getUser().getUserId())
                .filter(id -> !id.equals(currentUser.getUserId()))
                .toList();

        mav.addObject("chats", allChats);
        mav.addObject("currentUserId", currentUser.getUserId());
        mav.addObject("existingChatUserIds", existingChatUserIds);
        return mav;
    }

    @GetMapping("/groupchats")
    public ModelAndView redirectGroupChats() {
        return new ModelAndView("redirect:/chats");
    }

    @GetMapping("/friends")
    public ModelAndView redirectFriends() {
        return new ModelAndView("redirect:/chats");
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
