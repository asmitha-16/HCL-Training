package com.campus.lostandfound.item.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "category")
public class CategoryJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id")
    private Integer id;

    @Column(name = "category_code", nullable = false, unique = true, length = 40)
    private String categoryCode;

    @Column(name = "display_name", nullable = false, length = 80)
    private String displayName;

    @Column(name = "default_expiry_days", nullable = false)
    private int defaultExpiryDays = 60;

    protected CategoryJpaEntity() {}

    public Integer getId() { return id; }
    public String getCategoryCode() { return categoryCode; }
    public String getDisplayName() { return displayName; }
    public int getDefaultExpiryDays() { return defaultExpiryDays; }
}
