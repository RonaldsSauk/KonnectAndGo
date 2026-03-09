package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.GroupChat;
import be.kdg.konnectandgo.domain.Message;
import be.kdg.konnectandgo.repository.MessageRepository;
import be.kdg.konnectandgo.repository.TravelGroupRepository;
import be.kdg.konnectandgo.repository.UserRepository;

import java.util.List;

public class ChatServiceImpl implements ChatService{

    private final MessageRepository messageRepository;
    private final TravelGroupRepository travelGroupRepository;
    private final UserRepository userRepository;

    public ChatServiceImpl(MessageRepository messageRepository,
                           TravelGroupRepository travelGroupRepository,
                           UserRepository userRepository) {
        this.messageRepository = messageRepository;
        this.travelGroupRepository = travelGroupRepository;
        this.userRepository = userRepository;
    }


    @Override
    public GroupChat createGroupChat(Long travelGroupId, String title) {
        return null;
    }

    @Override
    public Message sendMessage(Long groupChatId, Long userId, String content) {
        return null;
    }

    @Override
    public void deleteMessage(Long messageId) {

    }

    @Override
    public List<Message> getMessages(Long groupChatId) {
        return List.of();
    }
}
