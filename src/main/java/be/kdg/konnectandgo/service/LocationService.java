package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.controller.api.dto.LiveLocationEventDto;
import be.kdg.konnectandgo.controller.api.dto.LiveLocationSessionDto;
import be.kdg.konnectandgo.controller.api.dto.MessageDto;
import be.kdg.konnectandgo.controller.api.dto.StartLiveLocationRequest.LiveLocationDuration;
import be.kdg.konnectandgo.domain.LiveLocationSession;
import be.kdg.konnectandgo.domain.Message;
import be.kdg.konnectandgo.repository.GroupChatRepository;
import be.kdg.konnectandgo.repository.LiveLocationSessionRepository;
import be.kdg.konnectandgo.repository.MessageRepository;
import be.kdg.konnectandgo.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class LocationService {

    private static final Logger log = LoggerFactory.getLogger(LocationService.class);

    private final MessageRepository messageRepository;
    private final LiveLocationSessionRepository liveLocationSessionRepository;
    private final GroupChatRepository groupChatRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public LocationService(MessageRepository messageRepository,
                           LiveLocationSessionRepository liveLocationSessionRepository,
                           GroupChatRepository groupChatRepository,
                           UserRepository userRepository,
                           SimpMessagingTemplate messagingTemplate) {
        this.messageRepository = messageRepository;
        this.liveLocationSessionRepository = liveLocationSessionRepository;
        this.groupChatRepository = groupChatRepository;
        this.userRepository = userRepository;
        this.messagingTemplate = messagingTemplate;
    }

    @Transactional
    public Optional<MessageDto> sendStaticLocation(Long userId, Long chatId, double latitude, double longitude) {
        var chat = groupChatRepository.findById(chatId);
        var user = userRepository.findById(userId);
        if (chat.isEmpty() || user.isEmpty()) return Optional.empty();
        if (!isMember(chatId, userId)) return Optional.empty();

        var message = new Message(user.get(), chat.get(), latitude, longitude);
        var saved = messageRepository.save(message);
        var dto = MessageDto.from(saved);
        messagingTemplate.convertAndSend("/topic/chat/" + chatId, dto);
        return Optional.of(dto);
    }

    @Transactional
    public Optional<LiveLocationSessionDto> startLiveLocation(Long userId, Long chatId, LiveLocationDuration duration) {
        var chat = groupChatRepository.findById(chatId);
        var user = userRepository.findById(userId);
        if (chat.isEmpty() || user.isEmpty()) return Optional.empty();
        if (!isMember(chatId, userId)) return Optional.empty();

        liveLocationSessionRepository
                .findFirstByUser_UserIdAndGroupChat_GroupChatIdAndActiveTrue(userId, chatId)
                .ifPresent(existing -> {
                    existing.stop();
                    liveLocationSessionRepository.save(existing);
                    broadcastStop(existing);
                });

        var endTime = LocalDateTime.now().plusMinutes(duration.getMinutes());
        var session = new LiveLocationSession(chat.get(), user.get(), endTime);
        var saved = liveLocationSessionRepository.save(session);

        broadcast(LiveLocationEventDto.EVENT_START, saved);
        return Optional.of(LiveLocationSessionDto.from(saved));
    }

    @Transactional
    public boolean updateLiveLocation(Long userId, Long sessionId, double latitude, double longitude) {
        var session = liveLocationSessionRepository.findByIdAndUser_UserIdAndActiveTrue(sessionId, userId);
        if (session.isEmpty()) return false;

        var s = session.get();
        if (s.isExpired(LocalDateTime.now())) {
            s.stop();
            liveLocationSessionRepository.save(s);
            broadcastStop(s);
            return false;
        }

        s.updateLocation(latitude, longitude);
        liveLocationSessionRepository.save(s);
        broadcast(LiveLocationEventDto.EVENT_UPDATE, s);
        return true;
    }

    @Transactional
    public boolean stopLiveLocation(Long userId, Long sessionId) {
        var session = liveLocationSessionRepository.findByIdAndUser_UserIdAndActiveTrue(sessionId, userId);
        if (session.isEmpty()) return false;

        var s = session.get();
        s.stop();
        liveLocationSessionRepository.save(s);
        broadcastStop(s);
        return true;
    }

    public List<LiveLocationSessionDto> getActiveSessions(Long chatId) {
        return liveLocationSessionRepository.findActiveByGroupChatId(chatId).stream()
                .map(LiveLocationSessionDto::from)
                .toList();
    }

    @Scheduled(fixedDelayString = "${location.live.expire-check-ms:30000}")
    @Transactional
    public void expireSessions() {
        var now = LocalDateTime.now();
        var expired = liveLocationSessionRepository.findExpired(now);
        if (expired.isEmpty()) return;

        log.debug("Expiring {} live location session(s)", expired.size());
        for (var s : expired) {
            s.stop();
            liveLocationSessionRepository.save(s);
            broadcastStop(s);
        }
    }

    private boolean isMember(Long chatId, Long userId) {
        return groupChatRepository.findById(chatId)
                .map(gc -> gc.getMembers().stream().anyMatch(m -> m.getUser().getUserId().equals(userId)))
                .orElse(false);
    }

    private void broadcast(String eventType, LiveLocationSession session) {
        var dto = new LiveLocationEventDto(
                eventType,
                session.getId(),
                session.getGroupChat().getGroupChatId(),
                session.getUser().getUserId(),
                session.getUser().getFirstName(),
                session.getLastLat(),
                session.getLastLng(),
                session.getStartTime().toString(),
                session.getEndTime().toString()
        );
        messagingTemplate.convertAndSend("/topic/chat/" + session.getGroupChat().getGroupChatId(), dto);
    }

    private void broadcastStop(LiveLocationSession session) {
        broadcast(LiveLocationEventDto.EVENT_STOP, session);
    }
}
