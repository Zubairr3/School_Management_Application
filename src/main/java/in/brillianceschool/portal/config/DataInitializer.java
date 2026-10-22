package in.brillianceschool.portal.config;

import in.brillianceschool.portal.model.Announcement;
import in.brillianceschool.portal.model.AnnouncementCategory;
import in.brillianceschool.portal.model.FeePayment;
import in.brillianceschool.portal.model.GalleryCategory;
import in.brillianceschool.portal.model.GalleryImage;
import in.brillianceschool.portal.model.SchoolEvent;
import in.brillianceschool.portal.model.SchoolEventType;
import in.brillianceschool.portal.model.StudentRecord;
import in.brillianceschool.portal.model.TargetAudience;
import in.brillianceschool.portal.model.User;
import in.brillianceschool.portal.model.UserRole;
import in.brillianceschool.portal.repository.AnnouncementRepository;
import in.brillianceschool.portal.repository.FeePaymentRepository;
import in.brillianceschool.portal.repository.GalleryImageRepository;
import in.brillianceschool.portal.repository.SchoolEventRepository;
import in.brillianceschool.portal.repository.StudentRecordRepository;
import in.brillianceschool.portal.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import javax.sql.DataSource;
import org.springframework.transaction.support.TransactionTemplate;

@Configuration
public class DataInitializer {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    CommandLineRunner seedDefaultData(
            UserRepository userRepository,
            StudentRecordRepository studentRepository,
            FeePaymentRepository feePaymentRepository,
            AnnouncementRepository announcementRepository,
            GalleryImageRepository galleryRepository,
            SchoolEventRepository schoolEventRepository,
            PasswordEncoder encoder,
            DataSource dataSource,
            TransactionTemplate transactionTemplate,
            @Value("${school.admin.username:principal}") String principalUsername,
            @Value("${school.admin.password:Brilliance@2026}") String principalPassword,
            @Value("${school.admin.office-username:admin_office}") String officeUsername,
            @Value("${school.admin.office-password:Office@2026}") String officePassword,
            @Value("${school.demo-student.username:BHS-2026-101}") String demoStudentUsername,
            @Value("${school.demo-student.password:Student@101}") String demoStudentPassword) {

        return args -> {
            DatabaseSchemaRepairConfig.repairPostgreSqlSchemaIfNeeded(dataSource);
            AtomicReference<User> principalRef = new AtomicReference<>();
            AtomicReference<StudentRecord> studentRef = new AtomicReference<>();

            // Step 1: Seed Admin & Student Accounts + Demo Student Record
            try {
                transactionTemplate.executeWithoutResult(status -> {
                    User principalUser = seedOrUpdateAdmin(userRepository, encoder, principalUsername.trim(), principalPassword);
                    principalRef.set(principalUser);
                    seedOrUpdateAdmin(userRepository, encoder, officeUsername.trim(), officePassword);

                    String normalizedAdmissionNo = demoStudentUsername.trim().toUpperCase(Locale.ROOT);
                    User studentUser = userRepository.findByUsernameIgnoreCase(normalizedAdmissionNo)
                            .orElseGet(() -> {
                                User u = new User();
                                u.setUsername(normalizedAdmissionNo);
                                u.setRole(UserRole.STUDENT);
                                u.setActive(true);
                                u.setPasswordHash(encoder.encode(demoStudentPassword));
                                return userRepository.save(u);
                            });

                    boolean updatedUser = false;
                    if (studentUser.getRole() == null || !studentUser.getRole().isStudent()) {
                        studentUser.setRole(UserRole.STUDENT);
                        updatedUser = true;
                    }
                    if (!studentUser.isActive()) {
                        studentUser.setActive(true);
                        updatedUser = true;
                    }
                    if (studentUser.getPasswordHash() == null
                            || studentUser.getPasswordHash().startsWith("!RESET_REQUIRED!")
                            || !encoder.matches(demoStudentPassword, studentUser.getPasswordHash())) {
                        studentUser.setPasswordHash(encoder.encode(demoStudentPassword));
                        updatedUser = true;
                    }
                    if (updatedUser) {
                        studentUser = userRepository.save(studentUser);
                    }

                    final User linkedUser = studentUser;
                    StudentRecord seededStudent = studentRepository.findByAdmissionNumberIgnoreCase(normalizedAdmissionNo)
                            .or(() -> studentRepository.findByUserUsernameIgnoreCase(normalizedAdmissionNo))
                            .map(existing -> {
                                boolean changed = false;
                                if (existing.getUser() == null) {
                                    existing.setUser(linkedUser);
                                    changed = true;
                                }
                                if (existing.getAdmissionNumber() == null || existing.getAdmissionNumber().isBlank()) {
                                    existing.setAdmissionNumber(normalizedAdmissionNo);
                                    changed = true;
                                }
                                if (existing.getRollNumber() == null || existing.getRollNumber().isBlank()) {
                                    existing.setRollNumber("101");
                                    changed = true;
                                }
                                if (existing.getStudentName() == null || existing.getStudentName().isBlank()) {
                                    existing.setStudentName("Aarav Reddy");
                                    changed = true;
                                }
                                if (existing.getClassName() == null || existing.getClassName().isBlank()) {
                                    existing.setClassName("Class X");
                                    changed = true;
                                }
                                if (existing.getSection() == null || existing.getSection().isBlank()) {
                                    existing.setSection("A");
                                    changed = true;
                                }
                                if (existing.getFatherName() == null || existing.getFatherName().isBlank()) {
                                    existing.setFatherName("Suresh Reddy");
                                    changed = true;
                                }
                                if (existing.getMobileNumber() == null || !existing.getMobileNumber().matches("^[6-9]\\d{9}$")) {
                                    existing.setMobileNumber("9876543210");
                                    changed = true;
                                }
                                if (existing.getAttendancePercentage() == null) {
                                    existing.setAttendancePercentage(new BigDecimal("94.50"));
                                    changed = true;
                                }
                                if (existing.getTotalFees() == null || existing.getTotalFees().compareTo(BigDecimal.ZERO) <= 0) {
                                    existing.setTotalFees(new BigDecimal("35000.00"));
                                    changed = true;
                                }
                                if (existing.getPaidFees() == null) {
                                    existing.setPaidFees(new BigDecimal("20000.00"));
                                    changed = true;
                                }
                                return changed ? studentRepository.save(existing) : existing;
                            })
                            .orElseGet(() -> {
                                StudentRecord record = new StudentRecord();
                                record.setUser(linkedUser);
                                record.setAdmissionNumber(normalizedAdmissionNo);
                                record.setRollNumber("101");
                                record.setStudentName("Aarav Reddy");
                                record.setGradeClass("Class X");
                                record.setSection("A");
                                record.setGuardianName("Suresh Reddy");
                                record.setContactNumber("9876543210");
                                record.setAttendancePercentage(new BigDecimal("94.50"));
                                record.setPresentDays(189);
                                record.setTotalWorkingDays(200);
                                record.setTotalFees(new BigDecimal("35000.00"));
                                record.setPaidFees(new BigDecimal("20000.00"));

                                StudentRecord.ExamMark mark1 = new StudentRecord.ExamMark();
                                mark1.setExamName("Formative Assessment I");
                                mark1.setSubject("Mathematics");
                                mark1.setMarksObtained(96);
                                mark1.setMaxMarks(BigDecimal.valueOf(100));
                                mark1.setExamDate(LocalDate.now().minusDays(20));
                                mark1.setRemarks("Consistent problem solver");
                                record.getExamMarks().add(mark1);

                                StudentRecord.ExamMark mark2 = new StudentRecord.ExamMark();
                                mark2.setExamName("Formative Assessment I");
                                mark2.setSubject("Physical Science");
                                mark2.setMarksObtained(92);
                                mark2.setMaxMarks(BigDecimal.valueOf(100));
                                mark2.setExamDate(LocalDate.now().minusDays(18));
                                mark2.setRemarks("Excellent laboratory work");
                                record.getExamMarks().add(mark2);

                                return studentRepository.save(record);
                            });
                    studentRef.set(seededStudent);
                });
            } catch (Exception ex) {
                log.warn("Non-fatal warning seeding accounts/student: {}", ex.getMessage());
            }

            // Step 2: Seed Demo Fee Payment Receipt
            try {
                transactionTemplate.executeWithoutResult(status -> {
                    StudentRecord seededStudent = studentRef.get();
                    if (seededStudent != null && !feePaymentRepository.existsByReceiptNumber("RCPT-2026-101A")) {
                        FeePayment initialReceipt = new FeePayment();
                        initialReceipt.setStudent(seededStudent);
                        initialReceipt.setReceiptNumber("RCPT-2026-101A");
                        initialReceipt.setAmount(new BigDecimal("20000.00"));
                        initialReceipt.setPaymentDate(LocalDate.now().minusDays(30));
                        initialReceipt.setPaymentMode("UPI / Online");
                        initialReceipt.setRemarks("Term I Tuition & Academic Fee Installment");
                        feePaymentRepository.save(initialReceipt);
                    }
                });
            } catch (Exception ex) {
                log.warn("Non-fatal warning seeding fee receipt: {}", ex.getMessage());
            }

            // Step 3: Seed Default Notices
            try {
                transactionTemplate.executeWithoutResult(status -> {
                    if (announcementRepository.count() == 0) {
                        User principalUser = principalRef.get();
                        Announcement admissionsNotice = new Announcement();
                        admissionsNotice.setTitle("Admissions Open for 2026–2027");
                        admissionsNotice.setCategory(AnnouncementCategory.ADMISSIONS);
                        admissionsNotice.setTargetAudience(TargetAudience.ALL);
                        admissionsNotice.setPublishedDate(LocalDate.now().minusDays(3));
                        admissionsNotice.setContent("Applications and school office enquiries are open from Pre-Primary (Nursery, LKG, UKG) through Class X SSC Board at Brilliance English Medium High School, Penukonda.");
                        admissionsNotice.setCreatedBy(principalUser);
                        announcementRepository.save(admissionsNotice);

                        Announcement examNotice = new Announcement();
                        examNotice.setTitle("Term I Formative Assessment Schedule");
                        examNotice.setCategory(AnnouncementCategory.EXAMS);
                        examNotice.setTargetAudience(TargetAudience.ALL);
                        examNotice.setPublishedDate(LocalDate.now().minusDays(1));
                        examNotice.setContent("Formative Assessment I timetable and revision guidelines have been shared with students and parents.");
                        examNotice.setCreatedBy(principalUser);
                        announcementRepository.save(examNotice);
                    }
                });
            } catch (Exception ex) {
                log.warn("Non-fatal warning seeding notices: {}", ex.getMessage());
            }

            // Step 4: Seed Default Gallery Items
            try {
                transactionTemplate.executeWithoutResult(status -> {
                    if (galleryRepository.count() == 0) {
                        GalleryImage assembly = new GalleryImage();
                        assembly.setTitle("Morning Assembly Prayer & Pledge");
                        assembly.setCaption("Morning Assembly Prayer & Pledge");
                        assembly.setCategory(GalleryCategory.ASSEMBLY);
                        assembly.setImageUrl("/images/assembly1.jpeg");
                        assembly.setPublished(true);
                        galleryRepository.save(assembly);

                        GalleryImage campus = new GalleryImage();
                        campus.setTitle("Brilliance School Campus, Penukonda");
                        campus.setCaption("Brilliance School Campus, Penukonda");
                        campus.setCategory(GalleryCategory.CAMPUS);
                        campus.setImageUrl("/images/campus.jpeg");
                        campus.setPublished(true);
                        galleryRepository.save(campus);
                    }
                });
            } catch (Exception ex) {
                log.warn("Non-fatal warning seeding gallery items: {}", ex.getMessage());
            }

            // Step 5: Seed Default School Calendar Events
            try {
                transactionTemplate.executeWithoutResult(status -> {
                    if (schoolEventRepository.count() == 0) {
                        schoolEventRepository.save(new SchoolEvent(
                                "Deepavali Festival Holiday",
                                "School remains closed for Deepavali celebrations. Regular classes resume the following working day.",
                                LocalDate.now().plusDays(9),
                                LocalDate.now().plusDays(10),
                                SchoolEventType.HOLIDAY,
                                TargetAudience.ALL,
                                "All Wings (Pre-Primary to Class X)"));

                        schoolEventRepository.save(new SchoolEvent(
                                "Summative Assessment I (SA-I) Examinations",
                                "First terminal summative examinations for Classes I through X SSC Board.",
                                LocalDate.now().plusDays(18),
                                LocalDate.now().plusDays(25),
                                SchoolEventType.EXAM,
                                TargetAudience.ALL,
                                "Examination Halls, Penukonda Campus"));

                        schoolEventRepository.save(new SchoolEvent(
                                "Annual Science & Mathematics Exhibition",
                                "Student project demonstrations, working models, and robotics displays open to parents and guests.",
                                LocalDate.now().plusDays(32),
                                LocalDate.now().plusDays(32),
                                SchoolEventType.EVENT,
                                TargetAudience.ALL,
                                "Brilliance Main Auditorium"));

                        schoolEventRepository.save(new SchoolEvent(
                                "Inter-House Annual Sports & Athletics Meet",
                                "Track events, relay races, kabaddi, volleyball, and house championship trophy presentation.",
                                LocalDate.now().plusDays(45),
                                LocalDate.now().plusDays(46),
                                SchoolEventType.SPORTS,
                                TargetAudience.ALL,
                                "Brilliance School Sports Ground"));

                        schoolEventRepository.save(new SchoolEvent(
                                "Term I Parent-Teacher Interactive Meet",
                                "One-on-one review of student report cards, attendance progress, and SSC board preparation.",
                                LocalDate.now().plusDays(30),
                                LocalDate.now().plusDays(30),
                                SchoolEventType.MEETING,
                                TargetAudience.PARENTS,
                                "Respective Classrooms"));
                    }
                });
            } catch (Exception ex) {
                log.warn("Non-fatal warning seeding calendar events: {}", ex.getMessage());
            }
        };
    }

    private User seedOrUpdateAdmin(UserRepository userRepository, PasswordEncoder encoder, String username, String rawPassword) {
        return userRepository.findByUsernameIgnoreCase(username).map(existing -> {
            boolean changed = false;
            if (existing.getRole() == null || !existing.getRole().isAdmin()) {
                existing.setRole(UserRole.ADMIN);
                changed = true;
            }
            if (!existing.isActive()) {
                existing.setActive(true);
                changed = true;
            }
            if (existing.getPasswordHash() == null
                    || existing.getPasswordHash().startsWith("!RESET_REQUIRED!")
                    || !encoder.matches(rawPassword, existing.getPasswordHash())) {
                existing.setPasswordHash(encoder.encode(rawPassword));
                changed = true;
            }
            return changed ? userRepository.save(existing) : existing;
        }).orElseGet(() -> {
            User admin = new User();
            admin.setUsername(username);
            admin.setRole(UserRole.ADMIN);
            admin.setActive(true);
            admin.setPasswordHash(encoder.encode(rawPassword));
            return userRepository.save(admin);
        });
    }
}
