import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.*;

/**
 * CampusConcurrencyApp.java
 *
 * Day 16 Project Deliverable: CompletableFuture in Campus Lost & Found (JFS-40)
 * -----------------------------------------------------------------------------
 * Implements Concept Hook:
 *   "CompletableFuture: parallel match availability check across campus custody
 *    zones + bulk notification dispatch with exceptionally resilience"
 * -----------------------------------------------------------------------------
 */
public class CampusConcurrencyApp {

    public record ZoneMatchCheck(String zoneName, int candidateMatches, long latencyMs, String status) {}
    public record NotificationReceipt(String recipient, String channel, boolean delivered, String detail) {}

    public static void main(String[] args) {
        System.out.println("===============================================================================");
        System.out.println("   CAMPUS LOST & FOUND (JFS-40) — COMPLETABLEFUTURE CONCURRENCY SHOWCASE       ");
        System.out.println("===============================================================================");

        ExecutorService campusPool = Executors.newFixedThreadPool(4);
        try {
            // 1. Parallel Zone Availability / Match Scan across 4 campus security desks
            Instant start = Instant.now();
            CompletableFuture<ZoneMatchCheck> libraryFuture = CompletableFuture
                    .supplyAsync(() -> scanCustodyZone("Main Library Desk", 450, 2, false), campusPool)
                    .exceptionally(ex -> new ZoneMatchCheck("Main Library Desk", 0, 0, "DEGRADED: " + ex.getMessage()));

            CompletableFuture<ZoneMatchCheck> scienceFuture = CompletableFuture
                    .supplyAsync(() -> scanCustodyZone("Science Block Desk", 600, 1, false), campusPool)
                    .exceptionally(ex -> new ZoneMatchCheck("Science Block Desk", 0, 0, "DEGRADED: " + ex.getMessage()));

            CompletableFuture<ZoneMatchCheck> hostelFuture = CompletableFuture
                    .supplyAsync(() -> scanCustodyZone("Hostel Block A Desk", 500, 0, true), campusPool) // Simulated desk offline
                    .exceptionally(ex -> {
                        Throwable root = ex.getCause() != null ? ex.getCause() : ex;
                        return new ZoneMatchCheck("Hostel Block A Desk", 0, 0, "OFFLINE_FALLBACK: " + root.getMessage());
                    });

            CompletableFuture<ZoneMatchCheck> sportsFuture = CompletableFuture
                    .supplyAsync(() -> scanCustodyZone("Sports Complex Desk", 400, 1, false), campusPool)
                    .exceptionally(ex -> new ZoneMatchCheck("Sports Complex Desk", 0, 0, "DEGRADED: " + ex.getMessage()));

            List<CompletableFuture<ZoneMatchCheck>> zoneFutures = List.of(libraryFuture, scienceFuture, hostelFuture, sportsFuture);
            CompletableFuture.allOf(zoneFutures.toArray(new CompletableFuture[0])).join();

            List<ZoneMatchCheck> zoneResults = zoneFutures.stream().map(CompletableFuture::join).toList();
            int totalMatches = zoneResults.stream().mapToInt(ZoneMatchCheck::candidateMatches).sum();
            long scanElapsed = Duration.between(start, Instant.now()).toMillis();

            System.out.println("\n[1] PARALLEL CUSTODY ZONE MATCH AVAILABILITY CHECK:");
            zoneResults.forEach(z -> System.out.printf("  - %-22s | Matches: %d | Latency: %3d ms | %s%n",
                    z.zoneName(), z.candidateMatches(), z.latencyMs(), z.status()));
            System.out.printf("  => Total Matches Found: %d across %d zones in %d ms%n",
                    totalMatches, zoneResults.size(), scanElapsed);

            // 2. Parallel Bulk Notification Dispatch with thenApply + thenCombine + exceptionally
            Instant notifStart = Instant.now();
            CompletableFuture<NotificationReceipt> studentEmail = CompletableFuture
                    .supplyAsync(() -> dispatchNotification("asmitha@campus.edu", "EMAIL", 350, false), campusPool)
                    .thenApply(r -> new NotificationReceipt(r.recipient(), r.channel(), r.delivered(), r.detail() + " [Audited]"))
                    .exceptionally(ex -> new NotificationReceipt("asmitha@campus.edu", "EMAIL", false, "Failed safely"));

            CompletableFuture<NotificationReceipt> studentSms = CompletableFuture
                    .supplyAsync(() -> dispatchNotification("+91-9876543210", "SMS_GATEWAY", 400, true), campusPool) // Simulated SMS gateway timeout
                    .exceptionally(ex -> {
                        Throwable root = ex.getCause() != null ? ex.getCause() : ex;
                        return new NotificationReceipt("+91-9876543210", "SMS_GATEWAY", false, "Fallback queued (" + root.getMessage() + ")");
                    });

            CompletableFuture<NotificationReceipt> securityPush = CompletableFuture
                    .supplyAsync(() -> dispatchNotification("officer_murthy", "PORTAL_PUSH", 250, false), campusPool)
                    .exceptionally(ex -> new NotificationReceipt("officer_murthy", "PORTAL_PUSH", false, "Failed safely"));

            CompletableFuture<String> batchSummary = studentEmail.thenCombine(securityPush,
                    (email, push) -> String.format("Primary alerts -> Email=%s, SecurityPush=%s",
                            email.delivered(), push.delivered()));

            CompletableFuture.allOf(studentEmail, studentSms, securityPush, batchSummary).join();
            long notifElapsed = Duration.between(notifStart, Instant.now()).toMillis();

            System.out.println("\n[2] BULK NOTIFICATION DISPATCH (CompletableFuture.allOf + exceptionally):");
            for (NotificationReceipt r : List.of(studentEmail.join(), studentSms.join(), securityPush.join())) {
                System.out.printf("  - %-20s | Channel: %-11s | Delivered: %-5s | %s%n",
                        r.recipient(), r.channel(), r.delivered(), r.detail());
            }
            System.out.println("  - [thenCombine] " + batchSummary.join());
            System.out.printf("  => Bulk notification batch completed in %d ms without crashing!%n", notifElapsed);
            System.out.println("===============================================================================");
        } finally {
            campusPool.shutdown();
        }
    }

    private static ZoneMatchCheck scanCustodyZone(String zone, long delayMs, int matches, boolean fail) {
        sleepQuietly(delayMs);
        if (fail) {
            throw new IllegalStateException("Custody terminal timeout");
        }
        return new ZoneMatchCheck(zone, matches, delayMs, "ONLINE");
    }

    private static NotificationReceipt dispatchNotification(String recipient, String channel, long delayMs, boolean fail) {
        sleepQuietly(delayMs);
        if (fail) {
            throw new RuntimeException("SMS carrier unreachable");
        }
        return new NotificationReceipt(recipient, channel, true, "Dispatched in " + delayMs + " ms");
    }

    private static void sleepQuietly(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Task interrupted", e);
        }
    }
}
