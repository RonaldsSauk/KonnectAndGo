package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.BugReport;
import be.kdg.konnectandgo.domain.BugCategory;
import be.kdg.konnectandgo.repository.BugReportRepository;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class BugReportService {

    private final BugReportRepository bugReportRepository;
    private final JavaMailSender javaMailSender;
    private static final String SUPPORT_EMAIL = "konnectandgo@gmail.com";

    public BugReportService(BugReportRepository bugReportRepository, JavaMailSender javaMailSender) {
        this.bugReportRepository = bugReportRepository;
        this.javaMailSender = javaMailSender;
    }

    public BugReport submitBugReport(BugCategory category, String title, String description, String userEmail) {
        BugReport report = new BugReport(null, category, title, description, userEmail, null);
        BugReport savedReport = bugReportRepository.save(report);

        sendEmailNotification(savedReport);

        return savedReport;
    }

    private void sendEmailNotification(BugReport report) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("noreply@konnectandgo.be");
            message.setTo(SUPPORT_EMAIL);
            message.setReplyTo(report.getUserEmail());
            message.setSubject("[BUG REPORT] " + report.getCategory().getDisplayName() + " - " + report.getTitle());
            message.setText(buildEmailBody(report));

            javaMailSender.send(message);
        } catch (Exception e) {
            // Log the error but don't fail the report submission
            System.err.println("Failed to send bug report email: " + e.getMessage());
        }
    }

    private String buildEmailBody(BugReport report) {
        return String.format(
                """
                Bug Report Submitted

                Category: %s
                Title: %s
                Submitted by: %s
                Report ID: %d
                Date: %s

                Description:
                %s
                """,
                report.getCategory().getDisplayName(),
                report.getTitle(),
                report.getUserEmail(),
                report.getReportId(),
                report.getCreatedAt(),
                report.getDescription()
        );
    }
}
