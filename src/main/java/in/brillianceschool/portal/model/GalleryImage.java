package in.brillianceschool.portal.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.Locale;

@Entity
@Table(name = "gallery_items")
public class GalleryImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Title or caption is required")
    @Column(name = "title", length = 200)
    private String title;

    @NotBlank(message = "Caption is required")
    @Column(name = "caption", length = 500)
    private String caption;

    @NotBlank(message = "Media URL is required")
    @Column(name = "image_url", length = 512)
    private String imageUrl;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "category", length = 40)
    private GalleryCategory category = GalleryCategory.CAMPUS;

    @Column(name = "original_filename", length = 255)
    private String originalFilename;

    @Column(name = "published")
    private boolean published = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    public GalleryImage() {
    }

    @PrePersist
    @PreUpdate
    void syncFields() {
        if ((title == null || title.isBlank()) && caption != null && !caption.isBlank()) {
            title = caption.length() > 200 ? caption.substring(0, 200) : caption;
        }
        if ((caption == null || caption.isBlank()) && title != null && !title.isBlank()) {
            caption = title;
        }
        if (category == null) {
            category = GalleryCategory.CAMPUS;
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
        return (title != null && !title.isBlank()) ? title : caption;
    }

    public void setTitle(String title) {
        this.title = title;
        if (this.caption == null || this.caption.isBlank()) {
            this.caption = title;
        }
    }

    public String getCaption() {
        return (caption != null && !caption.isBlank()) ? caption : title;
    }

    public void setCaption(String caption) {
        this.caption = caption;
        if (this.title == null || this.title.isBlank()) {
            this.title = caption != null && caption.length() > 200 ? caption.substring(0, 200) : caption;
        }
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public GalleryCategory getCategory() {
        return category;
    }

    public void setCategory(GalleryCategory category) {
        this.category = category != null ? category : GalleryCategory.CAMPUS;
    }

    public String getOriginalFilename() {
        return originalFilename;
    }

    public void setOriginalFilename(String originalFilename) {
        this.originalFilename = originalFilename;
    }

    public boolean isPublished() {
        return published;
    }

    public void setPublished(boolean published) {
        this.published = published;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
    }

    @Transient
    public boolean isPdf() {
        return imageUrl != null && imageUrl.toLowerCase(Locale.ROOT).endsWith(".pdf");
    }

    @Transient
    public boolean isImage() {
        return imageUrl != null && !isPdf();
    }
}