package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.GroupChat;
import be.kdg.konnectandgo.domain.GroupChatMember;
import be.kdg.konnectandgo.domain.Message;
import be.kdg.konnectandgo.domain.User;
import be.kdg.konnectandgo.repository.GroupChatMemberRepository;
import be.kdg.konnectandgo.repository.GroupChatRepository;
import be.kdg.konnectandgo.repository.MessageRepository;
import be.kdg.konnectandgo.repository.TravelGroupRepository;
import be.kdg.konnectandgo.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ChatService {

    private final MessageRepository messageRepository;
    private final TravelGroupRepository travelGroupRepository;
    private final UserRepository userRepository;
    private final GroupChatRepository groupChatRepository;
    private final GroupChatMemberRepository groupChatMemberRepository;

    public ChatService(MessageRepository messageRepository, TravelGroupRepository travelGroupRepository,
                       UserRepository userRepository, GroupChatRepository groupChatRepository,
                       GroupChatMemberRepository groupChatMemberRepository) {
        this.messageRepository = messageRepository;
        this.travelGroupRepository = travelGroupRepository;
        this.userRepository = userRepository;
        this.groupChatRepository = groupChatRepository;
        this.groupChatMemberRepository = groupChatMemberRepository;
    }

    @Transactional
    public GroupChat createGroupChat(String title) {
        var groupChat = new GroupChat(title, null);
        return groupChatRepository.save(groupChat);
    }

    @Transactional
    public Optional<GroupChat> createAndLinkGroupChat(Long travelGroupId, String chatTitle,
                                                      Integer availableSeats, String departureTime,
                                                      String notes) {
        var travelGroup = travelGroupRepository.findById(travelGroupId).orElse(null);
        if (travelGroup == null) return Optional.empty();

        if (availableSeats != null) travelGroup.setAvailableSeats(availableSeats);
        if (departureTime != null) travelGroup.setDepartureTime(departureTime);
        if (notes != null && !notes.isEmpty()) travelGroup.setNotes(notes);

        var groupChat = new GroupChat(chatTitle, travelGroup);
        var savedGroupChat = groupChatRepository.save(groupChat);
        travelGroup.setGroupChat(savedGroupChat);
        travelGroupRepository.save(travelGroup);

        return Optional.of(savedGroupChat);
    }

    public Optional<Message> sendMessage(Long userId, Long groupChatId, String content) {
        var groupChat = groupChatRepository.findById(groupChatId);
        var sender = userRepository.findById(userId);
        if (groupChat.isEmpty() || sender.isEmpty()) {
            return Optional.empty();
        }
        var message = new Message(sender.get(), groupChat.get(), content);
        return Optional.of(messageRepository.save(message));
    }

    public List<Message> getMessages(Long groupChatId) {
        return messageRepository.findByGroupChatId(groupChatId);
    }

    public Optional<Message> getMessageById(Long messageId) {
        return messageRepository.findById(messageId);
    }

    @Transactional(readOnly = true)
    public List<GroupChat> getGroupChatsForUser(String email) {
        return groupChatRepository.findGroupChatsForUser(email);
    }

    @Transactional(readOnly = true)
    public List<GroupChat> getDirectChatsForUser(String email) {
        return groupChatRepository.findDirectChatsForUser(email);
    }

    @Transactional(readOnly = true)
    public Optional<GroupChat> getGroupChat(Long groupChatId) {
        return groupChatRepository.findWithMembersById(groupChatId);
    }

    public Optional<User> getOtherDirectChatParticipant(GroupChat chat, Long currentUserId) {
        return chat.getMembers().stream()
                .filter(m -> !m.getUser().getUserId().equals(currentUserId))
                .findFirst()
                .map(GroupChatMember::getUser);
    }

    public String getChatTitle(GroupChat chat, Long currentUserId) {
        if (!chat.isDirect()) return chat.getGroupTitle();
        return getOtherDirectChatParticipant(chat, currentUserId)
                .map(u -> u.getFirstName() + " " + u.getLastName())
                .orElse("Direct Message");
    }

    @Transactional(readOnly = true)
    public Map<Long, Integer> getUnreadCountsForUser(Long userId) {
        Map<Long, Integer> result = new LinkedHashMap<>();
        var chatIds = groupChatMemberRepository.findByUser_UserId(userId).stream()
                .filter(m -> !m.isHidden())
                .map(m -> m.getGroupChat().getGroupChatId())
                .toList();
        for (Long chatId : chatIds) {
            int count = getUnreadCount(userId, chatId);
            if (count > 0) result.put(chatId, count);
        }
        return result;
    }

    @Transactional(readOnly = true)
    public Map<Long, LocalDateTime> getLastMessageTimes(List<Long> chatIds) {
        if (chatIds.isEmpty()) return Map.of();
        return messageRepository.findLatestMessageTimesByGroupChatIds(chatIds).stream()
                .collect(Collectors.toMap(
                        row -> (Long) row[0],
                        row -> (LocalDateTime) row[1]
                ));
    }

    public boolean isUserMemberOfChat(String email, Long groupChatId) {
        return groupChatRepository.existsByGroupChatIdAndMembers_User_EmailIgnoreCase(groupChatId, email);
    }

    @Transactional
    public boolean addMember(Long groupChatId, Long userId) {
        if (groupChatMemberRepository.existsByGroupChat_GroupChatIdAndUser_UserId(groupChatId, userId)) {
            return false;
        }
        var groupChat = groupChatRepository.findById(groupChatId);
        var user = userRepository.findById(userId);
        if (groupChat.isEmpty() || user.isEmpty()) {
            return false;
        }
        groupChatMemberRepository.save(new GroupChatMember(user.get(), groupChat.get()));

        return true;
    }

    public Optional<GroupChat> addMemberAndCreateGroupIfNeeded(Long groupChatId, Long userId) {
        var chat = groupChatRepository.findById(groupChatId);
        if (chat.isEmpty()) {
            return Optional.empty();
        }

        var currentChat = chat.get();
        if (!currentChat.isDirect()) {
            addMember(groupChatId, userId);
            return Optional.empty();
        }

        var members = groupChatMemberRepository.findByGroupChat_GroupChatId(groupChatId);
        if (members.size() != 2) {
            addMember(groupChatId, userId);
            return Optional.empty();
        }

        var newUser = userRepository.findById(userId);
        if (newUser.isEmpty()) {
            return Optional.empty();
        }

        var newGroupChat = new GroupChat("", null);
        newGroupChat.setDirect(false);
        var savedGroupChat = groupChatRepository.save(newGroupChat);

        var sortedMembers = members.stream()
                .sorted(Comparator.comparing(GroupChatMember::getJoinedAt))
                .toList();

        for (int i = 0; i < sortedMembers.size(); i++) {
            var newMember = new GroupChatMember(sortedMembers.get(i).getUser(), savedGroupChat);
            newMember.setAdmin(i == 0);
            groupChatMemberRepository.save(newMember);
        }
        groupChatMemberRepository.save(new GroupChatMember(newUser.get(), savedGroupChat));

        return Optional.of(savedGroupChat);
    }

    @Transactional
    public GroupChat getOrCreateDmChat(Long currentUserId, Long otherUserId) {
        return groupChatRepository.findDmChatBetweenUsers(currentUserId, otherUserId)
                .orElseGet(() -> {
                    var chat = new GroupChat("", null);
                    chat.setDirect(true);
                    var saved = groupChatRepository.save(chat);
                    addMember(saved.getGroupChatId(), currentUserId);
                    addMember(saved.getGroupChatId(), otherUserId);
                    return saved;
                });
    }

    @Transactional
    public void hideChat(Long chatId, Long userId) {
        var member = groupChatMemberRepository.findByGroupChat_GroupChatIdAndUser_UserId(chatId, userId);
        if (member.isEmpty()) {
            return;
        }

        member.get().setHidden(true);
        groupChatMemberRepository.save(member.get());
        groupChatMemberRepository.flush();

        var nonHiddenMembers = groupChatMemberRepository.findByGroupChat_GroupChatId(chatId).stream()
                .filter(m -> !m.isHidden())
                .toList();

        if (nonHiddenMembers.isEmpty()) {
            var allMembers = groupChatMemberRepository.findByGroupChat_GroupChatId(chatId);
            for (var m : allMembers) {
                groupChatMemberRepository.deleteById(m.getGroupChatMemberId());
            }
            groupChatRepository.deleteById(chatId);
        }
    }

    public List<GroupChatMember> getMembersForChat(Long chatId) {
        return groupChatMemberRepository.findByGroupChat_GroupChatId(chatId);
    }

    public void updateChatTitle(Long chatId, String title) {
        var chat = groupChatRepository.findById(chatId);
        if (chat.isPresent()) {
            chat.get().setGroupTitle(title);
            groupChatRepository.save(chat.get());
        }
    }

    public boolean isUserAdmin(Long chatId, Long userId) {
        var member = groupChatMemberRepository.findByGroupChat_GroupChatIdAndUser_UserId(chatId, userId);
        return member.isPresent() && member.get().isAdmin();
    }

    @Transactional
    public boolean removeMember(Long chatId, Long userIdToRemove, Long requestingUserId) {
        var requestingMember = groupChatMemberRepository.findByGroupChat_GroupChatIdAndUser_UserId(chatId, requestingUserId);
        if (requestingMember.isEmpty()) {
            return false;
        }

        if (!requestingMember.get().isAdmin()) {
            return false;
        }

        var memberToRemove = groupChatMemberRepository.findByGroupChat_GroupChatIdAndUser_UserId(chatId, userIdToRemove);
        if (memberToRemove.isEmpty()) {
            return false;
        }

        groupChatMemberRepository.deleteById(memberToRemove.get().getGroupChatMemberId());
        return true;
    }

    public int getUnreadCount(Long userId, Long groupChatId) {
        var member = groupChatMemberRepository.findByGroupChat_GroupChatIdAndUser_UserId(groupChatId, userId);
        if (member.isEmpty()) {
            return 0;
        }

        var messages = messageRepository.findByGroupChatId(groupChatId);
        return (int) messages.stream()
                .filter(m -> m.getSentAt().isAfter(member.get().getLastReadAt()) && !m.getSender().getUserId().equals(userId))
                .count();
    }

    @Transactional
    public void markChatAsRead(Long userId, Long groupChatId) {
        var member = groupChatMemberRepository.findByGroupChat_GroupChatIdAndUser_UserId(groupChatId, userId);
        if (member.isPresent()) {
            member.get().setLastReadAt(java.time.LocalDateTime.now());
            groupChatMemberRepository.save(member.get());
        }
    }

    public List<Long> getChatsWithUnreadMessages(Long userId) {
        var userChats = groupChatMemberRepository.findByUser_UserId(userId).stream()
                .filter(member -> !member.isHidden())
                .map(member -> member.getGroupChat().getGroupChatId())
                .toList();

        return userChats.stream()
                .filter(chatId -> getUnreadCount(userId, chatId) > 0)
                .toList();
    }

    public java.time.LocalDateTime getLastMessageTime(Long groupChatId) {
        return messageRepository.findLatestMessageTimeByGroupChatId(groupChatId)
                .orElse(java.time.LocalDateTime.MIN);
    }
}
