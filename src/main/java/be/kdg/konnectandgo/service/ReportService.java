package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.Report;
import be.kdg.konnectandgo.domain.ReportStatus;
import be.kdg.konnectandgo.repository.MessageRepository;
import be.kdg.konnectandgo.repository.ReportRepository;
import be.kdg.konnectandgo.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReportService {

    private final ReportRepository reportRepository;
    private final UserRepository userRepository;
    private final MessageRepository messageRepository;

    public ReportService(ReportRepository reportRepository, UserRepository userRepository, MessageRepository messageRepository) {
        this.reportRepository = reportRepository;
        this.userRepository = userRepository;
        this.messageRepository = messageRepository;
    }


    public Report createReport(Long reportedById, Long reportedUserId, Long messageId, String description) {
        var reportedBy = userRepository.findById(reportedById).orElseThrow();
        var reportedUser = userRepository.findById(reportedUserId).orElseThrow();
        var message = messageRepository.findById(messageId).orElseThrow();

        var report = new Report(reportedBy, reportedUser, message, description);
        return reportRepository.save(report);
    }

    public void reviewReport(Long reportId) {

    }

    public void resolveReport(Long reportId) {

    }

    public List<Report> getPendingReports() {
        return reportRepository.findByStatus(ReportStatus.PENDING);
    }

    public void saveReport(Report report) {
        reportRepository.save(report);
    }
}
