package com.campus.lostandfound.api.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public class LostReportEntity {
    private final String id;
    private final String reporterUserId;
    private String categoryCode;
    private String locationCode;
    private String title;
    private String description;
    private LocalDate lostDate;
    private String brand;
    private String color;
    private BigDecimal estimatedValue;
    private String status;
    private final Instant createdAt;

    public LostReportEntity(String id, String reporterUserId, String categoryCode, String locationCode,
                            String title, String description, LocalDate lostDate, String brand,
                            String color, BigDecimal estimatedValue, String status, Instant createdAt) {
        this.id = id;
        this.reporterUserId = reporterUserId;
        this.categoryCode = categoryCode;
        this.locationCode = locationCode;
        this.title = title;
        this.description = description;
        this.lostDate = lostDate;
        this.brand = brand;
        this.color = color;
        this.estimatedValue = estimatedValue;
        this.status = status;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public String getReporterUserId() { return reporterUserId; }
    public String getCategoryCode() { return categoryCode; }
    public void setCategoryCode(String categoryCode) { this.categoryCode = categoryCode; }
    public String getLocationCode() { return locationCode; }
    public void setLocationCode(String locationCode) { this.locationCode = locationCode; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getLostDate() { return lostDate; }
    public void setLostDate(LocalDate lostDate) { this.lostDate = lostDate; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public BigDecimal getEstimatedValue() { return estimatedValue; }
    public void setEstimatedValue(BigDecimal estimatedValue) { this.estimatedValue = estimatedValue; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
}
