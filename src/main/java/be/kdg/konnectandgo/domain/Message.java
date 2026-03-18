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
    }

    public void edit(String newMessage) {
        if (newMessage == null || newMessage.isBlank()) {
            throw new IllegalArgumentException("Message cannot be empty");
        }

        if (this.deleted) {
            throw new IllegalStateException("Deleted messages cannot be edited");
        }

        this.content = newMessage;
    }

    public void delete() {
        this.deleted = true;
    }
}
