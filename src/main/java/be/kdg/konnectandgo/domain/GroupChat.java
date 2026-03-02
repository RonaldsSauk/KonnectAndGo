package be.kdg.konnectandgo.domain;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "group_chats")
public class GroupChat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long groupChatId;

    private String groupTitle;

    @ManyToMany(mappedBy = "groupChats")
    private List<User> members = new ArrayList<>();

    @OneToMany(mappedBy = "groupChat")
    private List<Message> messages = new ArrayList<>();

    public List<User> getMembers() {
        return members;
    }

    public void addMember(User user) {
        members.add(user);
        user.getGroupChats().add(this);
    }

    public void removeMember(User user) {
        members.remove(user);
        user.getGroupChats().remove(this);
    }
}
