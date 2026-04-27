package be.kdg.konnectandgo.controller.mvc;

import be.kdg.konnectandgo.security.ModeratorOnly;
import be.kdg.konnectandgo.service.ReportService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

@Controller
@RequestMapping("/moderator")
public class ModeratorController {

    private final ReportService reportService;

    public ModeratorController(ReportService reportService) {
        this.reportService = reportService;
    }

    @ModeratorOnly
    @GetMapping
    public ModelAndView moderatorDashboard() {
        var mav = new ModelAndView("moderator-dashboard");
        var reports = reportService.getPendingReports();
        mav.addObject("reports", reports);
        return mav;
    }

    @ModeratorOnly
    @PostMapping("/reports/{reportId}/resolve")
    public ModelAndView resolveReport(@PathVariable Long reportId) {
        var report = reportService.getPendingReports().stream()
                .filter(r -> r.getReportId().equals(reportId))
                .findFirst();

        if (report.isPresent()) {
            var r = report.get();
            r.resolve();
            reportService.saveReport(r);
        }

        return new ModelAndView("redirect:/moderator");
    }

    @ModeratorOnly
    @PostMapping("/reports/{reportId}/reject")
    public ModelAndView rejectReport(@PathVariable Long reportId) {
        var report = reportService.getPendingReports().stream()
                .filter(r -> r.getReportId().equals(reportId))
                .findFirst();

        if (report.isPresent()) {
            var r = report.get();
            r.reject();
            reportService.saveReport(r);
        }

        return new ModelAndView("redirect:/moderator");
    }
}
