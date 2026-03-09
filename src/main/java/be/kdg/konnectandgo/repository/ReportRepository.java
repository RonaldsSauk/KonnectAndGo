package be.kdg.konnectandgo.repository;

import be.kdg.konnectandgo.domain.Report;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReportRepository extends JpaRepository<Report, Long> {
}
