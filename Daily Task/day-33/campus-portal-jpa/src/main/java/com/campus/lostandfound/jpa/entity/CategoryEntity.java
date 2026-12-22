package com.campus.lostandfound.jpa.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "category")
public class CategoryEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 40)
    private String code;

    @Column(nullable = false, length = 80)
    private String displayName;

    protected CategoryEntity() {}

    public CategoryEntity(String code, String displayName) {
        this.code = code;
        this.displayName = displayName;
    }

    public Integer getId() { return id; }
    public String getCode() { return code; }
    public String getDisplayName() { return displayName; }
}
