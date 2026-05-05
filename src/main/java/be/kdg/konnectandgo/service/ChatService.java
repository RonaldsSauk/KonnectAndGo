package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.GroupChat;
import be.kdg.konnectandgo.domain.GroupChatMember;
import be.kdg.konnectandgo.domain.Message;
import be.kdg.konnectandgo.repository.GroupChatMemberRepository;
import be.kdg.konnectandgo.repository.GroupChatRepository;
import be.kdg.konnectandgo.repository.MessageRepository;
import be.kdg.konnectandgo.repository.TravelGroupRepository;
import be.kdg.konnectandgo.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;
import java.util.Optional;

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

    public GroupChat createGroupChat(String title) {
        var groupChat = new GroupChat(title, null);
        return groupChatRepository.save(groupChat);
    }

    public Optional<GroupChat> createGroupChatForTravelGroup(String title, Long travelGroupId) {
        var travelGroup = travelGroupRepository.findById(travelGroupId);
        if (travelGroup.isEmpty()) {
            return Optional.empty();
        }
        var groupChat = new GroupChat(title, travelGroup.get());
        return Optional.of(groupChatRepository.save(groupChat));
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

    public void deleteMessage(Long messageId) {
        messageRepository.deleteById(messageId);
    }

    public List<Message> getMessages(Long groupChatId) {
        return messageRepository.findByGroupChatId(groupChatId);
    }

    public Optional<Message> getMessageById(Long messageId) {
        return messageRepository.findById(messageId);
    }

    public List<GroupChat> getAllGroupChats() {
        return groupChatRepository.findAll();
    }

    public List<GroupChat> getGroupChatsForUser(String email) {
        return groupChatRepository.findGroupChatsForUser(email);
    }

    public List<GroupChat> getDirectChatsForUser(String email) {
        return groupChatRepository.findDirectChatsForUser(email);
    }

    public Optional<GroupChat> getGroupChat(Long groupChatId) {
        return groupChatRepository.findById(groupChatId);
    }

    public boolean isUserMemberOfChat(String email, Long groupChatId) {
        return groupChatRepository.existsByGroupChatIdAndMembers_User_EmailIgnoreCase(groupChatId, email);
    }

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
        if (member.isPresent()) {
            member.get().setHidden(true);
            groupChatMemberRepository.save(member.get());
            if (groupChatRepository.areAllMembersHidden(chatId)) {
                groupChatRepository.deleteById(chatId);
            }
        }
    }
}
