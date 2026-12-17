package com.campus.lostandfound.item.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "found_item")
public class FoundItemEntity {
    @Id
    @Column(name = "found_id", length = 20)
    private String foundId;

    @Column(name = "finder_user_id", nullable = false, length = 20)
    private String finderUserId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private CategoryEntity category;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "location_id", nullable = false)
    private LocationEntity location;

    @Column(nullable = false, length = 140)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "found_date", nullable = false)
    private LocalDate foundDate;

    @Column(name = "custody_locker_id", nullable = false, length = 30)
    private String custodyLockerId;

    @Column(name = "secret_verification_hint", nullable = false, length = 255)
    private String secretVerificationHint;

    @Column(name = "original_photo_url", length = 255)
    private String originalPhotoUrl;

    @Column(name = "masked_photo_url", length = 255)
    private String maskedPhotoUrl;

    @Column(nullable = false, length = 30)
    private String status = "IN_CUSTODY";

    @Column(name = "expiry_date", nullable = false)
    private LocalDate expiryDate;

    @Version
    private Long version;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected FoundItemEntity() {}

    public FoundItemEntity(String foundId, String finderUserId, CategoryEntity category, LocationEntity location,
                           String title, String description, LocalDate foundDate, String custodyLockerId,
                           String secretVerificationHint, String originalPhotoUrl, String maskedPhotoUrl) {
        this.foundId = foundId;
        this.finderUserId = finderUserId;
        this.category = category;
        this.location = location;
        this.title = title;
        this.description = description;
        this.foundDate = foundDate;
        this.expiryDate = foundDate.plusDays(60);
        this.custodyLockerId = custodyLockerId;
        this.secretVerificationHint = secretVerificationHint;
        this.originalPhotoUrl = originalPhotoUrl;
        this.maskedPhotoUrl = maskedPhotoUrl;
    }

    public String getFoundId() { return foundId; }
    public String getFinderUserId() { return finderUserId; }
    public CategoryEntity getCategory() { return category; }
    public LocationEntity getLocation() { return location; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getFoundDate() { return foundDate; }
    public String getCustodyLockerId() { return custodyLockerId; }
    public void setCustodyLockerId(String custodyLockerId) { this.custodyLockerId = custodyLockerId; }
    public String getOriginalPhotoUrl() { return originalPhotoUrl; }
    public String getMaskedPhotoUrl() { return maskedPhotoUrl; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public Instant getCreatedAt() { return createdAt; }
}
