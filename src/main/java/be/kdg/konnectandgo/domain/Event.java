package be.kdg.konnectandgo.domain;

import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "events")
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
    private List<TravelGroup> travelGroups;

    public void verify() {
        this.verified = true;
    }

    public void updateDetails(String description, String address) {
        this.description = description;
        this.address = address;
    }
}
