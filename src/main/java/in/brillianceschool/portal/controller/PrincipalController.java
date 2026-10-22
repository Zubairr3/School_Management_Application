package in.brillianceschool.portal.controller;

import in.brillianceschool.portal.model.AnnouncementCategory;
import in.brillianceschool.portal.model.EnquiryStatus;
import in.brillianceschool.portal.model.GalleryCategory;
import in.brillianceschool.portal.model.SchoolEventType;
import in.brillianceschool.portal.model.TargetAudience;
import in.brillianceschool.portal.model.UserRole;
import in.brillianceschool.portal.repository.AdmissionEnquiryRepository;
import in.brillianceschool.portal.repository.AnnouncementRepository;
import in.brillianceschool.portal.repository.ContactMessageRepository;
import in.brillianceschool.portal.repository.GalleryImageRepository;
import in.brillianceschool.portal.repository.SchoolEventRepository;
import in.brillianceschool.portal.repository.StudentRecordRepository;
import in.brillianceschool.portal.repository.UserRepository;
import in.brillianceschool.portal.service.SchoolManagementService;
import in.brillianceschool.portal.web.AccountForm;
import in.brillianceschool.portal.web.ExamMarkForm;
import in.brillianceschool.portal.web.StudentForm;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class PrincipalController {

    private final StudentRecordRepository studentRepository;
    private final AnnouncementRepository announcementRepository;
    private final GalleryImageRepository galleryRepository;
    private final AdmissionEnquiryRepository enquiryRepository;
    private final ContactMessageRepository contactMessageRepository;
    private final SchoolEventRepository schoolEventRepository;
    private final UserRepository userRepository;
    private final SchoolManagementService managementService;

    public PrincipalController(
            StudentRecordRepository studentRepository,
            AnnouncementRepository announcementRepository,
            GalleryImageRepository galleryRepository,
            AdmissionEnquiryRepository enquiryRepository,
            ContactMessageRepository contactMessageRepository,
            SchoolEventRepository schoolEventRepository,
            UserRepository userRepository,
            SchoolManagementService managementService) {
        this.studentRepository = studentRepository;
        this.announcementRepository = announcementRepository;
        this.galleryRepository = galleryRepository;
        this.enquiryRepository = enquiryRepository;
        this.contactMessageRepository = contactMessageRepository;
        this.schoolEventRepository = schoolEventRepository;
        this.userRepository = userRepository;
        this.managementService = managementService;
    }

    @GetMapping("/dashboard")
    public String adminDashboard(Model model) {
        var students = studentRepository.findAllByOrderByStudentNameAsc();
        var notices = announcementRepository.findAllByOrderByPublishedDateDesc();
        var galleryItems = galleryRepository.findAllByOrderByIdDesc();
        var schoolEvents = schoolEventRepository.findAllByOrderByEventDateAsc();
        var enquiries = enquiryRepository.findAllByOrderBySubmittedAtDesc();
        var contactMessages = contactMessageRepository.findAllByOrderByCreatedAtDesc();
        var staffAccounts = userRepository.findAllByOrderByCreatedAtDesc();
        long unreadCount = enquiryRepository.countByReadFalse() + contactMessageRepository.countByReadFalse();

        model.addAttribute("page", "admin");
        model.addAttribute("students", students);
        model.addAttribute("notices", notices);
        model.addAttribute("announcements", notices);
        model.addAttribute("galleryItems", galleryItems);
        model.addAttribute("galleryImages", galleryItems);
        model.addAttribute("schoolEvents", schoolEvents);
        model.addAttribute("events", schoolEvents);
        model.addAttribute("enquiries", enquiries);
        model.addAttribute("contactMessages", contactMessages);
        model.addAttribute("messages", contactMessages);
        model.addAttribute("staffAccounts", staffAccounts);
        model.addAttribute("accounts", staffAccounts);
        model.addAttribute("unreadCount", unreadCount);

        model.addAttribute("noticeCategories", AnnouncementCategory.values());
        model.addAttribute("announcementCategories", AnnouncementCategory.values());
        model.addAttribute("targetAudiences", TargetAudience.values());
        model.addAttribute("audiences", TargetAudience.values());
        model.addAttribute("galleryCategories", GalleryCategory.values());
        model.addAttribute("eventTypes", SchoolEventType.values());
        model.addAttribute("enquiryStatuses", EnquiryStatus.values());
        model.addAttribute("staffRoles", List.of(UserRole.ADMIN, UserRole.STAFF));

        if (!model.containsAttribute("studentForm")) {
            model.addAttribute("studentForm", new StudentForm());
        }
        if (!model.containsAttribute("examMarkForm")) {
            model.addAttribute("examMarkForm", new ExamMarkForm());
        }
        if (!model.containsAttribute("accountForm")) {
            model.addAttribute("accountForm", new AccountForm());
        }
        return "admin/dashboard";
    }

    // --- STUDENT MANAGEMENT & PASSWORD RESET ---

    @PostMapping({"/students/enroll", "/students"})
    public String enrollStudent(
            @Valid @ModelAttribute("studentForm") StudentForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.studentForm", bindingResult);
            redirectAttributes.addFlashAttribute("studentForm", form);
            redirectAttributes.addFlashAttribute("errorMessage", "Please correct the student enrollment errors.");
            return "redirect:/admin/dashboard";
        }
        try {
            managementService.enrollStudent(form);
            redirectAttributes.addFlashAttribute("successMessage", "Student enrolled successfully with admission number: " + form.getAdmissionNumber());
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/students/{id}/update")
    public String updateStudent(
            @PathVariable("id") Long id,
            @ModelAttribute StudentForm form,
            RedirectAttributes redirectAttributes) {
        try {
            managementService.updateStudent(id, form);
            redirectAttributes.addFlashAttribute("successMessage", "Student details updated successfully.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/students/{id}/delete")
    public String deleteStudent(
            @PathVariable("id") Long id,
            RedirectAttributes redirectAttributes) {
        try {
            managementService.deleteStudent(id);
            redirectAttributes.addFlashAttribute("successMessage", "Student record removed successfully.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Could not remove student record.");
        }
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/students/{id}/reset-password")
    public String resetStudentPassword(
            @PathVariable("id") Long id,
            @RequestParam(value = "newPassword", required = false) String newPassword,
            RedirectAttributes redirectAttributes) {
        try {
            String assignedPassword = managementService.resetStudentPassword(id, newPassword);
            redirectAttributes.addFlashAttribute("successMessage", "Student password successfully reset to: " + assignedPassword);
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/dashboard";
    }

    // --- STAFF, ADMIN & PRINCIPAL CREDENTIAL RESETS & SELF-SERVICE ---

    @PostMapping({"/users/{id}/reset-password", "/accounts/{id}/password"})
    public String resetUserPassword(
            @PathVariable("id") Long id,
            @RequestParam(value = "newPassword", required = false) String newPassword,
            @RequestParam(value = "temporaryPassword", required = false) String temporaryPassword,
            RedirectAttributes redirectAttributes) {
        try {
            String resolvedPassword = (newPassword != null && !newPassword.isBlank()) ? newPassword : temporaryPassword;
            managementService.resetUserPasswordById(id, resolvedPassword);
            redirectAttributes.addFlashAttribute("successMessage", "Account password updated successfully.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/users/reset-by-username")
    public String resetUserPasswordByUsername(
            @RequestParam("username") String username,
            @RequestParam("newPassword") String newPassword,
            RedirectAttributes redirectAttributes) {
        try {
            managementService.resetUserPasswordByUsername(username, newPassword);
            redirectAttributes.addFlashAttribute("successMessage", "Password updated successfully for account: " + username);
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/change-password")
    public String changeOwnPassword(
            Principal principal,
            @RequestParam("currentPassword") String currentPassword,
            @RequestParam("newPassword") String newPassword,
            RedirectAttributes redirectAttributes) {
        try {
            managementService.changeOwnPassword(principal != null ? principal.getName() : "", currentPassword, newPassword);
            redirectAttributes.addFlashAttribute("successMessage", "Your password has been updated successfully.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/dashboard";
    }

    @PostMapping({"/users/{id}/toggle-active", "/accounts/{id}/active"})
    public String toggleUserActive(
            @PathVariable("id") Long id,
            @RequestParam("active") boolean active,
            Principal principal,
            RedirectAttributes redirectAttributes) {
        try {
            managementService.setAccountActive(id, active, principal != null ? principal.getName() : "admin");
            redirectAttributes.addFlashAttribute("successMessage", "Account active status updated successfully.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/accounts")
    public String createAccount(
            @Valid @ModelAttribute("accountForm") AccountForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.accountForm", bindingResult);
            redirectAttributes.addFlashAttribute("accountForm", form);
            redirectAttributes.addFlashAttribute("errorMessage", "Please correct account creation errors.");
            return "redirect:/admin/dashboard";
        }
        try {
            managementService.createStaffOrAdminAccount(form);
            redirectAttributes.addFlashAttribute("successMessage", "Staff or Admin account created successfully: " + form.getUsername());
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/dashboard";
    }

    // --- FEE PAYMENTS & EXAM MARKS ---

    @PostMapping({"/students/{id}/fees", "/students/{id}/payments"})
    public String recordFeePayment(
            @PathVariable("id") Long studentId,
            @RequestParam("amount") BigDecimal amount,
            @RequestParam(value = "paymentMode", defaultValue = "CASH") String paymentMode,
            @RequestParam(value = "remarks", required = false) String remarks,
            RedirectAttributes redirectAttributes) {
        try {
            var payment = managementService.recordFeePayment(studentId, amount, paymentMode, remarks);
            redirectAttributes.addFlashAttribute("successMessage", "Fee payment recorded successfully (Receipt: " + payment.getReceiptNumber() + ").");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/students/{id}/marks")
    public String addExamMark(
            @PathVariable("id") Long studentId,
            @Valid @ModelAttribute("examMarkForm") ExamMarkForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Invalid exam mark details provided.");
            return "redirect:/admin/dashboard";
        }
        try {
            managementService.addExamMark(studentId, form);
            redirectAttributes.addFlashAttribute("successMessage", "Exam mark added successfully.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/dashboard";
    }

    // --- NOTICE / CIRCULAR MANAGEMENT (PDF & IMAGE UPLOADS) ---

    @PostMapping("/notices")
    public String publishNotice(
            @RequestParam("title") String title,
            @RequestParam("content") String content,
            @RequestParam(value = "category", required = false) AnnouncementCategory category,
            @RequestParam(value = "targetAudience", required = false) TargetAudience targetAudience,
            @RequestParam(value = "publishDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate publishDate,
            @RequestParam(value = "publishedDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate publishedDate,
            @RequestParam(value = "attachment", required = false) MultipartFile attachment,
            Principal principal,
            RedirectAttributes redirectAttributes) {
        try {
            LocalDate resolvedDate = publishDate != null ? publishDate : publishedDate;
            managementService.publishNotice(
                    title, content, category, targetAudience, resolvedDate, attachment,
                    principal != null ? principal.getName() : "admin");
            redirectAttributes.addFlashAttribute("successMessage", "Notice / Circular published successfully.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/announcements")
    public String publishAnnouncement(
            @RequestParam("title") String title,
            @RequestParam("content") String content,
            @RequestParam(value = "category", required = false) AnnouncementCategory category,
            @RequestParam(value = "targetAudience", required = false) TargetAudience targetAudience,
            @RequestParam(value = "publishDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate publishDate,
            @RequestParam(value = "publishedDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate publishedDate,
            @RequestParam(value = "attachment", required = false) MultipartFile attachment,
            Principal principal,
            RedirectAttributes redirectAttributes) {
        try {
            LocalDate resolvedDate = publishDate != null ? publishDate : publishedDate;
            managementService.publishNotice(
                    title, content, category, targetAudience, resolvedDate, attachment,
                    principal != null ? principal.getName() : "admin");
            redirectAttributes.addFlashAttribute("successMessage", "Notice / Circular published successfully.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/dashboard#content";
    }

    @PostMapping({"/notices/{id}/edit", "/announcements/{id}/update"})
    public String updateNotice(
            @PathVariable("id") Long id,
            @RequestParam("title") String title,
            @RequestParam("content") String content,
            @RequestParam(value = "category", required = false) AnnouncementCategory category,
            @RequestParam(value = "targetAudience", required = false) TargetAudience targetAudience,
            @RequestParam(value = "publishDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate publishDate,
            @RequestParam(value = "publishedDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate publishedDate,
            @RequestParam(value = "attachment", required = false) MultipartFile attachment,
            RedirectAttributes redirectAttributes) {
        try {
            LocalDate resolvedDate = publishDate != null ? publishDate : publishedDate;
            managementService.updateNotice(id, title, content, category, targetAudience, resolvedDate, attachment);
            redirectAttributes.addFlashAttribute("successMessage", "Notice updated successfully.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/dashboard";
    }

    @PostMapping({"/notices/{id}/delete", "/announcements/{id}/delete"})
    public String deleteNotice(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            managementService.deleteNotice(id);
            redirectAttributes.addFlashAttribute("successMessage", "Notice deleted permanently.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Could not delete notice.");
        }
        return "redirect:/admin/dashboard";
    }

    // --- CAMPUS GALLERY MANAGEMENT (PHOTO & PDF UPLOADS) ---

    @PostMapping("/gallery")
    public String addGalleryItem(
            @RequestParam(value = "caption", required = false) String caption,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "category", required = false) GalleryCategory category,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            @RequestParam(value = "imageUrl", required = false) String fallbackUrl,
            RedirectAttributes redirectAttributes) {
        try {
            String resolvedCaption = (caption != null && !caption.isBlank()) ? caption : title;
            managementService.addGalleryImage(resolvedCaption, category, imageFile, fallbackUrl);
            redirectAttributes.addFlashAttribute("successMessage", "Gallery item uploaded successfully.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/gallery/{id}/delete")
    public String deleteGalleryItem(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            managementService.deleteGalleryImage(id);
            redirectAttributes.addFlashAttribute("successMessage", "Gallery item removed successfully.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Could not delete gallery item.");
        }
        return "redirect:/admin/dashboard";
    }

    // --- INTERACTIVE EVENT CALENDAR MANAGEMENT ---

    @PostMapping("/events")
    public String createSchoolEvent(
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "eventDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate eventDate,
            @RequestParam(value = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(value = "eventType", required = false) SchoolEventType eventType,
            @RequestParam(value = "targetAudience", required = false) TargetAudience targetAudience,
            @RequestParam(value = "location", required = false) String location,
            RedirectAttributes redirectAttributes) {
        try {
            managementService.createSchoolEvent(title, description, eventDate, endDate, eventType, targetAudience, location);
            redirectAttributes.addFlashAttribute("successMessage", "Calendar event added successfully.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/dashboard#calendar-section";
    }

    @PostMapping("/events/{id}/delete")
    public String deleteSchoolEvent(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            managementService.deleteSchoolEvent(id);
            redirectAttributes.addFlashAttribute("successMessage", "Calendar event deleted successfully.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Could not delete calendar event.");
        }
        return "redirect:/admin/dashboard#calendar-section";
    }

    // --- INQUIRIES, MESSAGES & CSV EXPORT ---

    @PostMapping("/inquiries/{id}/status")
    public String updateEnquiryStatus(
            @PathVariable("id") Long id,
            @RequestParam("status") EnquiryStatus status,
            RedirectAttributes redirectAttributes) {
        try {
            managementService.updateEnquiryStatus(id, status);
            redirectAttributes.addFlashAttribute("successMessage", "Admission enquiry status updated.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/dashboard#inbox";
    }

    @PostMapping("/inquiries/{id}/archive")
    public String archiveEnquiry(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            managementService.archiveEnquiry(id);
            redirectAttributes.addFlashAttribute("successMessage", "Admission enquiry archived.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/dashboard#inbox";
    }

    @PostMapping("/messages/{id}/read")
    public String markMessageRead(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            managementService.markContactMessageRead(id);
            redirectAttributes.addFlashAttribute("successMessage", "Contact message marked as read.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/dashboard#inbox";
    }

    @PostMapping("/messages/{id}/archive")
    public String archiveMessage(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            managementService.archiveContactMessage(id);
            redirectAttributes.addFlashAttribute("successMessage", "Contact message archived.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/dashboard#inbox";
    }

    @GetMapping(value = "/inquiries/export.csv", produces = "text/csv")
    public ResponseEntity<byte[]> exportInquiriesCsv() {
        String csvContent = managementService.exportInquiriesCsv();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"brilliance-inquiries.csv\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(csvContent.getBytes(StandardCharsets.UTF_8));
    }
}