package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.GroupChat;
import be.kdg.konnectandgo.domain.Message;

import java.util.List;

public interface ChatService {

    GroupChat createGroupChat(Long travelGroupId,String title);
    Message sendMessage(Long groupChatId,Long userId,String content);
    void deleteMessage(Long messageId);
    List<Message> getMessages(Long groupChatId);
}
