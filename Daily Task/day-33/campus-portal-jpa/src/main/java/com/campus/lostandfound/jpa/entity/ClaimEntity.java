package com.campus.lostandfound.jpa.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "claim")
public class ClaimEntity {
    @Id
    @Column(name = "claim_id", length = 20)
    private String claimId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "found_id", nullable = false)
    private FoundItemEntity foundItem;

    @Column(name = "claimant_user_id", nullable = false, length = 20)
    private String claimantUserId;

    @Column(name = "quiz_answer", nullable = false, length = 255)
    private String quizAnswer;

    @Column(nullable = false, length = 30)
    private String status = "PENDING_VERIFICATION";

    @Column(name = "reviewed_by_officer_id", length = 20)
    private String reviewedByOfficerId;

    @Column(name = "submitted_at", nullable = false, updatable = false)
    private Instant submittedAt = Instant.now();

    @Version
    private Long version;

    protected ClaimEntity() {}

    public ClaimEntity(String claimId, FoundItemEntity foundItem, String claimantUserId, String quizAnswer) {
        this.claimId = claimId;
        this.foundItem = foundItem;
        this.claimantUserId = claimantUserId;
        this.quizAnswer = quizAnswer;
    }

    public String getClaimId() { return claimId; }
    public FoundItemEntity getFoundItem() { return foundItem; }
    public String getClaimantUserId() { return claimantUserId; }
    public String getQuizAnswer() { return quizAnswer; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getReviewedByOfficerId() { return reviewedByOfficerId; }
    public void setReviewedByOfficerId(String reviewedByOfficerId) { this.reviewedByOfficerId = reviewedByOfficerId; }
    public Long getVersion() { return version; }
}
