package be.kdg.konnectandgo.domain;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.List;

@Entity
@Table(name = "travel_groups")
public class TravelGroup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long travelGroupId;

    @Enumerated(EnumType.STRING)
    private TransportType transportType;

    private double co2Usage;
    private String startAddress;
    private String endAddress;

    @ManyToOne(fetch = FetchType.LAZY)
    private Event event;

    @OneToMany(mappedBy = "travelGroup")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private List<TravelGroupMember> members;

    @OneToOne(fetch = FetchType.LAZY)
    private GroupChat groupChat;

    public void addMember(User user) {
        TravelGroupMember member = new TravelGroupMember(user, this);
        members.add(member);
    }

    public void removeMember(User user) {
        members.removeIf(m -> m.getUser().equals(user));
    }

    public double getCo2Usage() {
        return co2Usage;
    }

    public double calculateGroupCO2(double distanceKm, int groupSize) {
        return co2Usage * distanceKm * groupSize;
    }
}
