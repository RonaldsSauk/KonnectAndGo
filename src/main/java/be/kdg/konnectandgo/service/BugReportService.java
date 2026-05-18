package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.BugReport;
import be.kdg.konnectandgo.domain.BugCategory;
import be.kdg.konnectandgo.repository.BugReportRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BugReportService {

    private final BugReportRepository bugReportRepository;

    public BugReportService(BugReportRepository bugReportRepository) {
        this.bugReportRepository = bugReportRepository;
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
        });
    }

    public void deleteBugReport(Long reportId) {
        bugReportRepository.deleteById(reportId);
    }
}
