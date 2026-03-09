package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.Report;
import be.kdg.konnectandgo.repository.MessageRepository;
import be.kdg.konnectandgo.repository.ReportRepository;
import be.kdg.konnectandgo.repository.UserRepository;

import java.util.List;

public class ReportServiceImpl implements ReportService{

    private final ReportRepository reportRepository;
    private final UserRepository userRepository;
    private final MessageRepository messageRepository;

    public ReportServiceImpl(ReportRepository reportRepository, UserRepository userRepository, MessageRepository messageRepository) {
        this.reportRepository = reportRepository;
        this.userRepository = userRepository;
        this.messageRepository = messageRepository;
    }


    @Override
    public Report createReport(Long reportedById, Long reportedUserId, Long messageId, String Descrition) {
        return null;
    }

    @Override
    public void reviewReport(Long reportId) {

    }

    @Override
    public void resolveReport(Long reportId) {

    }

    @Override
    public List<Report> getPendingReports() {
        return List.of();
    }
}
