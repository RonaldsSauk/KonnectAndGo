package be.kdg.konnectandgo.domain;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;

    private String originalId;

    private String firstName;
    private String lastName;
    private LocalDate birthday;
    private String email;
    private String program;

    @Enumerated(EnumType.STRING)
    private UserRole role;

    @ManyToMany
    @JoinTable(
            name = "group_chat_members",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "group_chat_id")
    )
    private List<GroupChat> groupChats = new ArrayList<>();

    public void joinChat(GroupChat chat) {
        groupChats.add(chat);
        chat.getMembers().add(this);
    }

    public void leaveChat(GroupChat chat) {
        groupChats.remove(chat);
        chat.getMembers().remove(this);
    }

    public List<GroupChat> getGroupChats() {
        return groupChats;
    }

    public double calculatePersonalCO2(List<TravelGroup> groups) {
        return groups.stream().mapToDouble(TravelGroup::getCo2Usage).sum();
    }
}
