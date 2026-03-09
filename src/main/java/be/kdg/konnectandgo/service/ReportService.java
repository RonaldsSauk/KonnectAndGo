package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.Report;

import java.util.List;

public interface ReportService {
    Report createReport(Long reportedById,Long reportedUserId,Long messageId,String Descrition);
    void reviewReport(Long reportId);
    void resolveReport(Long reportId);
    List<Report> getPendingReports();
}
