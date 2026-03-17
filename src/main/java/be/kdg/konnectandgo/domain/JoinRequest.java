package be.kdg.konnectandgo.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "join_requests")
@Getter
@Setter
@NoArgsConstructor
public class JoinRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long joinRequestId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "travel_group_id")
    private TravelGroup travelGroup;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "requester_id")
    private User requester;

    @Enumerated(EnumType.STRING)
    private JoinRequestStatus status = JoinRequestStatus.PENDING;

    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime respondedAt;

    public JoinRequest(TravelGroup travelGroup, User requester) {
        this.travelGroup = travelGroup;
        this.requester = requester;
        this.status = JoinRequestStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }
}



