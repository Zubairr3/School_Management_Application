package in.brillianceschool.portal;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import in.brillianceschool.portal.model.UserRole;
import in.brillianceschool.portal.repository.AdmissionEnquiryRepository;
import in.brillianceschool.portal.repository.AnnouncementRepository;
import in.brillianceschool.portal.repository.GalleryImageRepository;
import in.brillianceschool.portal.repository.SchoolEventRepository;
import in.brillianceschool.portal.repository.StudentRecordRepository;
import in.brillianceschool.portal.repository.UserRepository;
import in.brillianceschool.portal.service.SchoolManagementService;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:brilliance;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "app.upload.dir=target/test-uploads/",
        "school.admin.username=principal-test",
        "school.admin.password=Principal-Test-2026",
        "school.admin.office-username=office-test",
        "school.admin.office-password=Office-Test-2026",
        "school.demo-student.password=Student-Test-2026"
})
@AutoConfigureMockMvc
class SchoolPortalIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository users;
    @Autowired private AdmissionEnquiryRepository admissions;
    @Autowired private StudentRecordRepository students;
    @Autowired private AnnouncementRepository announcements;
    @Autowired private GalleryImageRepository gallery;
    @Autowired private SchoolEventRepository schoolEvents;
    @Autowired private SchoolManagementService school;
    @Autowired private PasswordEncoder encoder;

    @Test
    void seedsThreeRequestedAccountsWithHashedPasswords() {
        var principal = users.findByUsernameIgnoreCase("principal-test").orElseThrow();
        var office = users.findByUsernameIgnoreCase("office-test").orElseThrow();
        var student = users.findByUsernameIgnoreCase("BHS-2026-101").orElseThrow();
        Assertions.assertEquals(UserRole.ADMIN, principal.getRole());
        Assertions.assertEquals(UserRole.ADMIN, office.getRole());
        Assertions.assertEquals(UserRole.STUDENT, student.getRole());
        Assertions.assertTrue(encoder.matches("Principal-Test-2026", principal.getPasswordHash()));
        Assertions.assertTrue(encoder.matches("Office-Test-2026", office.getPasswordHash()));
        Assertions.assertTrue(encoder.matches("Student-Test-2026", student.getPasswordHash()));
    }

    @Test
    void publicRoutesRenderDedicatedPagesAndHomepageIncludesCsrf() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Explore admissions")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("</html>")));
        mockMvc.perform(get("/about")).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("OUR STORY")));
        mockMvc.perform(get("/academics")).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("SSC BOARD")));
        mockMvc.perform(get("/admissions")).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("ONLINE ADMISSION ENQUIRY")));
        mockMvc.perform(get("/notices")).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("Admissions Open")));
        mockMvc.perform(get("/gallery")).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("MOMENTS AT BRILLIANCE")));
        mockMvc.perform(get("/calendar")).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("Summative Assessment")));
        mockMvc.perform(get("/contact"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("contact/submit")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("info@brillianceschool.in")));
        mockMvc.perform(get("/login")).andExpect(status().isOk());
    }

    @Test
    void roleBasedRedirectionRoutesStudentAndAdminsCorrectly() throws Exception {
        mockMvc.perform(post("/login").with(csrf())
                        .param("username", "bhs-2026-101")
                        .param("password", "Student-Test-2026")
                        .param("portal", "student"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/portal/student"));

        mockMvc.perform(post("/login").with(csrf())
                        .param("username", "principal-test")
                        .param("password", "Principal-Test-2026")
                        .param("portal", "staff"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"));

        mockMvc.perform(post("/login").with(csrf())
                        .param("username", "office-test")
                        .param("password", "Office-Test-2026")
                        .param("portal", "staff"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"));
    }

    @Test
    void studentPortalRequiresAuthenticationAndShowsAttendanceFeeHistoryAndCalendar() throws Exception {
        mockMvc.perform(get("/portal/student")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("http://localhost/login"));
        mockMvc.perform(get("/portal/student").with(user("BHS-2026-101").roles("STUDENT")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Aarav Reddy")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("BHS-2026-101")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("94.5%")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("RCPT-2026-101A")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Summative Assessment")));
    }

    @Test
    void onlyAdministratorCanViewStudentAndInboxDashboard() throws Exception {
        mockMvc.perform(get("/admin/dashboard").with(user("teacher").roles("STAFF")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/dashboard").with(user("principal-test").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("ROLE-BASED ACCESS")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Inquiries")));
    }

    @Test
    void publicAdmissionEnquiryPersistsAndAdminCanPublishNoticeAndCalendarEvent() throws Exception {
        mockMvc.perform(post("/admissions/apply").with(csrf())
                        .param("studentName", "Maya Reddy")
                        .param("gradeApplying", "Primary")
                        .param("parentName", "Ravi Reddy")
                        .param("mobileNumber", "9876543213"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admissions"));

        var trackedEnquiry = admissions.findAllByOrderBySubmittedAtDesc().stream()
                .filter(enquiry -> "Maya Reddy".equals(enquiry.getStudentName()))
                .findFirst()
                .orElseThrow();
        Assertions.assertNotNull(trackedEnquiry.getReferenceCode());

        mockMvc.perform(post("/admissions/track").with(csrf())
                        .param("referenceCode", trackedEnquiry.getReferenceCode())
                        .param("mobileNumber", "9876543213"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admissions"));

        mockMvc.perform(post("/admin/announcements").with(user("principal-test").roles("ADMIN")).with(csrf())
                        .param("title", "Integration Test Circular")
                        .param("category", "CIRCULAR")
                        .param("content", "A valid circular created by an administrator.")
                        .param("publishedDate", "2026-10-19")
                        .param("targetAudience", "ALL"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard#content"));

        mockMvc.perform(post("/admin/events").with(user("principal-test").roles("ADMIN")).with(csrf())
                        .param("title", "Annual Cultural Fest")
                        .param("description", "Music, dance, and drama performances")
                        .param("eventDate", "2026-12-15")
                        .param("endDate", "2026-12-16")
                        .param("eventType", "CULTURAL")
                        .param("targetAudience", "ALL")
                        .param("location", "School Auditorium"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard#calendar-section"));

        Assertions.assertTrue(schoolEvents.findAllByOrderByEventDateAsc().stream()
                .anyMatch(e -> "Annual Cultural Fest".equals(e.getTitle())));
    }

    @Test
    void multiFormatUploadsAndDiskDeletionWorkForNoticesAndGallery() throws Exception {
        MockMultipartFile noticePdf = new MockMultipartFile(
                "attachment", "circular.pdf", "application/pdf", "%PDF-1.4 sample".getBytes(StandardCharsets.UTF_8));

        mockMvc.perform(multipart("/admin/notices").file(noticePdf)
                        .with(user("principal-test").roles("ADMIN")).with(csrf())
                        .param("title", "PDF Circular Upload Test")
                        .param("content", "Attached PDF circular")
                        .param("category", "CIRCULAR")
                        .param("targetAudience", "ALL"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"));

        var savedNotice = announcements.findAllByOrderByCreatedAtDesc().stream()
                .filter(n -> "PDF Circular Upload Test".equals(n.getTitle()))
                .findFirst().orElseThrow();
        Assertions.assertTrue(savedNotice.isPdfAttachment());
        Path noticeDiskFile = Paths.get("target/test-uploads").resolve(savedNotice.getAttachmentUrl().substring("/uploads/".length()));
        Assertions.assertTrue(Files.exists(noticeDiskFile));

        mockMvc.perform(post("/admin/notices/" + savedNotice.getId() + "/delete")
                        .with(user("principal-test").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection());
        Assertions.assertFalse(Files.exists(noticeDiskFile));

        MockMultipartFile galleryPng = new MockMultipartFile(
                "imageFile", "event.png", "image/png", new byte[] {(byte) 0x89, 0x50, 0x4E, 0x47});

        mockMvc.perform(multipart("/admin/gallery").file(galleryPng)
                        .with(user("office-test").roles("ADMIN")).with(csrf())
                        .param("caption", "Cultural Day PNG")
                        .param("category", "CULTURAL"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"));

        var savedGallery = gallery.findAllByOrderByIdDesc().stream()
                .filter(g -> "Cultural Day PNG".equals(g.getCaption()))
                .findFirst().orElseThrow();
        Path galleryDiskFile = Paths.get("target/test-uploads").resolve(savedGallery.getImageUrl().substring("/uploads/".length()));
        Assertions.assertTrue(Files.exists(galleryDiskFile));

        mockMvc.perform(post("/admin/gallery/" + savedGallery.getId() + "/delete")
                        .with(user("office-test").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection());
        Assertions.assertFalse(Files.exists(galleryDiskFile));
    }

    @Test
    void passwordResetWorkflowsFunctionForStudentAndAdmin() throws Exception {
        var studentRecord = students.findByAdmissionNoIgnoreCase("BHS-2026-101").orElseThrow();

        mockMvc.perform(post("/portal/student/change-password")
                        .with(user("BHS-2026-101").roles("STUDENT")).with(csrf())
                        .param("currentPassword", "Student-Test-2026")
                        .param("newPassword", "NewStudentPass@1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/portal/student"));
        Assertions.assertTrue(encoder.matches("NewStudentPass@1",
                users.findByUsernameIgnoreCase("BHS-2026-101").orElseThrow().getPasswordHash()));

        mockMvc.perform(post("/admin/students/" + studentRecord.getId() + "/reset-password")
                        .with(user("principal-test").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"));
        Assertions.assertTrue(encoder.matches("Student-Test-2026",
                users.findByUsernameIgnoreCase("BHS-2026-101").orElseThrow().getPasswordHash()));
    }

    @Test
    void adminCanCreateStaffAndCannotDeactivateTheLastAdmin() {
        var staff = school.createStaffAccount("new_teacher", UserRole.STAFF, "Teacher-Test-2026");
        Assertions.assertEquals(UserRole.STAFF, staff.getRole());
        Assertions.assertTrue(encoder.matches("Teacher-Test-2026", staff.getPasswordHash()));
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> school.setAccountActive(users.findByUsernameIgnoreCase("principal-test").orElseThrow().getId(), false, "principal-test"));
    }

    @Test
    void inboxExportIsAdminOnlyAndReturnsCsv() throws Exception {
        mockMvc.perform(get("/admin/inquiries/export.csv").with(user("teacher").roles("STAFF")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/inquiries/export.csv").with(user("principal-test").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/csv"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("type,received,name")));
    }
}