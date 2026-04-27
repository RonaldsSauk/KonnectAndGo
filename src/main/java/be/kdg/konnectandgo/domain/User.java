package be.kdg.konnectandgo.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;
    private String originalId;
    private String firstName;
    private String lastName;
    private LocalDate birthday;
    private String program;

    @Column(nullable = false, unique = true)
    private String email;

    private String profilePictureUrl;

    @Enumerated(EnumType.STRING)
    private UserRole role;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "user")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private List<GroupChatMember> groupMemberships;

    @OneToMany(mappedBy = "sender")
    private List<Message> sentMessages;

    public User(String originalId, String firstName, String lastName, LocalDate birthday, String email, String program) {
        this.originalId = originalId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.birthday = birthday;
        this.email = email;
        this.program = program;
        this.role = UserRole.USER;
    }

    public void joinChat(GroupChat chat) {
        chat.addMember(this);
    }

    public void leaveChat(GroupChat chat) {
        chat.removeMember(this);
    }
}
