package be.kdg.konnectandgo.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDateTime;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "travel_groups")
@Getter
@Setter
@NoArgsConstructor
//TODO: consider making car group a subclass of travel group
public class TravelGroup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long travelGroupId;

    @Enumerated(EnumType.STRING)
    private TransportType transportType;

    private double co2Usage;

    private Integer availableSeats;
    private String departureTime;
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY)
    private Event startEvent;

    @ManyToOne(fetch = FetchType.LAZY)
    private Event destEvent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "host_id")
    private TravelGroupMember host;

    @OneToMany(mappedBy = "travelGroup", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private List<TravelGroupMember> members = new ArrayList<>();

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private GroupChat groupChat;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;


    public void addMember(User user) {
        TravelGroupMember member = new TravelGroupMember(user, this);
        members.add(member);
    }

    public void removeMember(User user) {
        members.removeIf(m -> m.getUser().equals(user));
    }


    public double calculateGroupCO2(double distanceKm, int groupSize) {
        return co2Usage * distanceKm * groupSize;
    }
}
