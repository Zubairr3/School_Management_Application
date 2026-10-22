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
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "school_events")
public class SchoolEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Event title is required")
    @Size(max = 160, message = "Event title cannot exceed 160 characters")
    @Column(name = "title", length = 160)
    private String title;

    @Size(max = 1000, message = "Description cannot exceed 1000 characters")
    @Column(name = "description", length = 1000)
    private String description;

    @NotNull(message = "Event start date is required")
    @Column(name = "event_date")
    private LocalDate eventDate = LocalDate.now();

    @Column(name = "end_date")
    private LocalDate endDate;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", length = 32)
    private SchoolEventType eventType = SchoolEventType.EVENT;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "target_audience", length = 40)
    private TargetAudience targetAudience = TargetAudience.ALL;

    @Size(max = 160)
    @Column(name = "location", length = 160)
    private String location = "Main Campus, Penukonda";

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public SchoolEvent() {
    }

    public SchoolEvent(
            String title,
            String description,
            LocalDate eventDate,
            LocalDate endDate,
            SchoolEventType eventType,
            TargetAudience targetAudience,
            String location) {
        this.title = title;
        this.description = description;
        this.eventDate = eventDate != null ? eventDate : LocalDate.now();
        this.endDate = endDate != null ? endDate : this.eventDate;
        this.eventType = eventType != null ? eventType : SchoolEventType.EVENT;
        this.targetAudience = targetAudience != null ? targetAudience : TargetAudience.ALL;
        this.location = (location != null && !location.isBlank()) ? location : "Main Campus, Penukonda";
        this.createdAt = LocalDateTime.now();
    }

    @PrePersist
    @PreUpdate
    void normalizeDates() {
        if (eventDate == null) {
            eventDate = LocalDate.now();
        }
        if (endDate == null || endDate.isBefore(eventDate)) {
            endDate = eventDate;
        }
        if (eventType == null) {
            eventType = SchoolEventType.EVENT;
        }
        if (targetAudience == null) {
            targetAudience = TargetAudience.ALL;
        }
        if (location == null || location.isBlank()) {
            location = "Main Campus, Penukonda";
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getEventDate() {
        return eventDate;
    }

    public void setEventDate(LocalDate eventDate) {
        this.eventDate = eventDate != null ? eventDate : LocalDate.now();
    }

    public LocalDate getEndDate() {
        return endDate != null ? endDate : eventDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public SchoolEventType getEventType() {
        return eventType;
    }

    public void setEventType(SchoolEventType eventType) {
        this.eventType = eventType != null ? eventType : SchoolEventType.EVENT;
    }

    public TargetAudience getTargetAudience() {
        return targetAudience;
    }

    public void setTargetAudience(TargetAudience targetAudience) {
        this.targetAudience = targetAudience != null ? targetAudience : TargetAudience.ALL;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = (location != null && !location.isBlank()) ? location : "Main Campus, Penukonda";
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
    }
}