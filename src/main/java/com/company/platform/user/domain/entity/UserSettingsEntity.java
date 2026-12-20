package com.company.platform.user.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "user_settings")
public class UserSettingsEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "profile_id", nullable = false, unique = true)
    private UserProfileEntity profile;

    @Column(name = "theme", nullable = false, length = 32)
    private String theme = "SYSTEM";

    @Column(name = "language", nullable = false, length = 16)
    private String language = "en";

    @Column(name = "email_notifications_enabled", nullable = false)
    private boolean emailNotificationsEnabled = true;

    @Column(name = "push_notifications_enabled", nullable = false)
    private boolean pushNotificationsEnabled = true;

    @Column(name = "marketing_opt_in", nullable = false)
    private boolean marketingOptIn = false;

    @Column(name = "two_factor_enabled", nullable = false)
    private boolean twoFactorEnabled = false;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected UserSettingsEntity() {
    }

    public static UserSettingsEntity createDefault(UserProfileEntity profile, Instant now) {
        UserSettingsEntity settings = new UserSettingsEntity();
        settings.id = UUID.randomUUID();
        settings.profile = profile;
        settings.updatedAt = now;
        return settings;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public void update(String theme, String language, boolean emailNotificationsEnabled,
                       boolean pushNotificationsEnabled, boolean marketingOptIn, boolean twoFactorEnabled) {
        this.theme = theme;
        this.language = language;
        this.emailNotificationsEnabled = emailNotificationsEnabled;
        this.pushNotificationsEnabled = pushNotificationsEnabled;
        this.marketingOptIn = marketingOptIn;
        this.twoFactorEnabled = twoFactorEnabled;
    }

    public UUID getId() { return id; }
    public UserProfileEntity getProfile() { return profile; }
    public String getTheme() { return theme; }
    public String getLanguage() { return language; }
    public boolean isEmailNotificationsEnabled() { return emailNotificationsEnabled; }
    public boolean isPushNotificationsEnabled() { return pushNotificationsEnabled; }
    public boolean isMarketingOptIn() { return marketingOptIn; }
    public boolean isTwoFactorEnabled() { return twoFactorEnabled; }
    public Instant getUpdatedAt() { return updatedAt; }
}
