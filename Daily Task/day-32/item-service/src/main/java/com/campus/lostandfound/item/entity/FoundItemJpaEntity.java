package com.campus.lostandfound.item.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "found_item")
public class FoundItemJpaEntity {
    @Id
    @Column(name = "found_id", length = 20)
    private String foundId;

    @Column(name = "finder_user_id", nullable = false, length = 20)
    private String finderUserId;

    @Column(name = "category_id", nullable = false)
    private Integer categoryId;

    @Column(name = "location_id", nullable = false)
    private Integer locationId;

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

    @Column(name = "masked_photo_url", length = 255)
    private String maskedPhotoUrl;

    @Column(nullable = false, length = 30)
    private String status = "IN_CUSTODY";

    @Column(name = "expiry_date", nullable = false)
    private LocalDate expiryDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected FoundItemJpaEntity() {}

    public FoundItemJpaEntity(String foundId, String finderUserId, Integer categoryId, Integer locationId,
                              String title, String description, LocalDate foundDate, String custodyLockerId,
                              String secretVerificationHint, String maskedPhotoUrl, String status) {
        this.foundId = foundId;
        this.finderUserId = finderUserId;
        this.categoryId = categoryId;
        this.locationId = locationId;
        this.title = title;
        this.description = description;
        this.foundDate = foundDate;
        this.custodyLockerId = custodyLockerId;
        this.secretVerificationHint = secretVerificationHint;
        this.maskedPhotoUrl = maskedPhotoUrl;
        this.status = status;
        this.expiryDate = foundDate.plusDays(60);
    }

    public String getFoundId() { return foundId; }
    public String getFinderUserId() { return finderUserId; }
    public Integer getCategoryId() { return categoryId; }
    public Integer getLocationId() { return locationId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public LocalDate getFoundDate() { return foundDate; }
    public String getCustodyLockerId() { return custodyLockerId; }
    public String getMaskedPhotoUrl() { return maskedPhotoUrl; }
    public String getStatus() { return status; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public Instant getCreatedAt() { return createdAt; }
}
