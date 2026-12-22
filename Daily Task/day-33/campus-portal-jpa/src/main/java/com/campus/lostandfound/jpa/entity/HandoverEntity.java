package com.campus.lostandfound.jpa.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "handover")
public class HandoverEntity {
    @Id
    @Column(name = "handover_id", length = 20)
    private String handoverId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "claim_id", nullable = false, unique = true)
    private ClaimEntity claim;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "found_id", nullable = false, unique = true)
    private FoundItemEntity foundItem;

    @Column(name = "officer_user_id", nullable = false, length = 20)
    private String officerUserId;

    @Column(name = "recipient_gov_id_no", nullable = false, length = 50)
    private String recipientGovIdNo;

    @Column(name = "handover_timestamp", nullable = false, updatable = false)
    private Instant handoverTimestamp = Instant.now();

    protected HandoverEntity() {}

    public HandoverEntity(String handoverId, ClaimEntity claim, FoundItemEntity foundItem,
                          String officerUserId, String recipientGovIdNo) {
        this.handoverId = handoverId;
        this.claim = claim;
        this.foundItem = foundItem;
        this.officerUserId = officerUserId;
        this.recipientGovIdNo = recipientGovIdNo;
    }

    public String getHandoverId() { return handoverId; }
    public ClaimEntity getClaim() { return claim; }
    public FoundItemEntity getFoundItem() { return foundItem; }
    public String getOfficerUserId() { return officerUserId; }
}
