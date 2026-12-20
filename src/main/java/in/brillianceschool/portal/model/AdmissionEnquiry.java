package in.brillianceschool.portal.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

@Entity
@Table(name = "admission_enquiries")
public class AdmissionEnquiry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Student name is required")
    @Size(max = 120, message = "Student name cannot exceed 120 characters")
    @Column(name = "student_name", length = 120)
    private String studentName;

    @NotBlank(message = "Applying class is required")
    @Size(max = 60, message = "Class group cannot exceed 60 characters")
    @Column(name = "applying_for_class", length = 60)
    private String gradeApplying;

    @NotBlank(message = "Parent or guardian name is required")
    @Size(max = 120, message = "Parent name cannot exceed 120 characters")
    @Column(name = "parent_name", length = 120)
    private String parentName;

    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Enter a valid 10-digit Indian mobile number.")
    @Column(name = "phone_number", length = 10)
    private String mobileNumber;

    @Email(message = "Please provide a valid email address")
    @Size(max = 150)
    @Column(name = "email", length = 150)
    private String email;

    @Size(max = 1000, message = "Message cannot exceed 1000 characters")
    @Column(name = "previous_school_details", length = 1000)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private EnquiryStatus status = EnquiryStatus.NEW;

    @Column(name = "is_read")
    private boolean read = false;

    @Column(name = "archived")
    private boolean archived = false;

    @Column(name = "submitted_at", updatable = false)
    private LocalDateTime submittedAt = LocalDateTime.now();

    @Size(max = 16)
    @Column(name = "reference_code", length = 16, unique = true)
    private String referenceCode;

    public AdmissionEnquiry() {
    }

    @PrePersist
    void onCreate() {
        if (status == null) {
            status = EnquiryStatus.NEW;
        }
        if (submittedAt == null) {
            submittedAt = LocalDateTime.now();
        }
        if (referenceCode == null || referenceCode.isBlank()) {
            referenceCode = "ADM-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase(Locale.ROOT);
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getGradeApplying() {
        return gradeApplying;
    }

    public void setGradeApplying(String gradeApplying) {
        this.gradeApplying = gradeApplying;
    }

    public String getGradeApplyingFor() {
        return gradeApplying;
    }

    public void setGradeApplyingFor(String gradeApplyingFor) {
        this.gradeApplying = gradeApplyingFor;
    }

    public String getParentName() {
        return parentName;
    }

    public void setParentName(String parentName) {
        this.parentName = parentName;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }

    public String getContactNumber() {
        return mobileNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.mobileNumber = contactNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public EnquiryStatus getStatus() {
        return status;
    }

    public void setStatus(EnquiryStatus status) {
        this.status = status != null ? status : EnquiryStatus.NEW;
    }

    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }

    public boolean isUnread() {
        return !read;
    }

    public void setUnread(boolean unread) {
        this.read = !unread;
    }

    public boolean isArchived() {
        return archived;
    }

    public void setArchived(boolean archived) {
        this.archived = archived;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt != null ? submittedAt : LocalDateTime.now();
    }

    public LocalDateTime getCreatedAt() {
        return submittedAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.submittedAt = createdAt != null ? createdAt : LocalDateTime.now();
    }

    public String getReferenceCode() {
        return referenceCode;
    }

    public void setReferenceCode(String referenceCode) {
        this.referenceCode = referenceCode;
    }
}