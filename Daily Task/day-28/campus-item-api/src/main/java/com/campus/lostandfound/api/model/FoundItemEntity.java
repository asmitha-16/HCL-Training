package com.campus.lostandfound.api.model;

import java.time.Instant;
import java.time.LocalDate;

public class FoundItemEntity {
    private final String id;
    private String finderUserId;
    private String categoryCode;
    private String locationCode;
    private String title;
    private String description;
    private LocalDate foundDate;
    private LocalDate expiryDate;
    private String custodyLockerId;
    private String secretVerificationHint;
    private String originalPhotoUrl;
    private String maskedPhotoUrl;
    private String status;
    private final Instant createdAt;

    public FoundItemEntity(String id, String finderUserId, String categoryCode, String locationCode,
                           String title, String description, LocalDate foundDate, LocalDate expiryDate,
                           String custodyLockerId, String secretVerificationHint,
                           String originalPhotoUrl, String maskedPhotoUrl, String status, Instant createdAt) {
        this.id = id;
        this.finderUserId = finderUserId;
        this.categoryCode = categoryCode;
        this.locationCode = locationCode;
        this.title = title;
        this.description = description;
        this.foundDate = foundDate;
        this.expiryDate = expiryDate;
        this.custodyLockerId = custodyLockerId;
        this.secretVerificationHint = secretVerificationHint;
        this.originalPhotoUrl = originalPhotoUrl;
        this.maskedPhotoUrl = maskedPhotoUrl;
        this.status = status;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public String getFinderUserId() { return finderUserId; }
    public String getCategoryCode() { return categoryCode; }
    public String getLocationCode() { return locationCode; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public LocalDate getFoundDate() { return foundDate; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public String getCustodyLockerId() { return custodyLockerId; }
    public String getSecretVerificationHint() { return secretVerificationHint; }
    public String getOriginalPhotoUrl() { return originalPhotoUrl; }
    public String getMaskedPhotoUrl() { return maskedPhotoUrl; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }

    public void setCategoryCode(String categoryCode) { this.categoryCode = categoryCode; }
    public void setLocationCode(String locationCode) { this.locationCode = locationCode; }
    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setFoundDate(LocalDate foundDate) { this.foundDate = foundDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }
    public void setCustodyLockerId(String custodyLockerId) { this.custodyLockerId = custodyLockerId; }
    public void setStatus(String status) { this.status = status; }
}
