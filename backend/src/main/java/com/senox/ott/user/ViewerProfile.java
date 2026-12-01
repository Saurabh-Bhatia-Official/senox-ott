package com.senox.ott.user;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "viewer_profiles")
public class ViewerProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "profile_name", nullable = false)
    private String profileName;

    @Column(name = "avatar_url")
    private String avatarUrl;

    @Column(name = "kids_profile", nullable = false)
    private boolean kidsProfile = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "age_limit", nullable = false)
    private AgeRating ageLimit = AgeRating.A;

    @Column(name = "parental_pin_hash")
    private String parentalPinHash;

    @Column(name = "default_profile", nullable = false)
    private boolean defaultProfile = false;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getProfileName() { return profileName; }
    public void setProfileName(String profileName) { this.profileName = profileName; }
    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }
    public boolean isKidsProfile() { return kidsProfile; }
    public void setKidsProfile(boolean kidsProfile) { this.kidsProfile = kidsProfile; }
    public AgeRating getAgeLimit() { return ageLimit; }
    public void setAgeLimit(AgeRating ageLimit) { this.ageLimit = ageLimit; }
    public String getParentalPinHash() { return parentalPinHash; }
    public void setParentalPinHash(String parentalPinHash) { this.parentalPinHash = parentalPinHash; }
    public boolean isDefaultProfile() { return defaultProfile; }
    public void setDefaultProfile(boolean defaultProfile) { this.defaultProfile = defaultProfile; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
