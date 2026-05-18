package be.kdg.konnectandgo.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "group_chat_members")
@Getter
@Setter
@NoArgsConstructor
public class GroupChatMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long groupChatMemberId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(optional = false)
    @JoinColumn(name = "group_chat_id")
    private GroupChat groupChat;

    private boolean isAdmin;
    private LocalDateTime joinedAt;
    private boolean isHidden = false;
    private LocalDateTime lastReadAt;

    public GroupChatMember(User user, GroupChat groupChat) {
        this.user = user;
        this.groupChat = groupChat;
        this.isAdmin = false;
        this.joinedAt = LocalDateTime.now();
        this.isHidden = false;
        this.lastReadAt = LocalDateTime.now();
    }
}
