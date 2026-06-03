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
    private Double distanceKm;

    @Enumerated(EnumType.STRING)
    private VehicleType vehicleType;

    @Enumerated(EnumType.STRING)
    private OccupancyLevel occupancyLevel;

    private Integer availableSeats;
    private String departureTime;
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "start_event_id")
    private Event startEvent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dest_event_id")
    private Event destEvent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "host_id")
    private TravelGroupMember host;

    @OneToMany(mappedBy = "travelGroup", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private List<TravelGroupMember> members = new ArrayList<>();

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private GroupChat groupChat;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean finished;


    public void addMember(User user) {
        TravelGroupMember member = new TravelGroupMember(user, this);
        members.add(member);
    }

    public TravelGroupMember addMember(User user, Location location) {
        TravelGroupMember member = new TravelGroupMember(user, this, location);
        members.add(member);
        return member;
    }

    public void removeMember(User user) {
        members.removeIf(m -> m.getUser().equals(user));
    }


    public double calculateGroupCO2(double distanceKm, int groupSize) {
        return co2Usage * distanceKm * groupSize;
    }


    @Transient
    public boolean isStartFromEvent() {
        return startEvent != null;
    }

    @Transient
    public boolean isDestFromEvent() {
        return destEvent != null;
    }

    @Transient
    public Location getStartLocation() {
        if (startEvent != null) return startEvent.getLocation();
        return host != null ? host.getLocation() : null;
    }

    @Transient
    public Location getDestLocation() {
        if (destEvent != null) return destEvent.getLocation();
        return host != null ? host.getLocation() : null;
    }

    @Transient
    public String getStartAddress() {
        Location loc = getStartLocation();
        return loc != null ? loc.getAddress() : null;
    }

    @Transient
    public String getDestAddress() {
        Location loc = getDestLocation();
        return loc != null ? loc.getAddress() : null;
    }
}
