package be.kdg.konnectandgo.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "events")
@Getter
@Setter
@NoArgsConstructor
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long eventId;

    @Enumerated(EnumType.STRING)
    private EventType eventType;

    private String hostedBy;
    private String description;

    @Embedded
    private Location location;

    private boolean verified;

    private String ownerId;

    @OneToMany(mappedBy = "startEvent")
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JsonIgnore
    private List<TravelGroup> travelGroupsAsStart = new ArrayList<>();

    @OneToMany(mappedBy = "destEvent")
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JsonIgnore
    private List<TravelGroup> travelGroupsAsDest = new ArrayList<>();

    public Event(EventType eventType, String hostedBy, String description, Location location, String ownerId) {
        this.eventType = eventType;
        this.hostedBy = hostedBy;
        this.description = description;
        this.verified = false;
        this.location = location;
        this.ownerId = ownerId;
    }

    public void verify() {
        this.verified = true;
    }

    public void updateDetails(String description, Location location) {
        this.description = description;
        this.location = location;
    }
}
