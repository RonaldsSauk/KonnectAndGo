package be.kdg.konnectandgo.controller.mvc;

import be.kdg.konnectandgo.domain.ReportStatus;
import be.kdg.konnectandgo.domain.GroupChat;
import be.kdg.konnectandgo.security.ModeratorOnly;
import be.kdg.konnectandgo.service.ChatService;
import be.kdg.konnectandgo.service.EventService;
import be.kdg.konnectandgo.service.ReportService;
import be.kdg.konnectandgo.service.UserService;
import be.kdg.konnectandgo.service.BugReportService;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

@Controller
@RequestMapping("/moderator")
public class ModeratorController {

    private final ReportService reportService;
    private final EventService eventService;
    private final UserService userService;
    private final ChatService chatService;
    private final BugReportService bugReportService;

    public ModeratorController(ReportService reportService, EventService eventService, UserService userService, ChatService chatService, BugReportService bugReportService) {
        this.reportService = reportService;
        this.eventService = eventService;
        this.userService = userService;
        this.chatService = chatService;
        this.bugReportService = bugReportService;
    }

    @ModeratorOnly
    @GetMapping
    public ModelAndView moderatorDashboard() {
        return new ModelAndView("moderator-dashboard");
    }

    @ModeratorOnly
    @GetMapping("/reports")
    public ModelAndView manageReports() {
        var mav = new ModelAndView("moderator-reports");
        var reports = reportService.getAllReports();

        var pendingCount = reports.stream()
                .filter(r -> r.getStatus() == ReportStatus.PENDING)
                .count();
        var reviewedCount = reports.stream()
                .filter(r -> r.getStatus() == ReportStatus.REVIEWED)
                .count();

        mav.addObject("reports", reports);
        mav.addObject("pendingCount", pendingCount);
        mav.addObject("reviewedCount", reviewedCount);
        return mav;
    }

    @ModeratorOnly
    @GetMapping("/events")
    public ModelAndView manageEvents() {
        var mav = new ModelAndView("moderator-events");
        mav.addObject("events", eventService.getAllEvents());
        return mav;
    }

    @ModeratorOnly
    @GetMapping("/users")
    public ModelAndView manageUsers() {
        var mav = new ModelAndView("moderator-users");
        mav.addObject("users", userService.getAllUsers());
        return mav;
    }

    @ModeratorOnly
    @GetMapping("/chats/{chatId}/history")
    public ModelAndView viewChatHistory(@PathVariable Long chatId) {
        var mav = new ModelAndView("moderator-chat-history");
        var chat = chatService.getGroupChat(chatId)
                .orElseThrow(() -> new IllegalArgumentException("Chat not found: " + chatId));

        var messages = chatService.getMessages(chatId);

        mav.addObject("chat", chat);
        mav.addObject("messages", messages);
        return mav;
    }

    @ModeratorOnly
    @PostMapping("/reports/{reportId}/review")
    public ModelAndView reviewReport(@PathVariable Long reportId) {
        reportService.reviewReport(reportId);
        return new ModelAndView("redirect:/moderator/reports");
    }

    @ModeratorOnly
    @PostMapping("/reports/{reportId}/resolve")
    public ModelAndView resolveReport(@PathVariable Long reportId) {
        var report = reportService.getAllReports().stream()
                .filter(r -> r.getReportId().equals(reportId))
                .findFirst();

        if (report.isPresent()) {
            var r = report.get();
            r.resolve();
            reportService.saveReport(r);
        }

        return new ModelAndView("redirect:/moderator/reports");
    }

    @ModeratorOnly
    @PostMapping("/reports/{reportId}/reject")
    public ModelAndView rejectReport(@PathVariable Long reportId) {
        var report = reportService.getAllReports().stream()
                .filter(r -> r.getReportId().equals(reportId))
                .findFirst();

        if (report.isPresent()) {
            var r = report.get();
            r.reject();
            reportService.saveReport(r);
        }

        return new ModelAndView("redirect:/moderator/reports");
    }

    @ModeratorOnly
    @PostMapping("/users/{userId}/suspend")
    public ModelAndView suspendUser(@PathVariable Long userId) {
        return new ModelAndView("redirect:/moderator/users");
    }

    @ModeratorOnly
    @PostMapping("/users/{userId}/block")
    public ModelAndView blockUser(@PathVariable Long userId) {
        return new ModelAndView("redirect:/moderator/users");
    }

    @ModeratorOnly
    @PostMapping("/users/{userId}/reactivate")
    public ModelAndView reactivateUser(@PathVariable Long userId) {
        return new ModelAndView("redirect:/moderator/users");
    }

    @ModeratorOnly
    @GetMapping("/bugs")
    public ModelAndView manageBugReports() {
        var mav = new ModelAndView("moderator-bugs");
        mav.addObject("bugReports", bugReportService.getAllUnresolvedReports());
        return mav;
    }

    @ModeratorOnly
    @PostMapping("/bugs/{bugReportId}/resolve")
    public ModelAndView resolveBugReport(@PathVariable Long bugReportId) {
        bugReportService.resolveBugReport(bugReportId);
        return new ModelAndView("redirect:/moderator/bugs");
    }

    @ModeratorOnly
    @PostMapping("/bugs/{bugReportId}/delete")
    public ModelAndView deleteBugReport(@PathVariable Long bugReportId) {
        bugReportService.deleteBugReport(bugReportId);
        return new ModelAndView("redirect:/moderator/bugs");
    }
}
