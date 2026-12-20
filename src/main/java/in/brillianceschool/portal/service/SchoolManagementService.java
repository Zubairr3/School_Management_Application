package in.brillianceschool.portal.service;

import in.brillianceschool.portal.model.AdmissionEnquiry;
import in.brillianceschool.portal.model.Announcement;
import in.brillianceschool.portal.model.AnnouncementCategory;
import in.brillianceschool.portal.model.ContactMessage;
import in.brillianceschool.portal.model.EnquiryStatus;
import in.brillianceschool.portal.model.FeePayment;
import in.brillianceschool.portal.model.GalleryCategory;
import in.brillianceschool.portal.model.GalleryImage;
import in.brillianceschool.portal.model.SchoolEvent;
import in.brillianceschool.portal.model.SchoolEventType;
import in.brillianceschool.portal.model.StudentRecord;
import in.brillianceschool.portal.model.TargetAudience;
import in.brillianceschool.portal.model.User;
import in.brillianceschool.portal.model.UserRole;
import in.brillianceschool.portal.repository.AdmissionEnquiryRepository;
import in.brillianceschool.portal.repository.AnnouncementRepository;
import in.brillianceschool.portal.repository.ContactMessageRepository;
import in.brillianceschool.portal.repository.FeePaymentRepository;
import in.brillianceschool.portal.repository.GalleryImageRepository;
import in.brillianceschool.portal.repository.SchoolEventRepository;
import in.brillianceschool.portal.repository.StudentRecordRepository;
import in.brillianceschool.portal.repository.UserRepository;
import in.brillianceschool.portal.web.AccountForm;
import in.brillianceschool.portal.web.ExamMarkForm;
import in.brillianceschool.portal.web.StudentForm;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class SchoolManagementService {

    private static final DateTimeFormatter CSV_TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final UserRepository userRepository;
    private final StudentRecordRepository studentRepository;
    private final AnnouncementRepository announcementRepository;
    private final GalleryImageRepository galleryRepository;
    private final FeePaymentRepository feePaymentRepository;
    private final AdmissionEnquiryRepository enquiryRepository;
    private final ContactMessageRepository contactMessageRepository;
    private final SchoolEventRepository schoolEventRepository;
    private final FileStorageService fileStorageService;
    private final PasswordEncoder passwordEncoder;
    private final String defaultStudentPassword;

    public SchoolManagementService(
            UserRepository userRepository,
            StudentRecordRepository studentRepository,
            AnnouncementRepository announcementRepository,
            GalleryImageRepository galleryRepository,
            FeePaymentRepository feePaymentRepository,
            AdmissionEnquiryRepository enquiryRepository,
            ContactMessageRepository contactMessageRepository,
            SchoolEventRepository schoolEventRepository,
            FileStorageService fileStorageService,
            PasswordEncoder passwordEncoder,
            @Value("${school.demo-student.password:Student@101}") String defaultStudentPassword) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.announcementRepository = announcementRepository;
        this.galleryRepository = galleryRepository;
        this.feePaymentRepository = feePaymentRepository;
        this.enquiryRepository = enquiryRepository;
        this.contactMessageRepository = contactMessageRepository;
        this.schoolEventRepository = schoolEventRepository;
        this.fileStorageService = fileStorageService;
        this.passwordEncoder = passwordEncoder;
        this.defaultStudentPassword = defaultStudentPassword;
    }

    // =========================================================================
    // 1. PASSWORD RESET WORKFLOWS (STUDENT, ADMIN, PRINCIPAL & SELF-SERVICE)
    // =========================================================================

    @Transactional
    public String resetStudentPassword(Long studentId) {
        return resetStudentPassword(studentId, null);
    }

    @Transactional
    public String resetStudentPassword(Long studentId, String customNewPassword) {
        StudentRecord student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student record not found for ID: " + studentId));

        User user = student.getUser();
        if (user == null) {
            String normalizedAdmission = student.getAdmissionNumber().trim().toUpperCase(Locale.ROOT);
            user = userRepository.findByUsernameIgnoreCase(normalizedAdmission)
                    .orElseGet(() -> {
                        User newUser = new User();
                        newUser.setUsername(normalizedAdmission);
                        newUser.setRole(UserRole.STUDENT);
                        newUser.setActive(true);
                        return newUser;
                    });
            student.setUser(user);
        }

        String resetTargetPassword;
        if (customNewPassword != null && !customNewPassword.isBlank()) {
            if (customNewPassword.trim().length() < 6) {
                throw new IllegalArgumentException("New student password must be at least 6 characters.");
            }
            resetTargetPassword = customNewPassword.trim();
        } else {
            resetTargetPassword = (defaultStudentPassword != null && !defaultStudentPassword.isBlank())
                    ? defaultStudentPassword.trim()
                    : "Student@101";
        }

        user.setRole(UserRole.STUDENT);
        user.setActive(true);
        user.setPasswordHash(passwordEncoder.encode(resetTargetPassword));
        userRepository.save(user);
        studentRepository.save(student);

        return resetTargetPassword;
    }

    @Transactional
    public void resetUserPasswordById(Long userId, String newRawPassword) {
        if (newRawPassword == null || newRawPassword.trim().length() < 6) {
            throw new IllegalArgumentException("New password must be at least 6 characters.");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found for ID: " + userId));
        user.setPasswordHash(passwordEncoder.encode(newRawPassword.trim()));
        user.setActive(true);
        userRepository.save(user);
    }

    @Transactional
    public void resetUserPasswordByUsername(String username, String newRawPassword) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username is required.");
        }
        if (newRawPassword == null || newRawPassword.trim().length() < 6) {
            throw new IllegalArgumentException("New password must be at least 6 characters.");
        }
        User user = userRepository.findByUsernameIgnoreCase(username.trim())
                .orElseThrow(() -> new IllegalArgumentException("User account not found: " + username));
        user.setPasswordHash(passwordEncoder.encode(newRawPassword.trim()));
        user.setActive(true);
        userRepository.save(user);
    }

    @Transactional
    public void changeOwnPassword(String username, String currentPassword, String newPassword) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Authenticated username is required.");
        }
        User user = userRepository.findByUsernameIgnoreCase(username.trim())
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + username));

        if (currentPassword == null || !passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }
        if (newPassword == null || newPassword.trim().length() < 6) {
            throw new IllegalArgumentException("New password must be at least 6 characters.");
        }

        user.setPasswordHash(passwordEncoder.encode(newPassword.trim()));
        userRepository.save(user);
    }

    // =========================================================================
    // 2. CIRCULARS & NOTICES (SUPPORTS .JPG, .JPEG, .PNG, .WEBP, AND .PDF)
    // =========================================================================

    @Transactional
    public Announcement publishNotice(
            String title,
            String content,
            AnnouncementCategory category,
            TargetAudience targetAudience,
            LocalDate publishDate,
            MultipartFile attachment,
            String username) {

        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Notice title is required.");
        }
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Notice content is required.");
        }

        Announcement notice = new Announcement();
        notice.setTitle(title.trim());
        notice.setContent(content.trim());
        notice.setCategory(category != null ? category : AnnouncementCategory.CIRCULAR);
        notice.setTargetAudience(targetAudience != null ? targetAudience : TargetAudience.ALL);
        notice.setPublishDate(publishDate != null ? publishDate : LocalDate.now());

        if (username != null && !username.isBlank()) {
            userRepository.findByUsernameIgnoreCase(username.trim()).ifPresent(notice::setCreatedBy);
        }

        if (attachment != null && !attachment.isEmpty()) {
            FileStorageService.StoredFile stored = fileStorageService.storeNoticeAttachment(attachment);
            notice.setAttachmentUrl(stored.publicUrl());
            notice.setAttachmentType(stored.attachmentType());
            notice.setOriginalFilename(stored.originalFilename());
        }

        return announcementRepository.save(notice);
    }

    @Transactional
    public Announcement updateNotice(
            Long id,
            String title,
            String content,
            AnnouncementCategory category,
            TargetAudience targetAudience,
            LocalDate publishDate,
            MultipartFile attachment) {

        Announcement notice = announcementRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Notice not found."));

        if (title != null && !title.isBlank()) {
            notice.setTitle(title.trim());
        }
        if (content != null && !content.isBlank()) {
            notice.setContent(content.trim());
        }
        if (category != null) {
            notice.setCategory(category);
        }
        if (targetAudience != null) {
            notice.setTargetAudience(targetAudience);
        }
        if (publishDate != null) {
            notice.setPublishDate(publishDate);
        }

        if (attachment != null && !attachment.isEmpty()) {
            fileStorageService.deleteIfLocalUpload(notice.getAttachmentUrl());
            FileStorageService.StoredFile stored = fileStorageService.storeNoticeAttachment(attachment);
            notice.setAttachmentUrl(stored.publicUrl());
            notice.setAttachmentType(stored.attachmentType());
            notice.setOriginalFilename(stored.originalFilename());
        }

        return announcementRepository.save(notice);
    }

    @Transactional
    public void deleteNotice(Long id) {
        announcementRepository.findById(id).ifPresent(notice -> {
            fileStorageService.deleteIfLocalUpload(notice.getAttachmentUrl());
            announcementRepository.delete(notice);
        });
    }

    // =========================================================================
    // 3. CAMPUS GALLERY (SUPPORTS .JPG, .JPEG, .PNG, .WEBP, AND .PDF)
    // =========================================================================

    @Transactional
    public GalleryImage addGalleryImage(
            String caption,
            GalleryCategory category,
            MultipartFile imageFile,
            String fallbackImageUrl) {

        if (caption == null || caption.isBlank()) {
            throw new IllegalArgumentException("Gallery caption is required.");
        }

        GalleryImage item = new GalleryImage();
        item.setTitle(caption.trim());
        item.setCaption(caption.trim());
        item.setCategory(category != null ? category : GalleryCategory.CAMPUS);
        item.setPublished(true);
        item.setCreatedAt(LocalDateTime.now());

        if (imageFile != null && !imageFile.isEmpty()) {
            FileStorageService.StoredFile stored = fileStorageService.storeGalleryImage(imageFile);
            item.setImageUrl(stored.publicUrl());
            item.setOriginalFilename(stored.originalFilename());
        } else if (fallbackImageUrl != null && !fallbackImageUrl.isBlank()) {
            item.setImageUrl(fallbackImageUrl.trim());
        } else {
            throw new IllegalArgumentException("Please upload an image or PDF file from your computer.");
        }

        return galleryRepository.save(item);
    }

    @Transactional
    public void deleteGalleryImage(Long id) {
        galleryRepository.findById(id).ifPresent(item -> {
            fileStorageService.deleteIfLocalUpload(item.getImageUrl());
            galleryRepository.delete(item);
        });
    }

    // =========================================================================
    // 4. INTERACTIVE SCHOOL EVENT CALENDAR (EVENTS, HOLIDAYS, EXAM SCHEDULES)
    // =========================================================================

    @Transactional
    public SchoolEvent createSchoolEvent(
            String title,
            String description,
            LocalDate eventDate,
            LocalDate endDate,
            SchoolEventType eventType,
            TargetAudience targetAudience,
            String location) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Event title is required.");
        }
        LocalDate start = eventDate != null ? eventDate : LocalDate.now();
        LocalDate end = (endDate != null && !endDate.isBefore(start)) ? endDate : start;
        SchoolEvent event = new SchoolEvent(
                title.trim(),
                description != null ? description.trim() : "",
                start,
                end,
                eventType != null ? eventType : SchoolEventType.EVENT,
                targetAudience != null ? targetAudience : TargetAudience.ALL,
                (location != null && !location.isBlank()) ? location.trim() : "Main Campus, Penukonda");
        return schoolEventRepository.save(event);
    }

    @Transactional
    public void deleteSchoolEvent(Long id) {
        schoolEventRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<SchoolEvent> findAllSchoolEvents() {
        return schoolEventRepository.findAllByOrderByEventDateAsc();
    }

    // =========================================================================
    // 5. STUDENT ENROLLMENT, UPDATE, DELETION, FEES & EXAM MARKS
    // =========================================================================

    @Transactional
    public StudentRecord enrollStudent(StudentForm form) {
        String normalizedAdmissionNo = form.getAdmissionNumber().trim().toUpperCase(Locale.ROOT);
        if (userRepository.existsByUsernameIgnoreCase(normalizedAdmissionNo)
                || studentRepository.findByAdmissionNumberIgnoreCase(normalizedAdmissionNo).isPresent()) {
            throw new IllegalArgumentException("Admission number already exists: " + normalizedAdmissionNo);
        }

        User studentUser = new User();
        studentUser.setUsername(normalizedAdmissionNo);
        studentUser.setRole(UserRole.STUDENT);
        studentUser.setActive(true);
        String rawPassword = (form.getInitialPassword() != null && !form.getInitialPassword().isBlank())
                ? form.getInitialPassword().trim()
                : defaultStudentPassword;
        studentUser.setPasswordHash(passwordEncoder.encode(rawPassword));
        studentUser = userRepository.save(studentUser);

        StudentRecord record = new StudentRecord();
        record.setUser(studentUser);
        record.setAdmissionNumber(normalizedAdmissionNo);
        record.setRollNumber(form.getRollNumber());
        record.setStudentName(form.getStudentName().trim());
        record.setGradeClass(form.getGradeClass().trim());
        record.setSection(form.getSection().trim());
        record.setGuardianName(form.getGuardianName().trim());
        record.setContactNumber(form.getContactNumber().trim());
        record.setAttendancePercentage(form.getAttendancePercentage());
        record.setDaysPresent(form.getDaysPresent());
        record.setDaysAbsent(form.getDaysAbsent());
        record.setTotalFees(form.getTotalFees());
        record.setPaidFees(form.getPaidFees() != null ? form.getPaidFees() : BigDecimal.ZERO);

        return studentRepository.save(record);
    }

    @Transactional
    public StudentRecord updateStudent(Long studentId, StudentForm form) {
        StudentRecord record = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found for ID: " + studentId));

        if (form.getRollNumber() != null && !form.getRollNumber().isBlank()) {
            record.setRollNumber(form.getRollNumber().trim());
        }
        if (form.getStudentName() != null && !form.getStudentName().isBlank()) {
            record.setStudentName(form.getStudentName().trim());
        }
        if (form.getClassName() != null && !form.getClassName().isBlank()) {
            record.setClassName(form.getClassName().trim());
        }
        if (form.getSection() != null && !form.getSection().isBlank()) {
            record.setSection(form.getSection().trim());
        }
        if (form.getFatherName() != null && !form.getFatherName().isBlank()) {
            record.setFatherName(form.getFatherName().trim());
        }
        if (form.getMobileNumber() != null && !form.getMobileNumber().isBlank()) {
            record.setMobileNumber(form.getMobileNumber().trim());
        }
        if (form.getAttendancePercentage() != null) {
            record.setAttendancePercentage(form.getAttendancePercentage());
        }
        record.setDaysPresent(form.getDaysPresent());
        record.setDaysAbsent(form.getDaysAbsent());
        if (form.getTotalFees() != null) {
            record.setTotalFees(form.getTotalFees());
        }
        if (form.getPaidFees() != null) {
            record.setPaidFees(form.getPaidFees());
        }

        return studentRepository.save(record);
    }

    @Transactional
    public void deleteStudent(Long studentId) {
        studentRepository.findById(studentId).ifPresent(student -> {
            User linkedUser = student.getUser();
            studentRepository.delete(student);
            if (linkedUser != null && linkedUser.getRole().isStudent()) {
                userRepository.delete(linkedUser);
            }
        });
    }

    @Transactional
    public FeePayment recordFeePayment(Long studentId, BigDecimal amount, String paymentMode, String remarks) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero.");
        }
        StudentRecord student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found."));

        BigDecimal pending = student.getTotalFees().subtract(student.getPaidFees()).max(BigDecimal.ZERO);
        if (amount.compareTo(pending) > 0) {
            throw new IllegalArgumentException("Payment amount cannot exceed pending balance of ₹" + pending);
        }

        student.setPaidFees(student.getPaidFees().add(amount));
        studentRepository.save(student);

        FeePayment payment = new FeePayment();
        payment.setStudent(student);
        payment.setAmount(amount);
        payment.setPaymentDate(LocalDate.now());
        payment.setPaymentMode(paymentMode != null && !paymentMode.isBlank() ? paymentMode : "CASH");
        payment.setReceiptNumber("RCPT-" + LocalDate.now().getYear() + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase(Locale.ROOT));
        payment.setRemarks(remarks);

        return feePaymentRepository.save(payment);
    }

    @Transactional
    public void addExamMark(Long studentId, ExamMarkForm form) {
        StudentRecord student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found."));
        BigDecimal marks = form.getMarks() != null ? form.getMarks() : BigDecimal.ZERO;
        BigDecimal maxMarks = form.getMaxMarks() != null ? form.getMaxMarks() : BigDecimal.valueOf(100);
        if (marks.compareTo(BigDecimal.ZERO) < 0 || marks.compareTo(maxMarks) > 0) {
            throw new IllegalArgumentException("Marks obtained must be between 0 and maximum marks.");
        }

        StudentRecord.ExamMark mark = new StudentRecord.ExamMark();
        mark.setExamName(form.getExamName().trim());
        mark.setSubject(form.getSubject().trim());
        mark.setMarks(marks);
        mark.setMaxMarks(maxMarks);
        mark.setExamDate(form.getExamDate() != null ? form.getExamDate() : LocalDate.now());
        mark.setRemarks(form.getRemarks());

        student.getExamMarks().add(mark);
        studentRepository.save(student);
    }

    // =========================================================================
    // 6. STAFF & ADMIN ACCOUNT MANAGEMENT
    // =========================================================================

    @Transactional
    public User createStaffOrAdminAccount(AccountForm form) {
        String username = form.getUsername().trim();
        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new IllegalArgumentException("Account username already exists: " + username);
        }
        User user = new User();
        user.setUsername(username);
        user.setRole(form.getRole() != null ? form.getRole().normalize() : UserRole.STAFF);
        user.setActive(true);
        user.setPasswordHash(passwordEncoder.encode(form.getPassword().trim()));
        return userRepository.save(user);
    }

    @Transactional
    public User createStaffAccount(String username, UserRole role, String rawPassword) {
        String trimmed = username.trim();
        if (userRepository.existsByUsernameIgnoreCase(trimmed)) {
            return userRepository.findByUsernameIgnoreCase(trimmed).orElseThrow();
        }
        User user = new User();
        user.setUsername(trimmed);
        user.setRole(role != null ? role.normalize() : UserRole.STAFF);
        user.setActive(true);
        user.setPasswordHash(passwordEncoder.encode(rawPassword != null ? rawPassword : "Password@123"));
        return userRepository.save(user);
    }

    @Transactional
    public void setAccountActive(Long userId, boolean active, String updatedBy) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        if (!active && updatedBy != null && user.getUsername().equalsIgnoreCase(updatedBy.trim())) {
            throw new IllegalArgumentException("Cannot deactivate your own currently active administrator account.");
        }

        if (!active && user.getRole() != null && user.getRole().isAdmin() && user.isActive()) {
            long activeAdmins = userRepository.findAll().stream()
                    .filter(u -> u.isActive() && u.getRole() != null && u.getRole().isAdmin())
                    .count();
            if (activeAdmins <= 1) {
                throw new IllegalArgumentException("Cannot deactivate the last active administrator account.");
            }
        }

        user.setActive(active);
        userRepository.save(user);
    }

    // =========================================================================
    // 7. PUBLIC ENQUIRIES, CONTACT MESSAGES & CSV EXPORT
    // =========================================================================

    @Transactional
    public AdmissionEnquiry submitAdmission(AdmissionEnquiry enquiry) {
        if (enquiry.getReferenceCode() == null || enquiry.getReferenceCode().isBlank()) {
            String suffix;
            do {
                suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase(Locale.ROOT);
            } while (enquiryRepository.findForTracking("ADM-" + suffix, enquiry.getMobileNumber()).isPresent());
            enquiry.setReferenceCode("ADM-" + suffix);
        }
        return enquiryRepository.save(enquiry);
    }

    @Transactional(readOnly = true)
    public java.util.Optional<AdmissionEnquiry> trackAdmission(String referenceCode, String mobileNumber) {
        if (referenceCode == null || referenceCode.isBlank() || mobileNumber == null || mobileNumber.isBlank()) {
            return java.util.Optional.empty();
        }
        return enquiryRepository.findForTracking(referenceCode.trim().toUpperCase(Locale.ROOT),
                mobileNumber.trim());
    }

    @Transactional
    public ContactMessage submitContact(ContactMessage message) {
        return contactMessageRepository.save(message);
    }

    @Transactional
    public void updateEnquiryStatus(Long id, EnquiryStatus status) {
        AdmissionEnquiry enquiry = enquiryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Admission enquiry not found."));
        if (status != null) {
            enquiry.setStatus(status);
        }
        enquiry.setRead(true);
        enquiryRepository.save(enquiry);
    }

    @Transactional
    public void archiveEnquiry(Long id) {
        AdmissionEnquiry enquiry = enquiryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Admission enquiry not found."));
        enquiry.setRead(true);
        enquiry.setArchived(true);
        enquiryRepository.save(enquiry);
    }

    @Transactional
    public void markContactMessageRead(Long id) {
        ContactMessage message = contactMessageRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Contact message not found."));
        message.setRead(true);
        contactMessageRepository.save(message);
    }

    @Transactional
    public void archiveContactMessage(Long id) {
        ContactMessage message = contactMessageRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Contact message not found."));
        message.setRead(true);
        message.setArchived(true);
        contactMessageRepository.save(message);
    }

    @Transactional(readOnly = true)
    public String exportInquiriesCsv() {
        StringBuilder csv = new StringBuilder("type,received,name,phone,subject_or_class,status,details\n");
        for (AdmissionEnquiry enquiry : enquiryRepository.findAllByOrderBySubmittedAtDesc()) {
            csv.append("Admission Enquiry,")
               .append(escapeCsv(enquiry.getSubmittedAt() != null ? enquiry.getSubmittedAt().format(CSV_TIMESTAMP_FORMAT) : ""))
               .append(',')
               .append(escapeCsv(enquiry.getStudentName() + " (Parent: " + enquiry.getParentName() + ")"))
               .append(',')
               .append(escapeCsv(enquiry.getMobileNumber()))
               .append(',')
               .append(escapeCsv(enquiry.getGradeApplying()))
               .append(',')
               .append(escapeCsv(enquiry.isArchived() ? "ARCHIVED" : String.valueOf(enquiry.getStatus())))
               .append(',')
               .append(escapeCsv(enquiry.getMessage()))
               .append('\n');
        }
        for (ContactMessage msg : contactMessageRepository.findAllByOrderByCreatedAtDesc()) {
            csv.append("Contact Message,")
               .append(escapeCsv(msg.getCreatedAt() != null ? msg.getCreatedAt().format(CSV_TIMESTAMP_FORMAT) : ""))
               .append(',')
               .append(escapeCsv(msg.getSenderName()))
               .append(',')
               .append(escapeCsv(msg.getSenderPhone()))
               .append(',')
               .append(escapeCsv(msg.getSubject()))
               .append(',')
               .append(escapeCsv(msg.isArchived() ? "ARCHIVED" : (msg.isUnread() ? "UNREAD" : "READ")))
               .append(',')
               .append(escapeCsv(msg.getMessage()))
               .append('\n');
        }
        return csv.toString();
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "\"\"";
        }
        String sanitized = value.replace("\r", " ").replace("\n", " ").replace("\"", "\"\"");
        return "\"" + sanitized + "\"";
    }
}