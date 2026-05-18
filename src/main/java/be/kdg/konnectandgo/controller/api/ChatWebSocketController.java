package be.kdg.konnectandgo.controller.api;

import be.kdg.konnectandgo.controller.api.dto.*;
import be.kdg.konnectandgo.service.ChatService;
import be.kdg.konnectandgo.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
public class ChatWebSocketController {

    private static final Logger log = LoggerFactory.getLogger(ChatWebSocketController.class);

    private final ChatService chatService;
    private final UserService userService;
    private final SimpMessagingTemplate messagingTemplate;

    public ChatWebSocketController(ChatService chatService, UserService userService, SimpMessagingTemplate messagingTemplate) {
        this.chatService = chatService;
        this.userService = userService;
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/chat/{groupChatId}")
    public void sendMessage(@DestinationVariable Long groupChatId,
                            @Payload SendMessageRequest request,
                            Principal principal) {
        log.debug("sendMessage called: groupChatId={}, principal={}, content={}",
                groupChatId, principal != null ? principal.getName() : "NULL", request.content());

        if (principal == null) {
            log.warn("Principal is null — WebSocket message rejected");
            return;
        }

        var user = userService.getUserByOriginalId(principal.getName());
        if (user.isEmpty()) {
            log.warn("User not found for originalId: {} — WebSocket message rejected", principal.getName());
            return;
        }

        chatService.sendMessage(user.get().getUserId(), groupChatId, request.content())
                .ifPresentOrElse(message -> {
                    var dto = MessageDto.from(message);
                    log.debug("Broadcasting message {} to /topic/chat/{}", message.getMessageId(), groupChatId);
                    messagingTemplate.convertAndSend("/topic/chat/" + groupChatId, dto);

                    // Send chat list updates and unread count updates to all members
                    var chatMembers = chatService.getMembersForChat(groupChatId);
                    var chat = chatService.getGroupChat(groupChatId);
                    var lastMessageTime = chatService.getLastMessageTime(groupChatId);

                    if (chat.isPresent()) {
                        var chatTitle = chat.get().getGroupTitle();
                        var chatListUpdate = new ChatDto(groupChatId, chatTitle, chat.get().isDirect(), lastMessageTime);

                        chatMembers.forEach(member -> {
                            // Send chat list update
                            messagingTemplate.convertAndSendToUser(member.getUser().getOriginalId(), "/queue/chat-list-update", chatListUpdate);

                            // Send unread count update to other users
                            if (!member.getUser().getUserId().equals(user.get().getUserId())) {
                                int unreadCount = chatService.getUnreadCount(member.getUser().getUserId(), groupChatId);
                                var unreadDto = new ChatUnreadCountDto(groupChatId, unreadCount);
                                messagingTemplate.convertAndSendToUser(member.getUser().getOriginalId(), "/queue/unread-count", unreadDto);
                            }
                        });
                    }
                }, () -> log.warn("sendMessage returned empty for userId={}, groupChatId={}", user.get().getUserId(), groupChatId));
    }

    @MessageMapping("/chat/{groupChatId}/mark-read")
    public void markChatAsRead(@DestinationVariable Long groupChatId,
                               Principal principal) {
        log.debug("markChatAsRead called: groupChatId={}, principal={}", groupChatId, principal != null ? principal.getName() : "NULL");

        if (principal == null) {
            log.warn("Principal is null — mark-read rejected");
            return;
        }

        var user = userService.getUserByOriginalId(principal.getName());
        if (user.isEmpty()) {
            log.warn("User not found for originalId: {} — mark-read rejected", principal.getName());
            return;
        }

        chatService.markChatAsRead(user.get().getUserId(), groupChatId);
        int unreadCount = chatService.getUnreadCount(user.get().getUserId(), groupChatId);
        var unreadDto = new ChatUnreadCountDto(groupChatId, unreadCount);
        log.debug("Broadcasting unread count to /topic/chat/{}/unread for user {}: {}", groupChatId, user.get().getUserId(), unreadCount);
        messagingTemplate.convertAndSendToUser(user.get().getOriginalId(), "/queue/unread-count", unreadDto);
    }
}
