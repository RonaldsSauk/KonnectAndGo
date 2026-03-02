package be.kdg.konnectandgo.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "messages")
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long messageId;

    private String message;
    private LocalDateTime sentAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id")
    private User sender;

    @ManyToOne(fetch = FetchType.LAZY)
    private GroupChat groupChat;

    public Message(User sender, GroupChat groupChat, String message) {
        this.sender = sender;
        this.groupChat = groupChat;
        this.message = message;
        this.sentAt = LocalDateTime.now();
    }

    public Message() {
    }

    public void edit(String newMessage) {
        this.message = newMessage;
    }

    public void delete() {
        this.message = "[deleted]";
    }

    public User getSender() {
        return this.sender;
    }
}
