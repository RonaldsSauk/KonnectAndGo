package be.kdg.konnectandgo.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDateTime;

@Entity
@Table(name = "live_location_sessions")
@Getter
@Setter
@NoArgsConstructor
public class LiveLocationSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "group_chat_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private GroupChat groupChat;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User user;

    private Double lastLat;
    private Double lastLng;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private LocalDateTime endTime;

    @Column(nullable = false)
    private boolean active;

    private LocalDateTime lastUpdatedAt;

    public LiveLocationSession(GroupChat groupChat, User user, LocalDateTime endTime) {
        this.groupChat = groupChat;
        this.user = user;
        this.startTime = LocalDateTime.now();
        this.endTime = endTime;
        this.active = true;
        this.lastUpdatedAt = this.startTime;
    }

    public void updateLocation(double lat, double lng) {
        this.lastLat = lat;
        this.lastLng = lng;
        this.lastUpdatedAt = LocalDateTime.now();
    }

    public void stop() {
        this.active = false;
    }

    public boolean isExpired(LocalDateTime now) {
        return !now.isBefore(this.endTime);
    }
}
