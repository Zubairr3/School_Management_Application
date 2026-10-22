package in.brillianceschool.portal.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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

@Entity
@Table(name = "contact_messages")
public class ContactMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Sender name is required")
    @Size(max = 120, message = "Sender name cannot exceed 120 characters")
    @Column(name = "sender_name", length = 120)
    private String senderName;

    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Enter a valid 10-digit Indian mobile number.")
    @Column(name = "sender_phone", length = 10)
    private String senderPhone;

    @Email(message = "Please provide a valid email address")
    @Size(max = 150)
    @Column(name = "email", length = 150)
    private String email;

    @NotBlank(message = "Subject is required")
    @Size(max = 160, message = "Subject cannot exceed 160 characters")
    @Column(name = "subject", length = 160)
    private String subject = "General Website Inquiry";

    @NotBlank(message = "Message content is required")
    @Size(max = 2000, message = "Message cannot exceed 2000 characters")
    @Column(name = "message_text", length = 2000)
    private String message;

    @Column(name = "is_read")
    private boolean read = false;

    @Column(name = "archived")
    private boolean archived = false;

    @Column(name = "submitted_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public ContactMessage() {
    }

    @PrePersist
    void onCreate() {
        if (subject == null || subject.isBlank()) {
            subject = "General Website Inquiry";
        }
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public String getName() {
        return senderName;
    }

    public void setName(String name) {
        this.senderName = name;
    }

    public String getSenderPhone() {
        return senderPhone;
    }

    public void setSenderPhone(String senderPhone) {
        this.senderPhone = senderPhone;
    }

    public String getPhone() {
        return senderPhone;
    }

    public void setPhone(String phone) {
        this.senderPhone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = (subject != null && !subject.isBlank()) ? subject.trim() : "General Website Inquiry";
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
    }

    public LocalDateTime getSubmittedAt() {
        return createdAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.createdAt = submittedAt != null ? submittedAt : LocalDateTime.now();
    }
}