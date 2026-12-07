package com.campus.lostandfound;

import com.campus.lostandfound.claim.model.Claim;
import com.campus.lostandfound.common.status.ClaimStatus;
import com.campus.lostandfound.common.status.ItemStatus;
import com.campus.lostandfound.item.model.FoundItem;
import com.campus.lostandfound.item.model.LostReport;
import com.campus.lostandfound.notification.service.NotificationTemplates;

import java.time.Instant;
import java.util.List;

public class Day17ModernJavaTest {

    public static void run() {
        System.out.println("--- Running Day17ModernJavaTest (Records, Sealed ClaimStatus/ItemStatus, Switch Expressions, Text Blocks) ---");

        assert FoundItem.class.isRecord() : "FoundItem must be a record";
        assert LostReport.class.isRecord() : "LostReport must be a record";
        assert Claim.class.isRecord() : "Claim must be a record";
        assert ClaimStatus.class.isSealed() : "ClaimStatus must be a sealed interface";
        assert ItemStatus.class.isSealed() : "ItemStatus must be a sealed interface";

        ClaimStatus pending = ClaimStatus.fromCode("pending_verification");
        assert pending.canTransitionTo(ClaimStatus.ClaimPhase.APPROVED) : "Pending must allow transition to APPROVED";
        assert !pending.isTerminal() : "Pending must not be terminal";

        ClaimStatus approved = new ClaimStatus.Approved("OFFICER-1", Instant.now());
        assert approved.canTransitionTo(ClaimStatus.ClaimPhase.HANDED_OVER) : "Approved must allow transition to HANDED_OVER";

        ClaimStatus rejected = new ClaimStatus.Rejected("Invalid ID", Instant.now());
        assert rejected.isTerminal() : "Rejected must be terminal";
        assert !rejected.canTransitionTo(ClaimStatus.ClaimPhase.APPROVED) : "Rejected cannot transition to APPROVED";

        String template = NotificationTemplates.claimApproved("CLM-1001", "  officer_murthy  ");
        assert template.contains("CLM-1001") && template.contains("officer_murthy") && template.contains("\n")
                : "Text block template must preserve multiline structure and strip whitespace";

        String banner = NotificationTemplates.claimStatusBanner(approved);
        assert banner.contains("locked for verified owner pickup") : "Switch expression banner mismatch";

        List<String> immutable = List.of("PENDING_VERIFICATION", "APPROVED", "REJECTED");
        boolean immutableBlocked = false;
        try {
            immutable.add("OTHER");
        } catch (UnsupportedOperationException expected) {
            immutableBlocked = true;
        }
        assert immutableBlocked : "List.of must throw UnsupportedOperationException on add";

        System.out.println("  [PASS] Day17ModernJavaTest: Sealed ClaimStatus, records, switch expressions, text blocks, and List.of verified.");
    }
}
