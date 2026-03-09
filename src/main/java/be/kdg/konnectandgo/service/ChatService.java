package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.GroupChat;
import be.kdg.konnectandgo.domain.Message;
import be.kdg.konnectandgo.repository.MessageRepository;
import be.kdg.konnectandgo.repository.TravelGroupRepository;
import be.kdg.konnectandgo.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatService {

    private final MessageRepository messageRepository;
    private final TravelGroupRepository travelGroupRepository;
    private final UserRepository userRepository;

    public ChatService(MessageRepository messageRepository, TravelGroupRepository travelGroupRepository, UserRepository userRepository) {
        this.messageRepository = messageRepository;
        this.travelGroupRepository = travelGroupRepository;
        this.userRepository = userRepository;
    }


    public GroupChat createGroupChat(Long travelGroupId, String title) {
        return null;
    }

    public Message sendMessage(Long groupChatId, Long userId, String content) {
        return null;
    }

    public void deleteMessage(Long messageId) {

    }

    public List<Message> getMessages(Long groupChatId) {
        return List.of();
    }
}
