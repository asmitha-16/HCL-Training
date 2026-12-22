package com.campus.lostandfound.jpa.entity;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "found_item")
public class FoundItemEntity {
    @Id
    @Column(name = "found_id", length = 20)
    private String foundId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private CategoryEntity category;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "location_id", nullable = false)
    private LocationEntity location;

    @Column(nullable = false, length = 140)
    private String title;

    @Column(name = "found_date", nullable = false)
    private LocalDate foundDate;

    @Column(name = "expiry_date", nullable = false)
    private LocalDate expiryDate;

    @Column(name = "custody_locker_id", nullable = false, length = 30)
    private String custodyLockerId;

    @Column(nullable = false, length = 30)
    private String status = "IN_CUSTODY";

    @Version
    private Long version;

    protected FoundItemEntity() {}

    public FoundItemEntity(String foundId, CategoryEntity category, LocationEntity location,
                           String title, LocalDate foundDate, String custodyLockerId) {
        this.foundId = foundId;
        this.category = category;
        this.location = location;
        this.title = title;
        this.foundDate = foundDate;
        this.expiryDate = foundDate.plusDays(60);
        this.custodyLockerId = custodyLockerId;
    }

    public String getFoundId() { return foundId; }
    public CategoryEntity getCategory() { return category; }
    public LocationEntity getLocation() { return location; }
    public String getTitle() { return title; }
    public LocalDate getFoundDate() { return foundDate; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public String getCustodyLockerId() { return custodyLockerId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Long getVersion() { return version; }
}
