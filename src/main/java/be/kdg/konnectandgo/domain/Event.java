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

    public Long getEventId() { return eventId; }
    public EventType getEventType() { return eventType; }
    public String getHostedBy() { return hostedBy; }
    public String getDescription() { return description; }
    public String getAddress() { return address; }
    public boolean isVerified() { return verified; }

    public void verify() {
        this.verified = true;
    }

    public void updateDetails(String description, String address) {
        this.description = description;
        this.address = address;
    }
}
