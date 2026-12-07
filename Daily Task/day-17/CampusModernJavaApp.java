import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * CampusModernJavaApp.java
 *
 * Day 17 Project Deliverable: Modern Java (9-21) in Campus Lost & Found (JFS-40)
 * -----------------------------------------------------------------------------
 * Demonstrates:
 * 1. DTO-like classes converted to Java records with compact validation.
 * 2. Sealed ItemStatus hierarchy with exhaustive pattern-matching switch.
 * 3. Text blocks for Campus Lost & Found email/portal notification templates.
 * 4. Immutable List.of / Map.of catalogs + strip/isBlank/lines/repeat sanitization.
 * -----------------------------------------------------------------------------
 */
public class CampusModernJavaApp {

    public sealed interface ItemStatus permits
            ItemStatus.Reported,
            ItemStatus.InCustody,
            ItemStatus.Matched,
            ItemStatus.ClaimApproved,
            ItemStatus.HandedOver,
            ItemStatus.ExpiredForDonation {

        record Reported(String reporterId, Instant reportedAt) implements ItemStatus {}
        record InCustody(String lockerId, String officerId) implements ItemStatus {}
        record Matched(String lostId, String foundId, double score) implements ItemStatus {}
        record ClaimApproved(String claimId, String officerId) implements ItemStatus {}
        record HandedOver(String handoverId, String recipientId) implements ItemStatus {}
        record ExpiredForDonation(long daysHeld, String batchId) implements ItemStatus {}
    }

    public record ClaimNotificationDto(
            String recipientName,
            String itemTitle,
            String lockerId,
            ItemStatus status
    ) {
        public ClaimNotificationDto {
            recipientName = recipientName == null ? "" : recipientName.strip();
            itemTitle = itemTitle == null ? "" : itemTitle.strip();
            lockerId = lockerId == null ? "" : lockerId.strip();
            if (recipientName.isBlank() || itemTitle.isBlank()) {
                throw new IllegalArgumentException("Recipient and item title must not be blank");
            }
        }
    }

    public static String nextActionHint(ItemStatus status) {
        return switch (status) {
            case ItemStatus.Reported r -> "Awaiting matching sweep (reported by " + r.reporterId() + ")";
            case ItemStatus.InCustody c -> "Secured in " + c.lockerId() + " by " + c.officerId();
            case ItemStatus.Matched m -> String.format("Match %.0f%% between %s and %s", m.score() * 100, m.lostId(), m.foundId());
            case ItemStatus.ClaimApproved ca -> "Ready for physical handover (Claim " + ca.claimId() + ")";
            case ItemStatus.HandedOver h -> "Resolved via handover " + h.handoverId() + " to " + h.recipientId();
            case ItemStatus.ExpiredForDonation e -> "Batched after " + e.daysHeld() + " days (" + e.batchId() + ")";
        };
    }

    public static String renderEmailTemplate(ClaimNotificationDto dto) {
        String actionSummary = nextActionHint(dto.status());
        return """
                ================================================================
                CAMPUS LOST & FOUND PORTAL — AUTOMATED NOTIFICATION
                ================================================================
                Hello %s,

                Status update for item: %s
                Custody Locker        : %s
                Details               : %s

                Please bring your valid Campus Photo ID to the Main Gate
                Security Desk for verification if a pickup is scheduled.
                ================================================================
                """.formatted(
                dto.recipientName(),
                dto.itemTitle(),
                dto.lockerId().isBlank() ? "N/A" : dto.lockerId(),
                actionSummary
        );
    }

    public static void main(String[] args) {
        System.out.println("=".repeat(79));
        System.out.println("   CAMPUS LOST & FOUND (JFS-40) — MODERN JAVA (9-21) REFACTORING SHOWCASE");
        System.out.println("=".repeat(79));

        var allowedCategories = List.of("ELECTRONICS", "ID_CARDS_WALLETS", "KEYS", "BOOKS_STATIONERY");
        var slaDaysByStatus = Map.of("CUSTODY_MAX_DAYS", 60, "GRACE_DAYS", 7);

        System.out.println("Immutable Categories : " + allowedCategories);
        System.out.println("Immutable SLA Config : " + slaDaysByStatus);

        var statuses = List.<ItemStatus>of(
                new ItemStatus.InCustody("LOCKER-SEC-A01", "officer_murthy"),
                new ItemStatus.Matched("LOST-1001", "FOUND-2001", 0.94),
                new ItemStatus.ClaimApproved("CLM-3001", "officer_murthy"),
                new ItemStatus.ExpiredForDonation(65, "DONATION-BATCH-101")
        );

        System.out.println("\n[1] EXHAUSTIVE PATTERN-MATCHING SWITCH ON SEALED STATUS:");
        for (var st : statuses) {
            System.out.println("  - " + nextActionHint(st));
        }

        System.out.println("\n[2] TEXT BLOCK NOTIFICATION TEMPLATE + STRIPPED DTO RECORD:");
        var dto = new ClaimNotificationDto(
                "  Asmitha B  ",
                "  MacBook Air M2 Space Gray  ",
                "  LOCKER-SEC-A01  ",
                new ItemStatus.ClaimApproved("CLM-3001", "officer_murthy")
        );
        System.out.println(renderEmailTemplate(dto));
    }
}
