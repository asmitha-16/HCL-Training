import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * CampusOptionalDateTimeApp.java
 *
 * Day 15 Project Deliverable: Optional Lookups & java.time Lifecycle in Campus Lost & Found
 * Project: JFS-40 Campus Lost & Found Portal
 * -----------------------------------------------------------------------------
 * Demonstrates:
 * 1. All findById methods returning Optional<T> (never null).
 * 2. Custom ItemNotFoundException triggered cleanly via Optional.orElseThrow().
 * 3. java.time 60-day custody expiry, days remaining, 7-day grace window, and
 *    IST (Asia/Kolkata) <-> UTC audit timestamp formatting.
 * -----------------------------------------------------------------------------
 */
public class CampusOptionalDateTimeApp {

    private static final int CUSTODY_EXPIRY_DAYS = 60;
    private static final int GRACE_DAYS = 7;
    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");
    private static final DateTimeFormatter AUDIT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm z");

    public static class ItemNotFoundException extends RuntimeException {
        public ItemNotFoundException(String message) {
            super(message);
        }
    }

    public record FoundItemRecord(
            String id,
            String title,
            LocalDate foundDate,
            Instant loggedAtUtc,
            String lockerId
    ) {
        public LocalDate expiryDate() {
            return foundDate.plusDays(CUSTODY_EXPIRY_DAYS);
        }

        public LocalDate donationCutoffDate() {
            return expiryDate().plusDays(GRACE_DAYS);
        }

        public long daysRemainingBeforeExpiry(LocalDate asOf) {
            return ChronoUnit.DAYS.between(asOf, expiryDate());
        }
    }

    public static class OptionalCatalogRepository {
        private final Map<String, FoundItemRecord> items = new LinkedHashMap<>();

        public void add(FoundItemRecord item) {
            items.put(item.id(), item);
        }

        public Optional<FoundItemRecord> findFoundItemById(String id) {
            if (id == null || id.isBlank()) {
                return Optional.empty();
            }
            return Optional.ofNullable(items.get(id.trim().toUpperCase()));
        }

        public FoundItemRecord requireFoundItemById(String id) {
            return findFoundItemById(id)
                    .orElseThrow(() -> new ItemNotFoundException("Found item not found: " + id));
        }
    }

    public static void main(String[] args) {
        System.out.println("===============================================================================");
        System.out.println("   CAMPUS LOST & FOUND — OPTIONAL & JAVA.TIME LIFECYCLE (DAY 15)               ");
        System.out.println("===============================================================================");

        LocalDate today = LocalDate.of(2026, 12, 2);
        Instant nowUtc = Instant.parse("2026-12-02T06:45:00Z");

        OptionalCatalogRepository repo = new OptionalCatalogRepository();
        repo.add(new FoundItemRecord("FND-2001", "MacBook Air M2", today.minusDays(10), nowUtc.minus(Duration.ofDays(10)), "LOCKER-SEC-A01"));
        repo.add(new FoundItemRecord("FND-2007", "Blue Umbro Windbreaker", today.minusDays(63), nowUtc.minus(Duration.ofDays(63)), "DONATION-BOX-1"));

        System.out.println("\n[1] 60-DAY CUSTODY EXPIRY & IST/UTC AUDIT TIMESTAMPS:");
        for (String id : List.of("FND-2001", "FND-2007")) {
            FoundItemRecord item = repo.requireFoundItemById(id);
            ZonedDateTime loggedIst = item.loggedAtUtc().atZone(IST);
            ZonedDateTime loggedUtc = item.loggedAtUtc().atZone(ZoneOffset.UTC);

            System.out.printf("  - %s (%s)%n", item.id(), item.title());
            System.out.printf("    Found: %s | 60-Day Expiry: %s | Donation Cutoff (+7d grace): %s | Days Remaining: %+d%n",
                    item.foundDate(), item.expiryDate(), item.donationCutoffDate(), item.daysRemainingBeforeExpiry(today));
            System.out.printf("    Logged UTC: %s | Logged IST: %s%n",
                    loggedUtc.format(AUDIT_FMT), loggedIst.format(AUDIT_FMT));
        }

        System.out.println("\n[2] OPTIONAL LOOKUP SAFETY:");
        String locker = repo.findFoundItemById("FND-2001")
                .map(FoundItemRecord::lockerId)
                .orElse("UNASSIGNED");
        System.out.println("  - Locker for FND-2001 : " + locker);

        try {
            repo.requireFoundItemById("FND-9999");
        } catch (ItemNotFoundException e) {
            System.out.println("  - Missing ID lookup   : " + e.getMessage());
        }
        System.out.println("===============================================================================");
    }
}
