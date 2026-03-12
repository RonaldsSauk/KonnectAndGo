package be.kdg.konnectandgo.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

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
    private String address;

    private boolean verified;

    @OneToMany(mappedBy = "event")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private List<TravelGroup> travelGroups;

    public Event(EventType eventType, String hostedBy, String description, String address) {
        this.eventType = eventType;
        this.hostedBy = hostedBy;
        this.description = description;
        this.address = address;
        this.verified = false;
    }

    public void verify() {
        this.verified = true;
    }

    public void updateDetails(String description, String address) {
        this.description = description;
        this.address = address;
    }
}
