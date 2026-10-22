package in.brillianceschool.portal.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Locale;

@Entity
@Table(name = "announcements")
public class Announcement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Notice title is required")
    @Size(max = 200, message = "Title cannot exceed 200 characters")
    @Column(name = "title", length = 200)
    private String title;

    @NotBlank(message = "Notice content is required")
    @Size(max = 2000, message = "Notice content cannot exceed 2000 characters")
    @Column(name = "description", length = 2000)
    private String content;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "category", length = 40)
    private AnnouncementCategory category = AnnouncementCategory.CIRCULAR;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "target_audience", length = 40)
    private TargetAudience targetAudience = TargetAudience.ALL;

    @NotNull
    @Column(name = "published_date")
    private LocalDate publishedDate = LocalDate.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Column(name = "attachment_url", length = 512)
    private String attachmentUrl;

    @Column(name = "attachment_type", length = 32)
    private String attachmentType;

    @Column(name = "original_filename", length = 255)
    private String originalFilename;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    public Announcement() {
    }

    @PrePersist
    void onCreate() {
        if (category == null) {
            category = AnnouncementCategory.CIRCULAR;
        }
        if (targetAudience == null) {
            targetAudience = TargetAudience.ALL;
        }
        if (publishedDate == null) {
            publishedDate = LocalDate.now();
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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getDescription() {
        return content;
    }

    public void setDescription(String description) {
        this.content = description;
    }

    public AnnouncementCategory getCategory() {
        return category;
    }

    public void setCategory(AnnouncementCategory category) {
        this.category = category != null ? category : AnnouncementCategory.CIRCULAR;
    }

    public TargetAudience getTargetAudience() {
        return targetAudience;
    }

    public void setTargetAudience(TargetAudience targetAudience) {
        this.targetAudience = targetAudience != null ? targetAudience : TargetAudience.ALL;
    }

    public LocalDate getPublishedDate() {
        return publishedDate;
    }

    public void setPublishedDate(LocalDate publishedDate) {
        this.publishedDate = publishedDate != null ? publishedDate : LocalDate.now();
    }

    public LocalDate getPublishDate() {
        return publishedDate;
    }

    public void setPublishDate(LocalDate publishDate) {
        this.publishedDate = publishDate != null ? publishDate : LocalDate.now();
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }

    public String getAttachmentUrl() {
        return attachmentUrl;
    }

    public void setAttachmentUrl(String attachmentUrl) {
        this.attachmentUrl = attachmentUrl;
    }

    public String getAttachmentType() {
        return attachmentType;
    }

    public void setAttachmentType(String attachmentType) {
        this.attachmentType = attachmentType;
    }

    public String getOriginalFilename() {
        return originalFilename;
    }

    public void setOriginalFilename(String originalFilename) {
        this.originalFilename = originalFilename;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
    }

    @Transient
    public boolean hasAttachment() {
        return attachmentUrl != null && !attachmentUrl.isBlank();
    }

    @Transient
    public boolean isPdfAttachment() {
        return hasAttachment() && ("PDF".equalsIgnoreCase(attachmentType)
                || attachmentUrl.toLowerCase(Locale.ROOT).endsWith(".pdf"));
    }

    @Transient
    public boolean isImageAttachment() {
        return hasAttachment() && !isPdfAttachment();
    }
}