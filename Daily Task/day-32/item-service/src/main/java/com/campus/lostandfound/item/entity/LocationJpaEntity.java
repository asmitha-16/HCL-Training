package com.campus.lostandfound.item.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "location")
public class LocationJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "location_id")
    private Integer id;

    @Column(name = "location_code", nullable = false, unique = true, length = 30)
    private String locationCode;

    @Column(name = "building_name", nullable = false, length = 100)
    private String buildingName;

    @Column(name = "floor_or_zone", nullable = false, length = 80)
    private String floorOrZone;

    @Column(name = "custody_desk_ref", nullable = false, length = 60)
    private String custodyDeskRef;

    protected LocationJpaEntity() {}

    public Integer getId() { return id; }
    public String getLocationCode() { return locationCode; }
    public String getBuildingName() { return buildingName; }
    public String getFloorOrZone() { return floorOrZone; }
    public String getCustodyDeskRef() { return custodyDeskRef; }
}
