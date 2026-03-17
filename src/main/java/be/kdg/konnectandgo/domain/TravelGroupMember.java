package be.kdg.konnectandgo.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "travel_group_members")
@Getter
@Setter
@NoArgsConstructor
public class TravelGroupMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long travelGroupMemberId;

    private double latitude;
    private double longitude;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    private TravelGroup travelGroup;

    public TravelGroupMember(User user, TravelGroup group) {
        this.user = user;
        this.travelGroup = group;
    }
}
