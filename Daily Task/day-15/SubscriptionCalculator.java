import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * SubscriptionCalculator.java
 *
 * Day 15 Deliverable: Optional Class Patterns & java.time API
 * -----------------------------------------------------------------------------
 * Demonstrates:
 * 1. Computing expiry dates, days remaining, and grace periods with java.time
 *    (LocalDate, LocalDateTime, Period, Duration, ChronoUnit).
 * 2. IST (Asia/Kolkata) <-> UTC ZonedDateTime conversions & DateTimeFormatter.
 * 3. Refactoring a null-heavy lookup service to return Optional<T> (no method returns null).
 * 4. Optional patterns: of, ofNullable, empty, map, flatMap, filter, orElse,
 *    orElseGet, and orElseThrow with a custom exception.
 * 5. Documenting when NOT to use Optional (class fields, method parameters, collections).
 * -----------------------------------------------------------------------------
 */
public class SubscriptionCalculator {

    private static final ZoneId IST_ZONE = ZoneId.of("Asia/Kolkata");
    private static final ZoneId UTC_ZONE = ZoneOffset.UTC;
    private static final DateTimeFormatter DISPLAY_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z");

    // Custom Exception for orElseThrow
    public static class SubscriptionNotFoundException extends RuntimeException {
        public SubscriptionNotFoundException(String message) {
            super(message);
        }
    }

    public enum PlanTier {
        BASIC(1, 3),
        CAMPUS_PRO(6, 7),
        ENTERPRISE(12, 14);

        private final int durationMonths;
        private final int graceDays;

        PlanTier(int durationMonths, int graceDays) {
            this.durationMonths = durationMonths;
            this.graceDays = graceDays;
        }

        public int durationMonths() {
            return durationMonths;
        }

        public int graceDays() {
            return graceDays;
        }
    }

    public enum SubscriptionStatus {
        ACTIVE,
        IN_GRACE_PERIOD,
        EXPIRED
    }

    // NOTE: Fields use direct non-Optional types (Optional should NOT be used for fields or parameters)
    public record Subscription(
            String id,
            String subscriberEmail,
            PlanTier tier,
            LocalDate startDate,
            ZonedDateTime activatedAtUtc
    ) {
        public LocalDate expiryDate() {
            return startDate.plus(Period.ofMonths(tier.durationMonths()));
        }

        public LocalDate graceEndDate() {
            return expiryDate().plusDays(tier.graceDays());
        }

        public SubscriptionStatus statusOn(LocalDate referenceDate) {
            if (!referenceDate.isAfter(expiryDate())) {
                return SubscriptionStatus.ACTIVE;
            }
            if (!referenceDate.isAfter(graceEndDate())) {
                return SubscriptionStatus.IN_GRACE_PERIOD;
            }
            return SubscriptionStatus.EXPIRED;
        }

        public long daysRemainingOn(LocalDate referenceDate) {
            return ChronoUnit.DAYS.between(referenceDate, expiryDate());
        }
    }

    /**
     * Refactored Lookup Service: replaces legacy null-returning lookups with Optional<T>.
     * Zero methods return null.
     */
    public static class SubscriptionLookupService {
        private final Map<String, Subscription> store = new HashMap<>();

        public void save(Subscription subscription) {
            Objects.requireNonNull(subscription, "Subscription must not be null");
            store.put(subscription.id().toUpperCase(), subscription);
        }

        // Clean Optional.ofNullable — never returns null
        public Optional<Subscription> findById(String id) {
            if (id == null || id.isBlank()) {
                return Optional.empty();
            }
            return Optional.ofNullable(store.get(id.trim().toUpperCase()));
        }

        public Optional<Subscription> findByEmail(String email) {
            if (email == null || email.isBlank()) {
                return Optional.empty();
            }
            return store.values().stream()
                    .filter(s -> s.subscriberEmail().equalsIgnoreCase(email.trim()))
                    .findFirst();
        }

        public Subscription getByIdOrThrow(String id) {
            return findById(id)
                    .orElseThrow(() -> new SubscriptionNotFoundException(
                            "Subscription not found for ID: " + id));
        }

        public String resolvePlanLabel(String id) {
            return findById(id)
                    .map(Subscription::tier)
                    .map(tier -> tier.name() + " (" + tier.durationMonths() + " mo)")
                    .orElse("UNASSIGNED_PLAN");
        }
    }

    public static void main(String[] args) {
        System.out.println("===============================================================================");
        System.out.println("     SUBSCRIPTION CALCULATOR — OPTIONAL & JAVA.TIME API (DAY 15)               ");
        System.out.println("===============================================================================");

        LocalDate today = LocalDate.of(2026, 12, 2);
        ZonedDateTime nowIst = ZonedDateTime.of(LocalDateTime.of(2026, 12, 2, 12, 15, 0), IST_ZONE);
        ZonedDateTime nowUtc = nowIst.withZoneSameInstant(UTC_ZONE);

        SubscriptionLookupService lookupService = new SubscriptionLookupService();
        lookupService.save(new Subscription("SUB-101", "asmitha@campus.edu", PlanTier.CAMPUS_PRO,
                LocalDate.of(2026, 6, 15), nowUtc.minusMonths(5)));
        lookupService.save(new Subscription("SUB-102", "rahul@campus.edu", PlanTier.BASIC,
                LocalDate.of(2026, 10, 30), nowUtc.minusMonths(1)));
        lookupService.save(new Subscription("SUB-103", "prof.kumar@campus.edu", PlanTier.ENTERPRISE,
                LocalDate.of(2025, 10, 1), nowUtc.minusYears(1)));

        // 1. Expiry dates, days remaining & grace periods
        System.out.println("\n[1] EXPIRY DATES, DAYS REMAINING & GRACE PERIODS (Reference: " + today + "):");
        for (String id : List.of("SUB-101", "SUB-102", "SUB-103")) {
            Subscription sub = lookupService.getByIdOrThrow(id);
            long daysLeft = sub.daysRemainingOn(today);
            SubscriptionStatus status = sub.statusOn(today);
            Period remainingPeriod = Period.between(today, sub.expiryDate());

            System.out.printf("  - %-7s | %-10s | Expiry: %s | Grace End: %s | Days Left: %+4d | Status: %-15s | Period: %s%n",
                    sub.id(), sub.tier(), sub.expiryDate(), sub.graceEndDate(), daysLeft, status, remainingPeriod);
        }

        // 2. IST <-> UTC Conversions & Duration
        System.out.println("\n[2] IST <-> UTC TIMEZONE CONVERSIONS & DURATION:");
        ZonedDateTime renewalDeadlineIst = ZonedDateTime.of(
                LocalDateTime.of(2026, 12, 3, 23, 59, 59), IST_ZONE);
        ZonedDateTime renewalDeadlineUtc = renewalDeadlineIst.withZoneSameInstant(UTC_ZONE);
        Duration untilDeadline = Duration.between(nowUtc, renewalDeadlineUtc);

        System.out.println("  - Current Time (IST)      : " + nowIst.format(DISPLAY_FMT));
        System.out.println("  - Current Time (UTC)      : " + nowUtc.format(DISPLAY_FMT));
        System.out.println("  - Renewal Cutoff (IST)    : " + renewalDeadlineIst.format(DISPLAY_FMT));
        System.out.println("  - Renewal Cutoff (UTC)    : " + renewalDeadlineUtc.format(DISPLAY_FMT));
        System.out.printf("  - Time Until Cutoff       : %d hrs %d mins%n",
                untilDeadline.toHours(), untilDeadline.toMinutesPart());

        // 3. Optional Patterns: map, flatMap, filter, orElse, orElseGet, orElseThrow
        System.out.println("\n[3] OPTIONAL LOOKUP PATTERNS (ZERO NULL RETURNS):");
        System.out.println("  - findById(\"SUB-101\") plan        : " + lookupService.resolvePlanLabel("SUB-101"));
        System.out.println("  - findById(\"SUB-999\") fallback    : " + lookupService.resolvePlanLabel("SUB-999"));

        String activeGraceWarning = lookupService.findById("SUB-102")
                .filter(s -> s.statusOn(today) == SubscriptionStatus.IN_GRACE_PERIOD)
                .map(s -> "Grace window ends on " + s.graceEndDate() + " for " + s.subscriberEmail())
                .orElseGet(() -> "No grace warning");
        System.out.println("  - filter + map + orElseGet        : " + activeGraceWarning);

        Optional<String> flatMappedTier = Optional.of("asmitha@campus.edu")
                .flatMap(lookupService::findByEmail)
                .map(s -> s.id() + " -> " + s.tier());
        System.out.println("  - flatMap email -> subscription   : " + flatMappedTier.orElse("Not found"));

        try {
            lookupService.getByIdOrThrow("SUB-MISSING");
        } catch (SubscriptionNotFoundException ex) {
            System.out.println("  - orElseThrow(custom exception)   : Caught " + ex.getClass().getSimpleName()
                    + " -> " + ex.getMessage());
        }

        // 4. When NOT to use Optional
        System.out.println("\n[4] WHEN NOT TO USE OPTIONAL:");
        System.out.println("  - Do NOT use Optional for entity/record fields (not Serializable, extra wrapper overhead).");
        System.out.println("  - Do NOT use Optional for method parameters (use overloading or @Nullable/validation).");
        System.out.println("  - Do NOT wrap Collections in Optional<List<T>> (return empty List.of() instead).");
        System.out.println("===============================================================================");
    }
}
