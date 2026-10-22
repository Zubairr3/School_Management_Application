package in.brillianceschool.portal.controller;

import in.brillianceschool.portal.model.Announcement;
import in.brillianceschool.portal.model.SchoolEvent;
import in.brillianceschool.portal.model.StudentRecord;
import in.brillianceschool.portal.model.TargetAudience;
import in.brillianceschool.portal.repository.AnnouncementRepository;
import in.brillianceschool.portal.repository.FeePaymentRepository;
import in.brillianceschool.portal.repository.SchoolEventRepository;
import in.brillianceschool.portal.repository.StudentRecordRepository;
import in.brillianceschool.portal.service.SchoolManagementService;
import java.security.Principal;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class StudentPortalController {

    private final StudentRecordRepository students;
    private final FeePaymentRepository feePayments;
    private final AnnouncementRepository announcements;
    private final SchoolEventRepository schoolEvents;
    private final SchoolManagementService managementService;

    public StudentPortalController(
            StudentRecordRepository students,
            FeePaymentRepository feePayments,
            AnnouncementRepository announcements,
            SchoolEventRepository schoolEvents,
            SchoolManagementService managementService) {
        this.students = students;
        this.feePayments = feePayments;
        this.announcements = announcements;
        this.schoolEvents = schoolEvents;
        this.managementService = managementService;
    }

    @GetMapping({"/portal/student", "/student/dashboard"})
    public String studentDashboard(Principal principal, Model model) {
        String admissionNo = principal.getName();
        StudentRecord student = students.findByAdmissionNoIgnoreCase(admissionNo)
                .or(() -> students.findByUserUsernameIgnoreCase(admissionNo))
                .orElseThrow(() -> new IllegalStateException("Student profile not found for account: " + admissionNo));

        List<Announcement> studentNotices = announcements.findAllByOrderByPublishedDateDesc().stream()
                .filter(a -> a.getTargetAudience() == TargetAudience.ALL
                        || a.getTargetAudience() == TargetAudience.STUDENTS
                        || a.getTargetAudience() == TargetAudience.PARENTS)
                .toList();

        List<SchoolEvent> upcomingEvents = schoolEvents.findAllByOrderByEventDateAsc().stream()
                .filter(e -> e.getTargetAudience() == TargetAudience.ALL
                        || e.getTargetAudience() == TargetAudience.STUDENTS
                        || e.getTargetAudience() == TargetAudience.PARENTS)
                .toList();

        var paymentHistory = feePayments.findByStudentOrderByPaymentDateDesc(student);

        model.addAttribute("page", "student-portal");
        model.addAttribute("student", student);
        model.addAttribute("payments", paymentHistory);
        model.addAttribute("notices", studentNotices);
        model.addAttribute("schoolEvents", upcomingEvents);
        model.addAttribute("events", upcomingEvents);
        return "student-portal";
    }

    @PostMapping("/portal/student/change-password")
    public String changeStudentPassword(
            Principal principal,
            @RequestParam("currentPassword") String currentPassword,
            @RequestParam("newPassword") String newPassword,
            @RequestParam(value = "confirmPassword", required = false) String confirmPassword,
            RedirectAttributes redirectAttributes) {
        try {
            if (confirmPassword != null && !confirmPassword.isBlank() && !confirmPassword.equals(newPassword)) {
                throw new IllegalArgumentException("New password and confirmation do not match.");
            }
            managementService.changeOwnPassword(principal.getName(), currentPassword, newPassword);
            redirectAttributes.addFlashAttribute("successMessage", "Your password has been updated successfully.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/portal/student";
    }
}