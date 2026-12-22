package com.campus.lostandfound.claim.model;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "handover")
public class HandoverEntity {
    @Id
    @Column(name = "handover_id", length = 24)
    private String handoverId;

    @Column(name = "claim_id", nullable = false, unique = true, length = 24)
    private String claimId;

    @Column(name = "found_id", nullable = false, unique = true, length = 24)
    private String foundId;

    @Column(name = "officer_user_id", nullable = false, length = 24)
    private String officerUserId;

    @Column(name = "recipient_gov_id_no", nullable = false, length = 50)
    private String recipientGovIdNo;

    @Column(name = "locker_released", nullable = false, length = 30)
    private String lockerReleased;

    @Column(name = "handover_timestamp", nullable = false, updatable = false)
    private Instant handoverTimestamp = Instant.now();

    protected HandoverEntity() {}

    public HandoverEntity(String handoverId, String claimId, String foundId,
                          String officerUserId, String recipientGovIdNo, String lockerReleased) {
        this.handoverId = handoverId;
        this.claimId = claimId;
        this.foundId = foundId;
        this.officerUserId = officerUserId;
        this.recipientGovIdNo = recipientGovIdNo;
        this.lockerReleased = lockerReleased;
    }

    public String getHandoverId() { return handoverId; }
    public String getClaimId() { return claimId; }
    public String getFoundId() { return foundId; }
    public String getOfficerUserId() { return officerUserId; }
    public String getLockerReleased() { return lockerReleased; }
    public Instant getHandoverTimestamp() { return handoverTimestamp; }
}
