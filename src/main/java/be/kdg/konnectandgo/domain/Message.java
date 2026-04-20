package be.kdg.konnectandgo.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "messages")
@Getter
@Setter
@NoArgsConstructor
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long messageId;

    private String content;
    private LocalDateTime sentAt;
    private boolean deleted;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MessageType messageType = MessageType.TEXT;

    private Double latitude;
    private Double longitude;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id")
    private User sender;

    @ManyToOne(fetch = FetchType.LAZY)
    private GroupChat groupChat;

    public Message(User sender, GroupChat groupChat, String content) {
        this.sender = sender;
        this.groupChat = groupChat;
        this.content = content;
        this.sentAt = LocalDateTime.now();
        this.messageType = MessageType.TEXT;
    }

    public Message(User sender, GroupChat groupChat, double latitude, double longitude) {
        this.sender = sender;
        this.groupChat = groupChat;
        this.latitude = latitude;
        this.longitude = longitude;
        this.sentAt = LocalDateTime.now();
        this.messageType = MessageType.LOCATION;
        this.content = null;
    }

    public void edit(String newMessage) {
        if (newMessage == null || newMessage.isBlank()) {
            throw new IllegalArgumentException("Message cannot be empty");
        }

        if (this.deleted) {
            throw new IllegalStateException("Deleted messages cannot be edited");
        }

        if (this.messageType != MessageType.TEXT) {
            throw new IllegalStateException("Only text messages can be edited");
        }

        this.content = newMessage;
    }

    public void delete() {
        this.deleted = true;
    }
}
