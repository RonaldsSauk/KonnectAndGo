package be.kdg.konnectandgo.controller.api;

import be.kdg.konnectandgo.controller.api.dto.*;
import be.kdg.konnectandgo.service.ChatService;
import be.kdg.konnectandgo.service.UserService;
import be.kdg.konnectandgo.util.TimeFormatter;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import java.util.List;

import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.CREATED;

@RestController
@RequestMapping("/api/chats")
public class ChatApiController {

    private final ChatService chatService;
    private final UserService userService;

    public ChatApiController(ChatService chatService, UserService userService) {
        this.chatService = chatService;
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<GroupChatDto> createGroupChat(@RequestBody @Valid NewGroupChatRequest request,
                                                        @AuthenticationPrincipal OidcUser oidcUser) {
        var groupChat = chatService.createGroupChat(request.title());
        var user = userService.getUserByEmail(oidcUser.getGivenName());
        user.ifPresent(value -> chatService.addMember(groupChat.getGroupChatId(), value.getUserId()));
        return new ResponseEntity<>(new GroupChatDto(groupChat.getGroupChatId(), groupChat.getGroupTitle()), CREATED);
    }

    @PostMapping("/{groupChatId}/members")
    public ResponseEntity<Void> addMember(@PathVariable Long groupChatId,
                                          @RequestBody @Valid AddMemberRequest request) {
        var user = userService.getUserById(request.userId());
        if (user.isEmpty()) return ResponseEntity.notFound().build();

        boolean added = chatService.addMember(groupChatId, request.userId());
        if (!added) return ResponseEntity.status(CONFLICT).build();

        return ResponseEntity.status(CREATED).build();
    }

    @GetMapping("/{groupChatId}/messages")
    public ResponseEntity<List<MessageDto>> getMessages(@PathVariable Long groupChatId) {
        var messages = chatService.getMessages(groupChatId);

        if (messages.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        var messageDtoList = messages.stream()
                .map(m -> new MessageDto(
                        m.getMessageId(),
                        m.getSender().getUserId(),
                        m.getSender().getFirstName(),
                        m.getContent(),
                        TimeFormatter.format(m.getSentAt())
                ))
                .toList();

        return ResponseEntity.ok(messageDtoList);
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserDto>> getAllUsers() {
        var users = userService.getAllUsers().stream()
                .map(u -> new UserDto(u.getUserId(), u.getFirstName(), u.getLastName(), u.getEmail()))
                .toList();
        return ResponseEntity.ok(users);
    }
}
