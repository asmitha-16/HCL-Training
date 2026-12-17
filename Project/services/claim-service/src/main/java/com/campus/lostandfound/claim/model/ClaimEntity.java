package com.campus.lostandfound.claim.model;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "claim")
public class ClaimEntity {
    @Id
    @Column(name = "claim_id", length = 20)
    private String claimId;

    @Column(name = "found_id", nullable = false, length = 20)
    private String foundId;

    @Column(name = "lost_id", length = 20)
    private String lostId;

    @Column(name = "claimant_user_id", nullable = false, length = 20)
    private String claimantUserId;

    @Column(name = "quiz_answer_secret", nullable = false, columnDefinition = "TEXT")
    private String quizAnswerSecret;

    @Column(nullable = false, length = 30)
    private String status = "PENDING_VERIFICATION";

    @Column(name = "reviewed_by_officer_id", length = 20)
    private String reviewedByOfficerId;

    @Column(name = "review_remarks", length = 255)
    private String reviewRemarks;

    @Column(name = "submitted_at", nullable = false, updatable = false)
    private Instant submittedAt = Instant.now();

    @Version
    private Long version;

    protected ClaimEntity() {}

    public ClaimEntity(String claimId, String foundId, String lostId, String claimantUserId, String quizAnswerSecret) {
        this.claimId = claimId;
        this.foundId = foundId;
        this.lostId = lostId;
        this.claimantUserId = claimantUserId;
        this.quizAnswerSecret = quizAnswerSecret;
    }

    public String getClaimId() { return claimId; }
    public String getFoundId() { return foundId; }
    public String getLostId() { return lostId; }
    public String getClaimantUserId() { return claimantUserId; }
    public String getQuizAnswerSecret() { return quizAnswerSecret; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getReviewedByOfficerId() { return reviewedByOfficerId; }
    public void setReviewedByOfficerId(String reviewedByOfficerId) { this.reviewedByOfficerId = reviewedByOfficerId; }
    public String getReviewRemarks() { return reviewRemarks; }
    public void setReviewRemarks(String reviewRemarks) { this.reviewRemarks = reviewRemarks; }
    public Instant getSubmittedAt() { return submittedAt; }
}
