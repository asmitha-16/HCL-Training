package com.campus.lostandfound.item.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "lost_report")
public class LostReportEntity {
    @Id
    @Column(name = "lost_id", length = 20)
    private String lostId;

    @Column(name = "reporter_user_id", nullable = false, length = 20)
    private String reporterUserId;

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

    @Column(name = "lost_date", nullable = false)
    private LocalDate lostDate;

    @Column(name = "estimated_value", nullable = false, precision = 12, scale = 2)
    private BigDecimal estimatedValue = BigDecimal.ZERO;

    @Column(nullable = false, length = 30)
    private String status = "REPORTED";

    @Version
    private Long version;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected LostReportEntity() {}

    public LostReportEntity(String lostId, String reporterUserId, CategoryEntity category, LocationEntity location,
                            String title, String description, LocalDate lostDate, BigDecimal estimatedValue) {
        this.lostId = lostId;
        this.reporterUserId = reporterUserId;
        this.category = category;
        this.location = location;
        this.title = title;
        this.description = description;
        this.lostDate = lostDate;
        this.estimatedValue = estimatedValue;
    }

    public String getLostId() { return lostId; }
    public String getReporterUserId() { return reporterUserId; }
    public CategoryEntity getCategory() { return category; }
    public LocationEntity getLocation() { return location; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getLostDate() { return lostDate; }
    public BigDecimal getEstimatedValue() { return estimatedValue; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
}
