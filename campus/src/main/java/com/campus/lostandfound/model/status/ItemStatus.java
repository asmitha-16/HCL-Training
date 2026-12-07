package com.campus.lostandfound.model.status;

import com.campus.lostandfound.constant.Constants;

/**
 * Sealed hierarchy + LifecyclePhase enum modeling Campus Lost & Found item/claim statuses
 * with Java switch expressions (Day 17: Java 9-21 Features).
 */
public sealed interface ItemStatus permits
        ItemStatus.Reported,
        ItemStatus.InCustody,
        ItemStatus.Matched,
        ItemStatus.ClaimPending,
        ItemStatus.ClaimApproved,
        ItemStatus.ClaimRejected,
        ItemStatus.HandedOver,
        ItemStatus.BatchedForDonation {

    enum LifecyclePhase {
        REPORTED,
        IN_CUSTODY,
        MATCHED,
        CLAIM_PENDING,
        CLAIM_APPROVED,
        CLAIM_REJECTED,
        HANDED_OVER,
        BATCHED_FOR_DONATION
    }

    LifecyclePhase phase();

    default String code() {
        return switch (phase()) {
            case REPORTED -> Constants.STATUS_REPORTED;
            case IN_CUSTODY -> Constants.STATUS_IN_CUSTODY;
            case MATCHED -> Constants.STATUS_MATCHED;
            case CLAIM_PENDING -> Constants.STATUS_CLAIM_PENDING;
            case CLAIM_APPROVED -> Constants.STATUS_CLAIM_APPROVED;
            case CLAIM_REJECTED -> Constants.STATUS_CLAIM_REJECTED;
            case HANDED_OVER -> Constants.STATUS_HANDED_OVER;
            case BATCHED_FOR_DONATION -> Constants.STATUS_BATCHED_FOR_DONATION;
        };
    }

    default String displayLabel() {
        return switch (phase()) {
            case REPORTED -> "Reported (Open)";
            case IN_CUSTODY -> "In Security Custody";
            case MATCHED -> "Match Suggested";
            case CLAIM_PENDING -> "Claim Pending Verification";
            case CLAIM_APPROVED -> "Claim Approved (Locked)";
            case CLAIM_REJECTED -> "Claim Rejected";
            case HANDED_OVER -> "Handed Over (Resolved)";
            case BATCHED_FOR_DONATION -> "Batched for Donation (60+ Days)";
        };
    }

    default boolean isLockedForClaims() {
        return switch (phase()) {
            case CLAIM_APPROVED, HANDED_OVER, BATCHED_FOR_DONATION -> true;
            case REPORTED, IN_CUSTODY, MATCHED, CLAIM_PENDING, CLAIM_REJECTED -> false;
        };
    }

    default String nextStepHint() {
        return switch (phase()) {
            case REPORTED -> "Run matching sweep against security custody inventory.";
            case IN_CUSTODY -> "Awaiting claimant submission or 60-day expiry check.";
            case MATCHED -> "Notify reporter and invite ownership verification claim.";
            case CLAIM_PENDING -> "Security officer must verify anti-fraud quiz answer.";
            case CLAIM_APPROVED -> "Proceed to physical handover with valid photo ID.";
            case CLAIM_REJECTED -> "Item remains open for valid owner claim.";
            case HANDED_OVER -> "Case closed; custody released to verified owner.";
            case BATCHED_FOR_DONATION -> "Transfer item to campus charity donation batch.";
        };
    }

    static ItemStatus fromCode(String rawCode) {
        if (rawCode == null || rawCode.isBlank()) {
            return new Reported("UNSPECIFIED");
        }
        String normalized = rawCode.strip().toUpperCase();
        return switch (normalized) {
            case Constants.STATUS_REPORTED -> new Reported("REPORTED");
            case Constants.STATUS_IN_CUSTODY -> new InCustody("LOCKER-UNASSIGNED");
            case Constants.STATUS_MATCHED -> new Matched(0.0);
            case Constants.STATUS_CLAIM_PENDING -> new ClaimPending("PENDING");
            case Constants.STATUS_CLAIM_APPROVED -> new ClaimApproved("APPROVED");
            case Constants.STATUS_CLAIM_REJECTED -> new ClaimRejected("Verification failed");
            case Constants.STATUS_HANDED_OVER -> new HandedOver("RELEASED");
            case Constants.STATUS_BATCHED_FOR_DONATION -> new BatchedForDonation("DONATION-BATCH");
            default -> throw new IllegalArgumentException("Unsupported ItemStatus code: " + rawCode);
        };
    }

    record Reported(String notes) implements ItemStatus {
        @Override public LifecyclePhase phase() { return LifecyclePhase.REPORTED; }
    }

    record InCustody(String lockerId) implements ItemStatus {
        @Override public LifecyclePhase phase() { return LifecyclePhase.IN_CUSTODY; }
    }

    record Matched(double bestScore) implements ItemStatus {
        @Override public LifecyclePhase phase() { return LifecyclePhase.MATCHED; }
    }

    record ClaimPending(String claimRef) implements ItemStatus {
        @Override public LifecyclePhase phase() { return LifecyclePhase.CLAIM_PENDING; }
    }

    record ClaimApproved(String approvedClaimId) implements ItemStatus {
        @Override public LifecyclePhase phase() { return LifecyclePhase.CLAIM_APPROVED; }
    }

    record ClaimRejected(String reason) implements ItemStatus {
        @Override public LifecyclePhase phase() { return LifecyclePhase.CLAIM_REJECTED; }
    }

    record HandedOver(String recipientInfo) implements ItemStatus {
        @Override public LifecyclePhase phase() { return LifecyclePhase.HANDED_OVER; }
    }

    record BatchedForDonation(String batchId) implements ItemStatus {
        @Override public LifecyclePhase phase() { return LifecyclePhase.BATCHED_FOR_DONATION; }
    }
}
