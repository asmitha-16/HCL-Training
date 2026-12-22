package com.campus.lostandfound.item.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "lost_report")
public class LostReportJpaEntity {
    @Id
    @Column(name = "lost_id", length = 20)
    private String lostId;

    @Column(name = "reporter_user_id", nullable = false, length = 20)
    private String reporterUserId;

    @Column(name = "category_id", nullable = false)
    private Integer categoryId;

    @Column(name = "location_id", nullable = false)
    private Integer locationId;

    @Column(nullable = false, length = 140)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "lost_date", nullable = false)
    private LocalDate lostDate;

    @Column(length = 60)
    private String brand;

    @Column(length = 40)
    private String color;

    @Column(name = "estimated_value", nullable = false, precision = 12, scale = 2)
    private BigDecimal estimatedValue = BigDecimal.ZERO;

    @Column(nullable = false, length = 30)
    private String status = "REPORTED";

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected LostReportJpaEntity() {}

    public LostReportJpaEntity(String lostId, String reporterUserId, Integer categoryId, Integer locationId,
                               String title, String description, LocalDate lostDate, String brand,
                               String color, BigDecimal estimatedValue, String status) {
        this.lostId = lostId;
        this.reporterUserId = reporterUserId;
        this.categoryId = categoryId;
        this.locationId = locationId;
        this.title = title;
        this.description = description;
        this.lostDate = lostDate;
        this.brand = brand;
        this.color = color;
        this.estimatedValue = estimatedValue;
        this.status = status;
    }

    public String getLostId() { return lostId; }
    public String getReporterUserId() { return reporterUserId; }
    public Integer getCategoryId() { return categoryId; }
    public Integer getLocationId() { return locationId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public LocalDate getLostDate() { return lostDate; }
    public String getBrand() { return brand; }
    public String getColor() { return color; }
    public BigDecimal getEstimatedValue() { return estimatedValue; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
