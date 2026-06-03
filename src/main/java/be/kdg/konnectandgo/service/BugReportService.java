package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.BugReport;
import be.kdg.konnectandgo.domain.BugCategory;
import be.kdg.konnectandgo.repository.BugReportRepository;
import be.kdg.konnectandgo.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BugReportService {

    private final BugReportRepository bugReportRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public BugReportService(BugReportRepository bugReportRepository, UserRepository userRepository,
                             NotificationService notificationService) {
        this.bugReportRepository = bugReportRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    public BugReport submitBugReport(BugCategory category, String title, String description, String userEmail) {
        BugReport report = new BugReport(null, category, title, description, userEmail, null, false);
        return bugReportRepository.save(report);
    }

    public List<BugReport> getAllUnresolvedReports() {
        return bugReportRepository.findByResolvedFalseOrderByCreatedAtDesc();
    }

    public void resolveBugReport(Long reportId) {
        bugReportRepository.findById(reportId).ifPresent(report -> {
            report.setResolved(true);
            bugReportRepository.save(report);
            userRepository.findByEmailIgnoreCase(report.getUserEmail()).ifPresent(user ->
                    notificationService.createNotification(user,
                            "Your bug report \"" + report.getTitle() + "\" has been resolved. Thanks for the feedback!"));
        });
    }

    public void deleteBugReport(Long reportId) {
        bugReportRepository.deleteById(reportId);
    }
}
