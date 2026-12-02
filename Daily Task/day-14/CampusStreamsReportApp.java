import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * CampusStreamsReportApp.java
 *
 * Day 14 Project Deliverable: Refactored Campus Lost & Found Reports Using Streams
 * Project: JFS-40 Campus Lost & Found Portal
 * -----------------------------------------------------------------------------
 * Rewrites Campus Lost & Found analytics and reporting using Java Streams & Collectors
 * with ZERO external mutation inside streams:
 * 1. Found items grouped by category (Collectors.groupingBy + counting)
 * 2. Found items partitioned by resolved vs active custody (Collectors.partitioningBy)
 * 3. Lost item estimated valuation summary by category (Collectors.summarizingDouble)
 * 4. Top 3 campus incident hotspot locations (groupingBy + sorted + limit)
 * 5. Comma-joined active custody lockers & categories (Collectors.joining)
 * 6. ID-to-Title lookup map (Collectors.toMap)
 * 7. 60-day expiry report & recovery rate calculation via Streams
 * -----------------------------------------------------------------------------
 */
public class CampusStreamsReportApp {

    public record LostReport(
            String id,
            String title,
            String category,
            String location,
            LocalDate lostDate,
            double estimatedValue,
            String reporterUsername
    ) {}

    public record FoundItem(
            String id,
            String title,
            String category,
            String location,
            LocalDate foundDate,
            String custodyLocker,
            String status
    ) {
        public boolean isResolved() {
            return "HANDED_OVER".equals(status) || "EXPIRED_FOR_DONATION".equals(status);
        }

        public long daysInCustody(LocalDate asOf) {
            return Math.max(0, ChronoUnit.DAYS.between(foundDate, asOf));
        }
    }

    public static void main(String[] args) {
        System.out.println("===============================================================================");
        System.out.println("   CAMPUS LOST & FOUND — STREAM-POWERED ANALYTICS REPORTS (DAY 14)             ");
        System.out.println("   PROJECT: JFS-40 | ZERO EXTERNAL MUTATION | COLLECTORS API                   ");
        System.out.println("===============================================================================");

        LocalDate today = LocalDate.of(2026, 12, 2);

        List<LostReport> lostReports = List.of(
                new LostReport("LOST-1001", "MacBook Air M2", "ELECTRONICS", "Main Library", today.minusDays(6), 1199.00, "asmitha_student"),
                new LostReport("LOST-1002", "Sony WH-1000XM4", "ELECTRONICS", "Engineering Quad", today.minusDays(5), 348.00, "rahul_student"),
                new LostReport("LOST-1003", "Algorithms Textbook", "BOOKS_STATIONERY", "Student Cafeteria", today.minusDays(4), 75.00, "priya_student"),
                new LostReport("LOST-1004", "Brown Leather Wallet", "ID_CARDS_WALLETS", "Science Block", today.minusDays(3), 45.00, "kavya_student"),
                new LostReport("LOST-1005", "Titan Silver Watch", "CLOTHING_ACCESSORIES", "Sports Complex", today.minusDays(2), 120.00, "arun_staff"),
                new LostReport("LOST-1006", "Honda Bike Keys", "KEYS", "Hostel Block A", today.minusDays(1), 25.00, "vikram_student"),
                new LostReport("LOST-1007", "Yonex Badminton Racket", "SPORTS_EQUIPMENT", "Sports Complex", today, 180.00, "sneha_student")
        );

        List<FoundItem> foundItems = List.of(
                new FoundItem("FND-2001", "Apple MacBook Air 13\"", "ELECTRONICS", "Main Library", today.minusDays(5), "LOCKER-SEC-A01", "IN_CUSTODY"),
                new FoundItem("FND-2002", "Black Wireless Headphones", "ELECTRONICS", "Engineering Quad", today.minusDays(4), "LOCKER-SEC-A02", "IN_CUSTODY"),
                new FoundItem("FND-2003", "Algorithms 4th Ed Book", "BOOKS_STATIONERY", "Student Cafeteria", today.minusDays(4), "LOCKER-SEC-B01", "HANDED_OVER"),
                new FoundItem("FND-2004", "Brown Bi-fold Wallet", "ID_CARDS_WALLETS", "Science Block", today.minusDays(3), "LOCKER-SEC-B02", "CLAIM_PENDING"),
                new FoundItem("FND-2005", "Silver Analog Watch", "CLOTHING_ACCESSORIES", "Sports Complex", today.minusDays(2), "LOCKER-SEC-C01", "HANDED_OVER"),
                new FoundItem("FND-2006", "Motorcycle Keys", "KEYS", "Hostel Block A", today.minusDays(1), "LOCKER-SEC-C02", "IN_CUSTODY"),
                new FoundItem("FND-2007", "Blue Umbro Windbreaker", "CLOTHING_ACCESSORIES", "Sports Complex", today.minusDays(68), "DONATION-BOX-1", "EXPIRED_FOR_DONATION"),
                new FoundItem("FND-2008", "Hydro Flask Bottle", "OTHER", "Sports Complex", today.minusDays(10), "BIN-302", "HANDED_OVER")
        );

        // 1. GroupingBy Category
        Map<String, Long> foundByCategory = foundItems.stream()
                .collect(Collectors.groupingBy(FoundItem::category, TreeMap::new, Collectors.counting()));

        System.out.println("\n[1] FOUND ITEMS BY CATEGORY (Collectors.groupingBy):");
        foundByCategory.forEach((cat, count) -> System.out.printf("  - %-22s : %d%n", cat, count));

        // 2. PartitioningBy Resolution Status
        Map<Boolean, List<FoundItem>> partitionedByResolved = foundItems.stream()
                .collect(Collectors.partitioningBy(FoundItem::isResolved));

        System.out.println("\n[2] ITEMS PARTITIONED BY RESOLUTION (Collectors.partitioningBy):");
        System.out.println("  - Resolved / Closed : " + partitionedByResolved.get(true).stream().map(FoundItem::id).collect(Collectors.joining(", ")));
        System.out.println("  - Active in Custody : " + partitionedByResolved.get(false).stream().map(FoundItem::id).collect(Collectors.joining(", ")));

        // 3. Valuation Summary per Lost Category (summarizingDouble)
        Map<String, DoubleSummaryStatistics> valueByCategory = lostReports.stream()
                .collect(Collectors.groupingBy(
                        LostReport::category,
                        TreeMap::new,
                        Collectors.summarizingDouble(LostReport::estimatedValue)
                ));

        System.out.println("\n[3] LOST ITEM VALUATION SUMMARY BY CATEGORY (Collectors.summarizingDouble):");
        valueByCategory.forEach((cat, stats) ->
                System.out.printf("  - %-22s : count=%d, sum=$%.2f, avg=$%.2f, max=$%.2f%n",
                        cat, stats.getCount(), stats.getSum(), stats.getAverage(), stats.getMax()));

        // 4. Top 3 Campus Hotspot Locations
        List<Map.Entry<String, Long>> top3Locations = foundItems.stream()
                .collect(Collectors.groupingBy(FoundItem::location, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(3)
                .toList();

        System.out.println("\n[4] TOP 3 CAMPUS HOTSPOT LOCATIONS:");
        top3Locations.forEach(e -> System.out.printf("  - %-22s : %d item(s)%n", e.getKey(), e.getValue()));

        // 5. Recovery Rate & Expiry Metrics using Streams
        long handedOverCount = foundItems.stream()
                .filter(item -> "HANDED_OVER".equals(item.status()))
                .count();
        double recoveryRate = foundItems.isEmpty() ? 0.0 : (handedOverCount * 100.0) / foundItems.size();
        boolean anyExpired = foundItems.stream().anyMatch(item -> item.daysInCustody(today) >= 60);

        String activeLockersJoined = foundItems.stream()
                .filter(item -> !item.isResolved())
                .map(FoundItem::custodyLocker)
                .distinct()
                .sorted()
                .collect(Collectors.joining(", "));

        Map<String, String> itemCatalogMap = foundItems.stream()
                .collect(Collectors.toMap(FoundItem::id, FoundItem::title, (a, b) -> a, LinkedHashMap::new));

        System.out.println("\n[5] RECOVERY RATE, JOINING & TOMAP SUMMARY:");
        System.out.printf("  - Recovery Rate       : %.1f%% (%d/%d handed over)%n",
                recoveryRate, handedOverCount, foundItems.size());
        System.out.println("  - Any 60+ day item?   : " + anyExpired);
        System.out.println("  - Active Lockers      : " + activeLockersJoined);
        System.out.println("  - Item Lookup Entries : " + itemCatalogMap.size());
        System.out.println("===============================================================================");
    }
}
