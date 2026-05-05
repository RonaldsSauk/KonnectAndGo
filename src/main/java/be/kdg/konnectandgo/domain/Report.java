package be.kdg.konnectandgo.domain;

import jakarta.persistence.*;
import lombok.Getter;

@Getter
@Entity
@Table(name = "reports")
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long reportId;

    private String description;

    @Enumerated(EnumType.STRING)
    private ReportStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reported_by")
    private User reportedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reported_user")
    private User reportedUser;

    @ManyToOne(fetch = FetchType.LAZY)
    private Message message;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_chat_id")
    private GroupChat groupChat;

    public Report(User reportedBy, User reportedUser, Message message, String description) {
        this.reportedBy = reportedBy;
        this.reportedUser = reportedUser;
        this.message = message;
        this.description = description;
        this.status = ReportStatus.PENDING;
    }

    public Report(User reportedBy, GroupChat groupChat, String description) {
        this.reportedBy = reportedBy;
        this.groupChat = groupChat;
        this.description = description;
        this.status = ReportStatus.PENDING;
    }

    public Report() {
    }

    public void review() {
        this.status = ReportStatus.REVIEWED;
    }

    public void resolve() {
        this.status = ReportStatus.RESOLVED;
    }

    public void reject() {
        this.status = ReportStatus.REJECTED;
    }

}
