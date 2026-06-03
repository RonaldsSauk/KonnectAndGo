package be.kdg.konnectandgo.controller.api;

import be.kdg.konnectandgo.controller.api.dto.ReportDto;
import be.kdg.konnectandgo.security.ModeratorOnly;
import be.kdg.konnectandgo.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@RestController
@RequestMapping("/api/moderator")
public class ModeratorApiController {

    private final ReportService reportService;

    public ModeratorApiController(ReportService reportService) {
        this.reportService = reportService;
    }

    @ModeratorOnly
    @GetMapping("/reports")
    public ResponseEntity<List<ReportDto>> getPendingReports() {
        var reports = reportService.getPendingReports();
        var reportDtos = reports.stream()
                .map(report -> new ReportDto(
                        report.getReportId(),
                        report.getDescription(),
                        report.getStatus(),
                        report.getReportedBy().getUserId(),
                        report.getReportedUser().getUserId(),
                        report.getMessage().getMessageId()
                ))
                .toList();
        return ResponseEntity.ok(reportDtos);
    }

    @ModeratorOnly
    @PostMapping("/reports/{reportId}/resolve")
    public ResponseEntity<Void> resolveReport(@PathVariable Long reportId) {
        if (reportService.findById(reportId).isEmpty()) {
            return ResponseEntity.status(NOT_FOUND).build();
        }
        reportService.resolveReport(reportId);
        return ResponseEntity.noContent().build();
    }

    @ModeratorOnly
    @PostMapping("/reports/{reportId}/reject")
    public ResponseEntity<Void> rejectReport(@PathVariable Long reportId) {
        if (reportService.findById(reportId).isEmpty()) {
            return ResponseEntity.status(NOT_FOUND).build();
        }
        reportService.rejectReport(reportId);
        return ResponseEntity.noContent().build();
    }
}
