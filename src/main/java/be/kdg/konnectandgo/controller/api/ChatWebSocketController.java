package be.kdg.konnectandgo.controller.api;

import be.kdg.konnectandgo.controller.api.dto.MessageDto;
import be.kdg.konnectandgo.controller.api.dto.SendMessageRequest;
import be.kdg.konnectandgo.service.ChatService;
import be.kdg.konnectandgo.service.UserService;
import be.kdg.konnectandgo.util.TimeFormatter;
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

        var user = userService.getUserByOriginalId(principal.getName())
                .orElseThrow(() -> new IllegalStateException("No user found for originalId: " + principal.getName()));

        chatService.sendMessage(user.getUserId(), groupChatId, request.content())
                .ifPresentOrElse(message -> {
                    var dto = new MessageDto(
                            message.getMessageId(),
                            message.getSender().getUserId(),
                            message.getSender().getFirstName(),
                            message.getContent(),
                            TimeFormatter.format(message.getSentAt())
                    );
                    log.debug("Broadcasting message {} to /topic/chat/{}", message.getMessageId(), groupChatId);
                    messagingTemplate.convertAndSend("/topic/chat/" + groupChatId, dto);
                }, () -> log.warn("sendMessage returned empty for userId={}, groupChatId={}", user.getUserId(), groupChatId));
    }
}
