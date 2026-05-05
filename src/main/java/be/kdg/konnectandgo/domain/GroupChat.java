package be.kdg.konnectandgo.domain;

import jakarta.annotation.Nullable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.List;

@Entity
@Table(name = "group_chats")
@Getter
@Setter
@NoArgsConstructor
public class GroupChat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long groupChatId;

    private String groupTitle;

    @OneToMany(mappedBy = "groupChat")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private List<GroupChatMember> members;

    @OneToMany(mappedBy = "groupChat")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private List<Message> messages;

    @OneToOne(fetch = FetchType.LAZY)
    @Nullable
    private TravelGroup travelGroup;

    private boolean isDirect = false;

    public GroupChat(String groupTitle, @Nullable TravelGroup travelGroup) {
        this.groupTitle = groupTitle;
        this.travelGroup = travelGroup;
        this.isDirect = false;
    }

    public void addMember(User user) {
        boolean alreadyMember = members.stream()
                .anyMatch(member -> member.getUser().equals(user));

        if (alreadyMember) {
            throw new IllegalStateException("User already in chat");
        }

        GroupChatMember member = new GroupChatMember(user, this);
        members.add(member);
        user.getGroupMemberships().add(member);
    }

    public void removeMember(User user) {
        GroupChatMember member = members.stream()
                .filter(m -> m.getUser().equals(user))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("User not in chat"));

        members.remove(member);
        user.getGroupMemberships().remove(member);
    }
}
