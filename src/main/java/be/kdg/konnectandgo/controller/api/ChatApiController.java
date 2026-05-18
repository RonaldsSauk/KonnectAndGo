package be.kdg.konnectandgo.controller.api;

import be.kdg.konnectandgo.controller.api.dto.*;
import be.kdg.konnectandgo.service.ChatService;
import be.kdg.konnectandgo.service.ReportService;
import be.kdg.konnectandgo.service.UserService;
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
    private final ReportService reportService;

    public ChatApiController(ChatService chatService, UserService userService, ReportService reportService) {
        this.chatService = chatService;
        this.userService = userService;
        this.reportService = reportService;
    }

    @PostMapping
    public ResponseEntity<GroupChatDto> createGroupChat(@RequestBody @Valid NewGroupChatRequest request,
                                                        @AuthenticationPrincipal OidcUser oidcUser) {
        var groupChat = chatService.createGroupChat(request.title());
        var user = userService.getUserByEmail(oidcUser.getEmail());
        user.ifPresent(value -> chatService.addMember(groupChat.getGroupChatId(), value.getUserId()));
        return new ResponseEntity<>(new GroupChatDto(groupChat.getGroupChatId(), groupChat.getGroupTitle()), CREATED);
    }

    @PostMapping("/{groupChatId}/members")
    public ResponseEntity<AddMemberResponseDto> addMember(@PathVariable Long groupChatId,
                                                           @RequestBody @Valid AddMemberRequest request) {
        var user = userService.getUserById(request.userId());
        if (user.isEmpty()) return ResponseEntity.notFound().build();

        var newGroupChat = chatService.addMemberAndCreateGroupIfNeeded(groupChatId, request.userId());
        if (newGroupChat.isPresent()) {
            return ResponseEntity.status(CREATED).body(new AddMemberResponseDto(newGroupChat.get().getGroupChatId(), true));
        }

        boolean added = chatService.addMember(groupChatId, request.userId());
        if (!added) return ResponseEntity.status(CONFLICT).build();

        return ResponseEntity.status(CREATED).body(new AddMemberResponseDto(null, false));
    }

    @GetMapping("/{groupChatId}/messages")
    public ResponseEntity<List<MessageDto>> getMessages(@PathVariable Long groupChatId) {
        var messages = chatService.getMessages(groupChatId);

        if (messages.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        var messageDtoList = messages.stream()
                .map(MessageDto::from)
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

    @PostMapping("/{groupChatId}/report")
    public ResponseEntity<Void> reportMessage(@PathVariable Long groupChatId,
                                              @RequestBody @Valid ReportMessageRequest request,
                                              @AuthenticationPrincipal OidcUser oidcUser) {
        var currentUser = userService.getUserByEmail(oidcUser.getEmail()).orElseThrow();
        var message = chatService.getMessageById(request.messageId()).orElse(null);

        if (message == null) {
            return ResponseEntity.notFound().build();
        }

        reportService.createReport(
                currentUser.getUserId(),
                message.getSender().getUserId(),
                request.messageId(),
                request.description()
        );

        return ResponseEntity.status(CREATED).build();
    }

    @DeleteMapping("/{groupChatId}")
    public ResponseEntity<Void> deleteChat(@PathVariable Long groupChatId,
                                           @AuthenticationPrincipal OidcUser oidcUser) {
        var currentUser = userService.getUserByEmail(oidcUser.getEmail()).orElseThrow();
        chatService.hideChat(groupChatId, currentUser.getUserId());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{groupChatId}/report-chat")
    public ResponseEntity<Void> reportChat(@PathVariable Long groupChatId,
                                           @RequestBody @Valid ReportChatRequest request,
                                           @AuthenticationPrincipal OidcUser oidcUser) {
        var currentUser = userService.getUserByEmail(oidcUser.getEmail()).orElseThrow();
        reportService.createChatReport(currentUser.getUserId(), groupChatId, request.reason());
        return ResponseEntity.status(CREATED).build();
    }

    @GetMapping("/{groupChatId}/members")
    public ResponseEntity<List<MemberDto>> getChatMembers(@PathVariable Long groupChatId,
                                                           @AuthenticationPrincipal OidcUser oidcUser) {
        var members = chatService.getMembersForChat(groupChatId);
        var currentUser = userService.getUserByEmail(oidcUser.getEmail());
        boolean currentUserIsAdmin = currentUser.isPresent() && chatService.isUserAdmin(groupChatId, currentUser.get().getUserId());

        var memberDtos = members.stream()
                .map(m -> new MemberDto(
                        m.getUser().getUserId(),
                        m.getUser().getFirstName(),
                        m.getUser().getLastName(),
                        m.getUser().getEmail(),
                        m.isAdmin(),
                        m.getLastReadAt()
                ))
                .toList();
        return ResponseEntity.ok(memberDtos);
    }

    @PutMapping("/{groupChatId}/title")
    public ResponseEntity<Void> updateChatTitle(@PathVariable Long groupChatId,
                                                 @RequestBody @Valid UpdateChatTitleRequest request) {
        chatService.updateChatTitle(groupChatId, request.title());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{groupChatId}/info")
    public ResponseEntity<ChatInfoDto> getChatInfo(@PathVariable Long groupChatId) {
        var chat = chatService.getGroupChat(groupChatId);
        if (chat.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        var members = chatService.getMembersForChat(groupChatId);
        return ResponseEntity.ok(new ChatInfoDto(chat.get().isDirect(), members.size()));
    }

    @DeleteMapping("/{groupChatId}/members/{userIdToRemove}")
    public ResponseEntity<Void> removeMember(@PathVariable Long groupChatId,
                                             @PathVariable Long userIdToRemove,
                                             @AuthenticationPrincipal OidcUser oidcUser) {
        var currentUser = userService.getUserByEmail(oidcUser.getEmail()).orElseThrow();
        boolean removed = chatService.removeMember(groupChatId, userIdToRemove, currentUser.getUserId());
        if (!removed) return ResponseEntity.status(403).build();
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/unread-counts")
    public ResponseEntity<List<ChatUnreadCountDto>> getUnreadCounts(@AuthenticationPrincipal OidcUser oidcUser) {
        if (oidcUser == null) {
            return ResponseEntity.status(401).build();
        }
        var currentUser = userService.getUserByEmail(oidcUser.getEmail());
        if (currentUser.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        var unreadChats = chatService.getChatsWithUnreadMessages(currentUser.get().getUserId());
        var unreadCounts = unreadChats.stream()
                .map(chatId -> new ChatUnreadCountDto(chatId, chatService.getUnreadCount(currentUser.get().getUserId(), chatId)))
                .toList();
        return ResponseEntity.ok(unreadCounts);
    }
}
