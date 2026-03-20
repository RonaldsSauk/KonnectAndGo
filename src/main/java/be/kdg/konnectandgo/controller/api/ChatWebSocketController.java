package be.kdg.konnectandgo.controller.api;

import be.kdg.konnectandgo.controller.api.dto.MessageDto;
import be.kdg.konnectandgo.controller.api.dto.SendMessageRequest;
import be.kdg.konnectandgo.service.ChatService;
import be.kdg.konnectandgo.service.UserService;
import be.kdg.konnectandgo.util.TimeFormatter;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
public class ChatWebSocketController {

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
        var user = userService.getUserByEmail(principal.getName()).orElseThrow();

        chatService.sendMessage(user.getUserId(), groupChatId, request.content())
                .ifPresent(message -> {
                    var dto = new MessageDto(
                            message.getMessageId(),
                            message.getSender().getUserId(),
                            message.getSender().getFirstName(),
                            message.getContent(),
                            TimeFormatter.format(message.getSentAt())
                    );
                    messagingTemplate.convertAndSend("/topic/chat/" + groupChatId, dto);
                });
    }
}
