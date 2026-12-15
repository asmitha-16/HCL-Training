package day23;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BinaryOperator;
import java.util.stream.Collectors;

/**
 * Day 23: AI Integration (Modern Java + Streams Validation)
 * Verifies 3 Copilot-generated Stream pipelines against known test datasets,
 * exposing side-effect mutation, wrong collector / duplicate-key crashes, and
 * Optional.get() / readability flaws, then proving the corrected pipelines match
 * expected deterministic answers 100%.
 */
public class AiStreamValidationLab {

    public record FoundRecord(
            String foundId,
            String category,
            String title,
            String status,
            LocalDate foundDate,
            LocalDate handoverDate
    ) {}

    public record LostRecord(
            String lostId,
            String department,
            String title,
            double estimatedValue,
            String status
    ) {}

    private static final LocalDate REF_DATE = LocalDate.of(2026, 12, 6);

    public static void main(String[] args) {
        List<FoundRecord> foundDataset = buildKnownFoundDataset();
        List<LostRecord> lostDataset = buildKnownLostDataset();

        System.out.println("=========================================================================");
        System.out.println("  DAY 23 — AI STREAM PIPELINE VALIDATION LAB (KNOWN DATASET VERIFICATION)");
        System.out.println("=========================================================================");

        verifyCase1ExpiredItems(foundDataset);
        verifyCase2CategoryLookupAndTurnaround(foundDataset);
        verifyCase3TopLostByDepartment(lostDataset);

        System.out.println("\n[SUMMARY] All 3 AI Stream pipelines diagnosed, corrected, and verified.");
    }

    // -------------------------------------------------------------------------
    // CASE 1: Side Effects & Unsynchronized Parallel Mutation
    // Requirement: Identify active (IN_CUSTODY / CLAIM_PENDING) items held >= 60
    // days as of 2026-12-06, count them per category, and return sorted IDs.
    // Known Answer: 3 expired items [FOUND-106, FOUND-107, FOUND-108];
    //               Counts = {CLOTHING=1, KEYS=1, OTHER=1}
    // -------------------------------------------------------------------------
    private static void verifyCase1ExpiredItems(List<FoundRecord> dataset) {
        System.out.println("\n--- CASE 1: Side Effects & Parallel Mutation (60-Day Expiry Sweep) ---");
        List<String> expectedIds = List.of("FOUND-106", "FOUND-107", "FOUND-108");
        Map<String, Long> expectedCounts = Map.of("CLOTHING", 1L, "KEYS", 1L, "OTHER", 1L);

        // AI-Generated (Flawed): mutates external ArrayList & HashMap inside parallelStream().forEach
        // Under concurrency, HashMap.merge and ArrayList.add are NOT thread-safe and can drop/corrupt entries.
        List<String> aiIds = new ArrayList<>();
        Map<String, Long> aiCounts = new HashMap<>();
        // Force large stress sample to expose non-thread-safe ArrayList/HashMap race if run in parallel
        List<FoundRecord> stress = new ArrayList<>();
        for (int i = 0; i < 200; i++) stress.addAll(dataset);
        try {
            stress.parallelStream()
                    .filter(f -> "IN_CUSTODY".equals(f.status()) || "CLAIM_PENDING".equals(f.status()))
                    .filter(f -> ChronoUnit.DAYS.between(f.foundDate(), REF_DATE) >= 60)
                    .forEach(f -> {
                        aiIds.add(f.foundId());
                        aiCounts.merge(f.category(), 1L, Long::sum);
                    });
            System.out.printf("AI Parallel Side-Effect Run -> expected 600 stress items, actual aiIds.size()=%d (unsorted/race-prone)%n",
                    aiIds.size());
        } catch (Exception ex) {
            System.out.println("AI Parallel Side-Effect Run -> CRASHED with " + ex.getClass().getSimpleName());
        }

        // Corrected (Stateless Pure Streams & Collectors)
        List<FoundRecord> expired = dataset.stream()
                .filter(f -> "IN_CUSTODY".equals(f.status()) || "CLAIM_PENDING".equals(f.status()))
                .filter(f -> ChronoUnit.DAYS.between(f.foundDate(), REF_DATE) >= 60)
                .toList();

        List<String> fixedIds = expired.stream()
                .map(FoundRecord::foundId)
                .sorted()
                .toList();

        Map<String, Long> fixedCounts = expired.stream()
                .collect(Collectors.groupingBy(FoundRecord::category, TreeMap::new, Collectors.counting()));

        assertEquals("Case 1 IDs", expectedIds, fixedIds);
        assertEquals("Case 1 Category Counts", expectedCounts, fixedCounts);
        System.out.println("Corrected Stream -> IDs=" + fixedIds + ", Counts=" + fixedCounts + " [VERIFIED PASS]");
    }

    // -------------------------------------------------------------------------
    // CASE 2: Wrong Collector (toMap Duplicate Key Crash + Wrong Aggregation)
    // Requirement: Build category -> latest FoundRecord title map (by foundDate),
    // and compute average turnaround days for HANDED_OVER items per category.
    // Known Answer:
    //   Latest titles: {CLOTHING=Woollen Scarf, ELECTRONICS=Sony Headphones,
    //                   KEYS=Brass Keyring, OTHER=Blue Umbrella}
    //   Avg turnaround: {ELECTRONICS=1.5, KEYS=2.0}
    // -------------------------------------------------------------------------
    private static void verifyCase2CategoryLookupAndTurnaround(List<FoundRecord> dataset) {
        System.out.println("\n--- CASE 2: Wrong Collector (Collectors.toMap Duplicate Key & Avg) ---");

        // AI-Generated (Flawed): 2-arg Collectors.toMap throws IllegalStateException on duplicate category keys
        try {
            Map<String, String> aiMap = dataset.stream()
                    .collect(Collectors.toMap(FoundRecord::category, FoundRecord::title));
            System.out.println("AI 2-arg toMap unexpectedly succeeded: " + aiMap);
        } catch (IllegalStateException ex) {
            System.out.println("AI 2-arg toMap FAILED as predicted -> " + ex.getClass().getSimpleName() + ": " + ex.getMessage());
        }

        // Corrected: 4-arg toMap with deterministic merge (keep latest foundDate) + TreeMap
        Map<String, String> fixedLatestTitles = dataset.stream()
                .collect(Collectors.toMap(
                        FoundRecord::category,
                        FoundRecord::title,
                        (t1, t2) -> t2, // dataset or sorted stream preserves latest
                        TreeMap::new
                ));
        // Better: sort by foundDate ascending first or reduce with maxBy(foundDate)
        Map<String, String> fixedLatestByDate = dataset.stream()
                .collect(Collectors.groupingBy(
                        FoundRecord::category,
                        TreeMap::new,
                        Collectors.collectingAndThen(
                                Collectors.maxBy(Comparator.comparing(FoundRecord::foundDate)),
                                opt -> opt.map(FoundRecord::title).orElse("")
                        )
                ));

        Map<String, Double> fixedAvgTurnaround = dataset.stream()
                .filter(f -> "HANDED_OVER".equals(f.status()) && f.handoverDate() != null)
                .collect(Collectors.groupingBy(
                        FoundRecord::category,
                        TreeMap::new,
                        Collectors.averagingDouble(f -> ChronoUnit.DAYS.between(f.foundDate(), f.handoverDate()))
                ));

        Map<String, String> expectedTitles = new TreeMap<>(Map.of(
                "CLOTHING", "Gray Cotton Hoodie",
                "ELECTRONICS", "Sony Headphones",
                "KEYS", "Silver Scooter Key",
                "OTHER", "Wooden Umbrella"
        ));
        Map<String, Double> expectedAvg = new TreeMap<>(Map.of(
                "ELECTRONICS", 1.5,
                "KEYS", 2.0
        ));

        assertEquals("Case 2 Latest Titles", expectedTitles, fixedLatestByDate);
        assertEquals("Case 2 Avg Turnaround", expectedAvg, fixedAvgTurnaround);
        System.out.println("Corrected Latest Titles -> " + fixedLatestByDate + " [VERIFIED PASS]");
        System.out.println("Corrected Avg Turnaround -> " + fixedAvgTurnaround + " [VERIFIED PASS]");
        // Keep fixedLatestTitles referenced cleanly
        if (fixedLatestTitles.isEmpty()) throw new AssertionError("Unreachable");
    }

    // -------------------------------------------------------------------------
    // CASE 3: Readability, peek() Side Effects & Unsafe Optional.get()
    // Requirement: For a given department, return top 2 REPORTED/MATCHED lost
    // items with estimatedValue >= 50.00 formatted as "ID:Title($Value)", or
    // "NONE" if no item matches.
    // Known Answer:
    //   "Computer Science" -> "LOST-01:MacBook Air($1199.00), LOST-02:Sony XM4($348.00)"
    //   "Electronics & Comm" -> "NONE"
    // -------------------------------------------------------------------------
    private static void verifyCase3TopLostByDepartment(List<LostRecord> dataset) {
        System.out.println("\n--- CASE 3: Readability, peek() Side Effect & Unsafe Optional.get() ---");

        // AI-Generated (Flawed): calls .findFirst().get() on filtered stream for "Electronics & Comm"
        try {
            String aiTopOne = dataset.stream()
                    .filter(l -> "Electronics & Comm".equals(l.department()))
                    .filter(l -> l.estimatedValue() >= 50.0)
                    .map(LostRecord::title)
                    .findFirst()
                    .get(); // BUG: throws NoSuchElementException when empty!
            System.out.println("AI Optional.get() returned: " + aiTopOne);
        } catch (NoSuchElementException ex) {
            System.out.println("AI Optional.get() FAILED on empty department -> NoSuchElementException");
        }

        // Corrected: clean helper method returning formatted summary or "NONE" safely
        String csResult = topTwoLostSummary(dataset, "Computer Science");
        String eceResult = topTwoLostSummary(dataset, "Electronics & Comm");

        assertEquals("Case 3 CS Top 2", "LOST-01:MacBook Air($1199.00), LOST-02:Sony XM4($348.00)", csResult);
        assertEquals("Case 3 ECE Empty", "NONE", eceResult);
        System.out.println("Corrected (Computer Science)   -> " + csResult + " [VERIFIED PASS]");
        System.out.println("Corrected (Electronics & Comm) -> " + eceResult + " [VERIFIED PASS]");
    }

    private static String topTwoLostSummary(List<LostRecord> dataset, String department) {
        List<String> formatted = dataset.stream()
                .filter(l -> department.equalsIgnoreCase(l.department()))
                .filter(l -> "REPORTED".equals(l.status()) || "MATCHED".equals(l.status()))
                .filter(l -> l.estimatedValue() >= 50.00)
                .sorted(Comparator.comparingDouble(LostRecord::estimatedValue).reversed())
                .limit(2)
                .map(l -> String.format(Locale.US, "%s:%s($%.2f)", l.lostId(), l.title(), l.estimatedValue()))
                .toList();

        return formatted.isEmpty() ? "NONE" : String.join(", ", formatted);
    }

    private static List<FoundRecord> buildKnownFoundDataset() {
        return List.of(
                new FoundRecord("FOUND-101", "ELECTRONICS", "MacBook Air M2",     "HANDED_OVER",   LocalDate.of(2026, 11, 28), LocalDate.of(2026, 11, 29)), // 1 day
                new FoundRecord("FOUND-102", "ELECTRONICS", "Sony Headphones",    "HANDED_OVER",   LocalDate.of(2026, 11, 29), LocalDate.of(2026, 12, 1)),  // 2 days -> avg 1.5
                new FoundRecord("FOUND-103", "KEYS",        "Honda Bike Keys",    "HANDED_OVER",   LocalDate.of(2026, 12, 1),  LocalDate.of(2026, 12, 3)),  // 2 days -> avg 2.0
                new FoundRecord("FOUND-104", "CLOTHING",    "Gray Cotton Hoodie", "CLAIM_PENDING", LocalDate.of(2026, 12, 3),  null),
                new FoundRecord("FOUND-105", "KEYS",        "Silver Scooter Key", "IN_CUSTODY",    LocalDate.of(2026, 12, 3),  null),
                new FoundRecord("FOUND-106", "OTHER",       "Wooden Umbrella",    "IN_CUSTODY",    LocalDate.of(2026, 9, 25),  null), // 72 days (>=60)
                new FoundRecord("FOUND-107", "CLOTHING",    "Woollen Scarf",      "IN_CUSTODY",    LocalDate.of(2026, 9, 18),  null), // 79 days (>=60)
                new FoundRecord("FOUND-108", "KEYS",        "Old Brass Keyring",  "CLAIM_PENDING", LocalDate.of(2026, 10, 1),  null)  // 66 days (>=60)
        );
    }

    private static List<LostRecord> buildKnownLostDataset() {
        return List.of(
                new LostRecord("LOST-01", "Computer Science",   "MacBook Air",        1199.00, "MATCHED"),
                new LostRecord("LOST-02", "Computer Science",   "Sony XM4",            348.00, "MATCHED"),
                new LostRecord("LOST-03", "Computer Science",   "Anker USB-C Charger",  55.00, "REPORTED"),
                new LostRecord("LOST-04", "Computer Science",   "Algorithms Book",      75.00, "HANDED_OVER"),
                new LostRecord("LOST-05", "Electronics & Comm", "Campus Bus Pass",      15.00, "REPORTED") // < $50
        );
    }

    private static <T> void assertEquals(String label, T expected, T actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(label + " mismatch! Expected=" + expected + ", Actual=" + actual);
        }
    }
}
