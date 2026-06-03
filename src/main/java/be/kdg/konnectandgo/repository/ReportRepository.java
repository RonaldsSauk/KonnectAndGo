package be.kdg.konnectandgo.repository;

import be.kdg.konnectandgo.domain.Report;
import be.kdg.konnectandgo.domain.ReportStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ReportRepository extends JpaRepository<Report, Long> {
    @Query("""
            SELECT r FROM Report r
            JOIN FETCH r.reportedBy
            LEFT JOIN FETCH r.reportedUser
            LEFT JOIN FETCH r.message
            LEFT JOIN FETCH r.groupChat
            WHERE r.status = :status
            """)
    List<Report> findByStatus(ReportStatus status);

    @Override
    @Query("SELECT r FROM Report r JOIN FETCH r.reportedBy LEFT JOIN FETCH r.reportedUser LEFT JOIN FETCH r.message LEFT JOIN FETCH r.groupChat")
    List<Report> findAll();

    void deleteByReportedUserUserId(Long userId);

    void deleteByReportedByUserId(Long userId);
}
