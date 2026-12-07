package com.campus.lostandfound.common.status;

import java.time.Instant;

/**
 * Sealed claim lifecycle status model with switch expressions (Day 17).
 */
public sealed interface ClaimStatus permits
        ClaimStatus.PendingVerification,
        ClaimStatus.UnderReview,
        ClaimStatus.Approved,
        ClaimStatus.Rejected,
        ClaimStatus.HandedOver {

    enum ClaimPhase {
        PENDING_VERIFICATION,
        UNDER_REVIEW,
        APPROVED,
        REJECTED,
        HANDED_OVER
    }

    ClaimPhase phase();
    Instant updatedAt();

    default String code() {
        return switch (phase()) {
            case PENDING_VERIFICATION -> "PENDING_VERIFICATION";
            case UNDER_REVIEW -> "UNDER_REVIEW";
            case APPROVED -> "APPROVED";
            case REJECTED -> "REJECTED";
            case HANDED_OVER -> "HANDED_OVER";
        };
    }

    default String displayName() {
        return switch (phase()) {
            case PENDING_VERIFICATION -> "Pending Verification";
            case UNDER_REVIEW -> "Under Security Review";
            case APPROVED -> "Approved (Ready for Handover)";
            case REJECTED -> "Rejected";
            case HANDED_OVER -> "Handed Over (Closed)";
        };
    }

    default boolean isTerminal() {
        return switch (phase()) {
            case REJECTED, HANDED_OVER -> true;
            case PENDING_VERIFICATION, UNDER_REVIEW, APPROVED -> false;
        };
    }

    default boolean canTransitionTo(ClaimPhase target) {
        return switch (phase()) {
            case PENDING_VERIFICATION -> target == ClaimPhase.UNDER_REVIEW
                    || target == ClaimPhase.APPROVED
                    || target == ClaimPhase.REJECTED;
            case UNDER_REVIEW -> target == ClaimPhase.APPROVED || target == ClaimPhase.REJECTED;
            case APPROVED -> target == ClaimPhase.HANDED_OVER;
            case REJECTED, HANDED_OVER -> false;
        };
    }

    static ClaimStatus fromCode(String rawCode) {
        if (rawCode == null || rawCode.isBlank()) {
            return new PendingVerification(Instant.now());
        }
        return switch (rawCode.strip().toUpperCase()) {
            case "PENDING_VERIFICATION" -> new PendingVerification(Instant.now());
            case "UNDER_REVIEW" -> new UnderReview("SECURITY_DESK", Instant.now());
            case "APPROVED" -> new Approved("SECURITY_DESK", Instant.now());
            case "REJECTED" -> new Rejected("Verification unsuccessful", Instant.now());
            case "HANDED_OVER" -> new HandedOver("SECURITY_DESK", Instant.now());
            default -> throw new IllegalArgumentException("Unknown claim status code: " + rawCode);
        };
    }

    record PendingVerification(Instant updatedAt) implements ClaimStatus {
        @Override public ClaimPhase phase() { return ClaimPhase.PENDING_VERIFICATION; }
    }

    record UnderReview(String reviewerId, Instant updatedAt) implements ClaimStatus {
        @Override public ClaimPhase phase() { return ClaimPhase.UNDER_REVIEW; }
    }

    record Approved(String officerId, Instant updatedAt) implements ClaimStatus {
        @Override public ClaimPhase phase() { return ClaimPhase.APPROVED; }
    }

    record Rejected(String reason, Instant updatedAt) implements ClaimStatus {
        @Override public ClaimPhase phase() { return ClaimPhase.REJECTED; }
    }

    record HandedOver(String officerId, Instant updatedAt) implements ClaimStatus {
        @Override public ClaimPhase phase() { return ClaimPhase.HANDED_OVER; }
    }
}
