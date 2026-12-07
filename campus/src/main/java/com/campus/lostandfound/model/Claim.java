package com.campus.lostandfound.model;

import com.campus.lostandfound.exception.BusinessRuleViolationException;
import com.campus.lostandfound.model.base.BaseEntity;
import com.campus.lostandfound.model.status.ItemStatus;

import java.time.LocalDate;

/**
 * Main Entity 3: Represents an ownership claim submitted by a claimant for a found item.
 */
public class Claim extends BaseEntity {

    private String foundItemId;
    private String claimantUsername;
    private String quizAnswerSecret; // The claimant's answer to the verification question
    private String proofDescription;
    private ItemStatus sealedStatus;
    private LocalDate claimDate;
    private String reviewedBy;
    private String reviewRemarks;
    private LocalDate reviewedDate;

    public Claim() {
        super();
        this.sealedStatus = new ItemStatus.ClaimPending("PENDING");
        this.claimDate = LocalDate.now();
    }

    public Claim(String id, String foundItemId, String claimantUsername,
                 String quizAnswerSecret, String proofDescription) {
        super(id);
        validate(foundItemId, claimantUsername, quizAnswerSecret);
        this.foundItemId = foundItemId.strip();
        this.claimantUsername = claimantUsername.strip();
        this.quizAnswerSecret = quizAnswerSecret.strip();
        this.proofDescription = proofDescription == null ? null : proofDescription.strip();
        this.sealedStatus = new ItemStatus.ClaimPending(id);
        this.claimDate = LocalDate.now();
    }

    public static void validate(String foundItemId, String claimantUsername, String quizAnswerSecret) {
        if (foundItemId == null || foundItemId.isBlank()) {
            throw new BusinessRuleViolationException("BR-02-VAL", "Target Found Item ID is required.");
        }
        if (claimantUsername == null || claimantUsername.isBlank()) {
            throw new BusinessRuleViolationException("BR-02-VAL", "Claimant username is required.");
        }
        if (quizAnswerSecret == null || quizAnswerSecret.isBlank()) {
            throw new BusinessRuleViolationException("BR-02-VAL",
                    "Verification challenge answer is required for ownership authentication.");
        }
    }

    public String getFoundItemId() {
        return foundItemId;
    }

    public void setFoundItemId(String foundItemId) {
        this.foundItemId = foundItemId;
    }

    public String getClaimantUsername() {
        return claimantUsername;
    }

    public void setClaimantUsername(String claimantUsername) {
        this.claimantUsername = claimantUsername;
    }

    public String getQuizAnswerSecret() {
        return quizAnswerSecret;
    }

    public void setQuizAnswerSecret(String quizAnswerSecret) {
        this.quizAnswerSecret = quizAnswerSecret;
    }

    public String getProofDescription() {
        return proofDescription;
    }

    public void setProofDescription(String proofDescription) {
        this.proofDescription = proofDescription;
    }

    public String getStatus() {
        return sealedStatus.code();
    }

    public void setStatus(String status) {
        this.sealedStatus = ItemStatus.fromCode(status);
    }

    public ItemStatus getSealedStatus() {
        return sealedStatus;
    }

    public void setSealedStatus(ItemStatus sealedStatus) {
        this.sealedStatus = sealedStatus != null ? sealedStatus : new ItemStatus.ClaimPending(getId());
    }

    public LocalDate getClaimDate() {
        return claimDate;
    }

    public void setClaimDate(LocalDate claimDate) {
        this.claimDate = claimDate;
    }

    public String getReviewedBy() {
        return reviewedBy;
    }

    public void setReviewedBy(String reviewedBy) {
        this.reviewedBy = reviewedBy;
    }

    public String getReviewRemarks() {
        return reviewRemarks;
    }

    public void setReviewRemarks(String reviewRemarks) {
        this.reviewRemarks = reviewRemarks;
    }

    public LocalDate getReviewedDate() {
        return reviewedDate;
    }

    public void setReviewedDate(LocalDate reviewedDate) {
        this.reviewedDate = reviewedDate;
    }

    @Override
    public String toString() {
        return String.format("[%s] Claim on Item: %s by %s | Date: %s | Status: %s",
                getId(), foundItemId, claimantUsername, claimDate, getStatus());
    }
}
