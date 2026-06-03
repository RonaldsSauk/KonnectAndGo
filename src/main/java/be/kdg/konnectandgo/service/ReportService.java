package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.Report;
import be.kdg.konnectandgo.domain.ReportStatus;
import be.kdg.konnectandgo.repository.GroupChatRepository;
import be.kdg.konnectandgo.repository.MessageRepository;
import be.kdg.konnectandgo.repository.ReportRepository;
import be.kdg.konnectandgo.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ReportService {

    private final ReportRepository reportRepository;
    private final UserRepository userRepository;
    private final MessageRepository messageRepository;
    private final GroupChatRepository groupChatRepository;
    private final NotificationService notificationService;

    public ReportService(ReportRepository reportRepository, UserRepository userRepository,
                         MessageRepository messageRepository, GroupChatRepository groupChatRepository,
                         NotificationService notificationService) {
        this.reportRepository = reportRepository;
        this.userRepository = userRepository;
        this.messageRepository = messageRepository;
        this.groupChatRepository = groupChatRepository;
        this.notificationService = notificationService;
    }

    public Report createReport(Long reportedById, Long reportedUserId, Long messageId, String description) {
        var reportedBy = userRepository.findById(reportedById).orElseThrow();
        var reportedUser = userRepository.findById(reportedUserId).orElseThrow();
        var message = messageRepository.findById(messageId).orElseThrow();

        var report = new Report(reportedBy, reportedUser, message, description);
        return reportRepository.save(report);
    }

    public Report createChatReport(Long reportedById, Long groupChatId, String description) {
        var reportedBy = userRepository.findById(reportedById).orElseThrow();
        var groupChat = groupChatRepository.findById(groupChatId).orElseThrow();

        var report = new Report(reportedBy, groupChat, description);
        return reportRepository.save(report);
    }

    public List<Report> getAllReports() {
        return reportRepository.findAll();
    }

    public List<Report> getPendingReports() {
        return reportRepository.findByStatus(ReportStatus.PENDING);
    }

    public List<Report> getReviewedReports() {
        return reportRepository.findByStatus(ReportStatus.REVIEWED);
    }

    public Optional<Report> findById(Long reportId) {
        return reportRepository.findById(reportId);
    }

    public void reviewReport(Long reportId) {
        reportRepository.findById(reportId).ifPresent(report -> {
            report.review();
            reportRepository.save(report);
            notificationService.createNotification(report.getReportedBy(),
                    "Your report has been reviewed by a moderator.");
        });
    }

    public void resolveReport(Long reportId) {
        reportRepository.findById(reportId).ifPresent(report -> {
            report.resolve();
            reportRepository.save(report);
            notificationService.createNotification(report.getReportedBy(),
                    "Your report has been resolved. Thank you for helping keep the community safe.");
        });
    }

    public void rejectReport(Long reportId) {
        reportRepository.findById(reportId).ifPresent(report -> {
            report.reject();
            reportRepository.save(report);
            notificationService.createNotification(report.getReportedBy(),
                    "Your report was reviewed but no action was taken.");
        });
    }

    public void saveReport(Report report) {
        reportRepository.save(report);
    }

    public void deleteReport(Long reportId) {
        reportRepository.deleteById(reportId);
    }
}
