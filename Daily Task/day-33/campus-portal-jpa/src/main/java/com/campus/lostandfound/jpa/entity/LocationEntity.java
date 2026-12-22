package com.campus.lostandfound.jpa.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "location")
public class LocationEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @Column(nullable = false, length = 100)
    private String buildingName;

    protected LocationEntity() {}

    public LocationEntity(String code, String buildingName) {
        this.code = code;
        this.buildingName = buildingName;
    }

    public Integer getId() { return id; }
    public String getCode() { return code; }
    public String getBuildingName() { return buildingName; }
}
