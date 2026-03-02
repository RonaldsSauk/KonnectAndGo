package be.kdg.konnectandgo.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "travel_group_members")
public class TravelGroupMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long travelGroupMemberId;

    private double latitude;
    private double longitude;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    private TravelGroup travelGroup;

    public TravelGroupMember(User user, TravelGroup group) {
        this.user = user;
        this.travelGroup = group;
    }

    public TravelGroupMember() {
    }

    public TravelGroup getTravelGroup() {
        return this.travelGroup;
    }

    public User getUser() {
        return user;
    }
}
