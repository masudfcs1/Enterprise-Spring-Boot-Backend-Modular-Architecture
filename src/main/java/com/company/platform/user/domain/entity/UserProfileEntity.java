package com.company.platform.user.domain.entity;

import com.company.platform.user.domain.model.ProfileStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "user_profiles")
public class UserProfileEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "user_id", nullable = false, unique = true, updatable = false)
    private UUID userId;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(name = "display_name", nullable = false, length = 150)
    private String displayName;

    @Column(name = "bio", length = 1000)
    private String bio;

    @Column(name = "avatar_url", length = 500)
    private String avatarUrl;

    @Column(name = "phone_number", length = 32)
    private String phoneNumber;

    @Column(name = "job_title", length = 120)
    private String jobTitle;

    @Column(name = "department", length = 120)
    private String department;

    @Column(name = "timezone", nullable = false, length = 64)
    private String timezone = "UTC";

    @Column(name = "locale", nullable = false, length = 16)
    private String locale = "en-US";

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "status", nullable = false, columnDefinition = "profile_status")
    private ProfileStatus status = ProfileStatus.ACTIVE;

    @Version
    @Column(name = "version", nullable = false)
    private Long version = 0L;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @OneToOne(mappedBy = "profile", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private UserSettingsEntity settings;

    protected UserProfileEntity() {
    }

    public static UserProfileEntity create(UUID userId, String firstName, String lastName, Instant now) {
        UserProfileEntity profile = new UserProfileEntity();
        profile.id = UUID.randomUUID();
        profile.userId = userId;
        profile.firstName = firstName.trim();
        profile.lastName = lastName.trim();
        profile.displayName = (profile.firstName + " " + profile.lastName).trim();
        profile.timezone = "UTC";
        profile.locale = "en-US";
        profile.status = ProfileStatus.ACTIVE;
        profile.version = 0L;
        profile.createdAt = now;
        profile.updatedAt = now;
        profile.settings = UserSettingsEntity.createDefault(profile, now);
        return profile;
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        if (this.id == null) {
            this.id = UUID.randomUUID();
        }
        if (this.createdAt == null) {
            this.createdAt = now;
        }
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public void updateProfile(String firstName, String lastName, String displayName, String bio,
                              String avatarUrl, String phoneNumber, String jobTitle, String department,
                              String timezone, String locale) {
        this.firstName = firstName.trim();
        this.lastName = lastName.trim();
        this.displayName = (displayName != null && !displayName.isBlank())
                ? displayName.trim()
                : (this.firstName + " " + this.lastName).trim();
        this.bio = bio;
        this.avatarUrl = avatarUrl;
        this.phoneNumber = phoneNumber;
        this.jobTitle = jobTitle;
        this.department = department;
        if (timezone != null && !timezone.isBlank()) {
            this.timezone = timezone.trim();
        }
        if (locale != null && !locale.isBlank()) {
            this.locale = locale.trim();
        }
    }

    public void archive() {
        this.status = ProfileStatus.ARCHIVED;
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getDisplayName() { return displayName; }
    public String getBio() { return bio; }
    public String getAvatarUrl() { return avatarUrl; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getJobTitle() { return jobTitle; }
    public String getDepartment() { return department; }
    public String getTimezone() { return timezone; }
    public String getLocale() { return locale; }
    public ProfileStatus getStatus() { return status; }
    public Long getVersion() { return version; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public UserSettingsEntity getSettings() { return settings; }
}
