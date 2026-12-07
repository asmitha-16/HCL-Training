package com.campus.lostandfound.service;

import com.campus.lostandfound.model.status.ItemStatus;

/**
 * Formats Campus Lost & Found portal/email notification templates using Java Text Blocks
 * and switch expressions (Day 17).
 */
public final class NotificationTemplateService {

    private NotificationTemplateService() {}

    public static String formatStatusNotification(
            String recipient, String itemId, String itemTitle, ItemStatus status) {
        String cleanRecipient = recipient == null || recipient.isBlank() ? "Campus Member" : recipient.strip();
        String cleanTitle = itemTitle == null || itemTitle.isBlank() ? "Campus Item" : itemTitle.strip();

        String headline = switch (status.phase()) {
            case REPORTED -> "Lost Report Registered";
            case IN_CUSTODY -> "Found Item Secured in Custody";
            case MATCHED -> "Potential Match Found!";
            case CLAIM_PENDING -> "Ownership Claim Submitted";
            case CLAIM_APPROVED -> "Claim Approved — Ready for Pickup";
            case CLAIM_REJECTED -> "Claim Verification Unsuccessful";
            case HANDED_OVER -> "Handover Completed";
            case BATCHED_FOR_DONATION -> "60-Day Custody Expiry Notice";
        };

        return """
                [CAMPUS LOST & FOUND] %s
                Recipient : %s
                Item      : %s (%s)
                Status    : %s
                Next Step : %s
                """.formatted(
                headline,
                cleanRecipient,
                cleanTitle,
                itemId,
                status.displayLabel(),
                status.nextStepHint()
        ).strip();
    }

    public static String formatBulkAlertBody(String subject, String messageBody) {
        String cleanSubject = subject == null ? "" : subject.strip();
        String cleanBody = messageBody == null ? "" : messageBody.strip();
        return """
                Subject: %s
                ----------------------------------------
                %s
                -- Campus Security Desk (JFS-40)
                """.formatted(cleanSubject, cleanBody).strip();
    }
}
