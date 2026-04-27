package be.kdg.konnectandgo.repository;

import be.kdg.konnectandgo.domain.Report;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReportRepository extends JpaRepository<Report, Long> {

    @Modifying(clearAutomatically = true)
    @Query("DELETE FROM Report r WHERE r.reportedBy.userId = :userId OR r.reportedUser.userId = :userId")
    void deleteByUserId(@Param("userId") Long userId);
}
