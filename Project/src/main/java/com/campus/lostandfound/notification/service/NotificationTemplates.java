package com.campus.lostandfound.notification.service;

import com.campus.lostandfound.common.status.ClaimStatus;

/**
 * Notification message templates formatted using Java Text Blocks and switch expressions (Day 17).
 */
public final class NotificationTemplates {

    private NotificationTemplates() {}

    public static String matchSuggested(String lostReportId, String locationId, String confidenceLevel) {
        String cleanLocation = locationId == null || locationId.isBlank() ? "Campus Security Desk" : locationId.strip();
        String cleanConfidence = confidenceLevel == null || confidenceLevel.isBlank() ? "MODERATE" : confidenceLevel.strip();
        return """
                A found item matching your lost report #%s was logged at %s.
                Confidence Tier: %s
                Open the Matches tab to review details and submit an ownership claim.
                """.formatted(lostReportId, cleanLocation, cleanConfidence).strip();
    }

    public static String claimSubmitted(String claimantName, String foundItemId, int answersCount) {
        String cleanName = claimantName == null || claimantName.isBlank() ? "Claimant" : claimantName.strip();
        return """
                Claimant %s answered %d verification question(s) for item #%s.
                Status: %s
                Ready for Security Desk verification review.
                """.formatted(cleanName, answersCount, foundItemId, ClaimStatus.ClaimPhase.PENDING_VERIFICATION).strip();
    }

    public static String claimApproved(String claimId, String officerId) {
        String cleanOfficer = officerId == null || officerId.isBlank() ? "Security Officer" : officerId.strip();
        return """
                Your claim #%s has been APPROVED by %s!
                Please visit the Main Gate Security Desk with your valid Campus/Gov ID
                to complete physical custody handover.
                """.formatted(claimId, cleanOfficer).strip();
    }

    public static String claimRejected(String claimId, String reason) {
        String cleanReason = reason == null || reason.isBlank() ? "Insufficient ownership verification proof" : reason.strip();
        return """
                Your claim #%s was not approved during verification.
                Reviewer Reason: %s
                Please contact the Security Desk if you have additional proof.
                """.formatted(claimId, cleanReason).strip();
    }

    public static String handoverCompleted(String foundItemId, String handoverId, String recipientName) {
        String cleanRecipient = recipientName == null || recipientName.isBlank() ? "Owner" : recipientName.strip();
        return """
                Item #%s has been handed over to %s (Handover Receipt: %s).
                Thank you for using the Campus Lost & Found Portal.
                """.formatted(foundItemId, cleanRecipient, handoverId).strip();
    }

    public static String claimStatusBanner(ClaimStatus status) {
        return switch (status.phase()) {
            case PENDING_VERIFICATION -> "Claim queued for initial security desk triage.";
            case UNDER_REVIEW -> "Security officer is reviewing ownership answers.";
            case APPROVED -> "Claim approved; item locked for verified owner pickup.";
            case REJECTED -> "Claim closed as rejected.";
            case HANDED_OVER -> "Physical custody released; case resolved.";
        };
    }
}
