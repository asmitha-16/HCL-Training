import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * SalesAnalytics.java
 *
 * Day 14 Deliverable: Streams API, Collectors & Parallel Streams Awareness
 * -----------------------------------------------------------------------------
 * Demonstrates:
 * 1. Stream creation (Collection.stream(), Stream.of(), Arrays.stream(), IntStream.rangeClosed()).
 * 2. Intermediate & terminal operations (filter, map, flatMap, sorted, distinct, limit, reduce, count, anyMatch).
 * 3. Collectors API (groupingBy + summingDouble, partitioningBy, toMap, joining, summarizingDouble).
 * 4. Analytics over 1,000 generated orders with ZERO external mutation inside streams:
 *    - Revenue by category (groupingBy + summingDouble)
 *    - Top 3 customers by total spend
 *    - Orders partitioned by status (DELIVERED vs non-DELIVERED)
 *    - Average basket size (monetary value and items per order via summarizing)
 *    - Comma-joined distinct product list (Collectors.joining)
 * 5. Stream laziness & short-circuiting demonstration.
 * 6. Sequential vs Parallel stream benchmark for a CPU-heavy map transformation.
 * -----------------------------------------------------------------------------
 */
public class SalesAnalytics {

    public record OrderItem(String productName, String category, int quantity, double unitPrice) {
        public double lineTotal() {
            return quantity * unitPrice;
        }
    }

    public record Order(
            String orderId,
            String customerId,
            String customerName,
            String status,
            LocalDate orderDate,
            List<OrderItem> items
    ) {
        public double totalAmount() {
            return items.stream().mapToDouble(OrderItem::lineTotal).sum();
        }

        public int totalUnits() {
            return items.stream().mapToInt(OrderItem::quantity).sum();
        }
    }

    public static void main(String[] args) {
        System.out.println("===============================================================================");
        System.out.println("       SALES ANALYTICS ENGINE — JAVA STREAMS & COLLECTORS (DAY 14)             ");
        System.out.println("===============================================================================");

        // 1. Stream Creation Patterns
        demonstrateStreamCreation();

        // 2. Generate 1,000 Orders deterministically using IntStream (no external mutation)
        List<Order> orders = generateOrders(1_000);
        System.out.printf("%nGenerated %,d orders for analytics processing.%n", orders.size());

        // 3. Revenue by Category (groupingBy + summingDouble)
        Map<String, Double> revenueByCategory = orders.stream()
                .filter(o -> !"CANCELLED".equals(o.status()))
                .flatMap(o -> o.items().stream())
                .collect(Collectors.groupingBy(
                        OrderItem::category,
                        TreeMap::new,
                        Collectors.summingDouble(OrderItem::lineTotal)
                ));

        System.out.println("\n[1] REVENUE BY CATEGORY (flatMap + groupingBy + summingDouble):");
        revenueByCategory.forEach((cat, rev) ->
                System.out.printf("  - %-16s : $%,12.2f%n", cat, rev));

        // 4. Top 3 Customers by Spend
        List<Map.Entry<String, Double>> top3Customers = orders.stream()
                .filter(o -> !"CANCELLED".equals(o.status()))
                .collect(Collectors.groupingBy(
                        o -> o.customerId() + " (" + o.customerName() + ")",
                        Collectors.summingDouble(Order::totalAmount)
                ))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(3)
                .collect(Collectors.toList());

        System.out.println("\n[2] TOP 3 CUSTOMERS BY TOTAL SPEND (groupingBy + sorted + limit):");
        IntStream.range(0, top3Customers.size()).forEach(idx -> {
            Map.Entry<String, Double> entry = top3Customers.get(idx);
            System.out.printf("  #%d %-28s : $%,10.2f%n", idx + 1, entry.getKey(), entry.getValue());
        });

        // 5. Orders Partitioned by Status (DELIVERED vs PENDING/CANCELLED)
        Map<Boolean, List<Order>> partitionedByDelivered = orders.stream()
                .collect(Collectors.partitioningBy(o -> "DELIVERED".equals(o.status())));

        Map<String, Long> countsByStatus = orders.stream()
                .collect(Collectors.groupingBy(Order::status, TreeMap::new, Collectors.counting()));

        System.out.println("\n[3] ORDERS PARTITIONED BY STATUS (partitioningBy + groupingBy):");
        System.out.println("  - DELIVERED orders     : " + partitionedByDelivered.get(true).size());
        System.out.println("  - Non-DELIVERED orders : " + partitionedByDelivered.get(false).size());
        System.out.println("  - Breakdown by status  : " + countsByStatus);

        // 6. Average Basket Size (summarizingDouble & summarizingInt)
        DoubleSummaryStatistics basketValueStats = orders.stream()
                .collect(Collectors.summarizingDouble(Order::totalAmount));

        IntSummaryStatistics basketUnitStats = orders.stream()
                .collect(Collectors.summarizingInt(Order::totalUnits));

        double totalRevenueViaReduce = orders.stream()
                .map(Order::totalAmount)
                .reduce(0.0, Double::sum);

        System.out.println("\n[4] AVERAGE BASKET SIZE & SUMMARY (summarizingDouble / summarizingInt / reduce):");
        System.out.printf("  - Average Basket Value : $%,.2f (Min: $%,.2f | Max: $%,.2f)%n",
                basketValueStats.getAverage(), basketValueStats.getMin(), basketValueStats.getMax());
        System.out.printf("  - Average Basket Units : %.2f units/order (Total Units: %,d)%n",
                basketUnitStats.getAverage(), basketUnitStats.getSum());
        System.out.printf("  - Total Gross Revenue  : $%,.2f (verified via reduce)%n", totalRevenueViaReduce);

        // 7. Comma-Joined Distinct Product List
        String joinedProducts = orders.stream()
                .flatMap(o -> o.items().stream())
                .map(OrderItem::productName)
                .distinct()
                .sorted()
                .collect(Collectors.joining(", "));

        System.out.println("\n[5] COMMA-JOINED PRODUCT LIST (flatMap + distinct + sorted + Collectors.joining):");
        System.out.println("  " + joinedProducts);

        // 8. Collectors.toMap & Terminal checks (count, anyMatch)
        Map<String, Double> orderTotalLookup = orders.stream()
                .limit(5)
                .collect(Collectors.toMap(
                        Order::orderId,
                        Order::totalAmount,
                        Double::sum,
                        LinkedHashMap::new
                ));

        boolean hasHighValueOrder = orders.stream().anyMatch(o -> o.totalAmount() > 1500.0);
        long highValueOrderCount = orders.stream().filter(o -> o.totalAmount() > 1500.0).count();

        System.out.println("\n[6] COLLECTORS.TOMAP & TERMINAL CHECKS (anyMatch / count):");
        System.out.println("  - Sample Order Lookup Map : " + orderTotalLookup);
        System.out.println("  - Any order > $1,500?     : " + hasHighValueOrder + " (Count: " + highValueOrderCount + ")");

        // 9. Laziness & Short-Circuiting Demonstration
        demonstrateLaziness(orders);

        // 10. Sequential vs Parallel Stream Timing on CPU-Heavy Map
        benchmarkSequentialVsParallel(orders);

        System.out.println("===============================================================================");
    }

    private static void demonstrateStreamCreation() {
        Stream<String> fromValues = Stream.of("ELECTRONICS", "BOOKS", "HOME", "APPAREL");
        String[] statusArr = {"DELIVERED", "SHIPPED", "PENDING", "CANCELLED"};
        Stream<String> fromArray = Arrays.stream(statusArr);
        IntStream fromRange = IntStream.rangeClosed(1, 4);

        System.out.println("\n[0] STREAM CREATION PATTERNS:");
        System.out.println("  - Stream.of()     : " + fromValues.collect(Collectors.joining(" | ")));
        System.out.println("  - Arrays.stream() : " + fromArray.collect(Collectors.joining(" | ")));
        System.out.println("  - IntStream.range : " + fromRange.mapToObj(String::valueOf).collect(Collectors.joining(", ")));
    }

    private static void demonstrateLaziness(List<Order> orders) {
        System.out.println("\n[7] STREAM LAZINESS & SHORT-CIRCUITING:");
        List<String> trace = new ArrayList<>(); // used only to illustrate lazy evaluation order in demo
        Stream<String> lazyPipeline = orders.stream()
                .filter(o -> {
                    trace.add("filter:" + o.orderId());
                    return "DELIVERED".equals(o.status());
                })
                .map(o -> {
                    trace.add("map:" + o.orderId());
                    return o.orderId();
                })
                .limit(2);

        System.out.println("  - Operations executed BEFORE terminal operation : " + trace.size());
        List<String> firstTwoDelivered = lazyPipeline.collect(Collectors.toList());
        System.out.println("  - Operations executed AFTER .collect() limit(2) : " + trace.size()
                + " -> Result: " + firstTwoDelivered);
    }

    private static void benchmarkSequentialVsParallel(List<Order> orders) {
        System.out.println("\n[8] SEQUENTIAL VS PARALLEL STREAM TIMING (CPU-HEAVY MAP):");

        // Expand workload so CPU cost is clearly measurable while staying deterministic
        Function<Order, Double> cpuHeavyRiskScore = order -> {
            double acc = order.totalAmount();
            for (int i = 1; i <= 2_500; i++) {
                acc += Math.sin(acc * 0.001 + i) * Math.cos(i * 0.01);
            }
            return acc;
        };

        // Warm-up JIT
        orders.stream().limit(100).mapToDouble(cpuHeavyRiskScore::apply).sum();
        orders.parallelStream().limit(100).mapToDouble(cpuHeavyRiskScore::apply).sum();

        long seqStart = System.nanoTime();
        double seqResult = orders.stream()
                .mapToDouble(cpuHeavyRiskScore::apply)
                .sum();
        long seqMs = (System.nanoTime() - seqStart) / 1_000_000;

        long parStart = System.nanoTime();
        double parResult = orders.parallelStream()
                .mapToDouble(cpuHeavyRiskScore::apply)
                .sum();
        long parMs = (System.nanoTime() - parStart) / 1_000_000;

        System.out.printf("  - CPU Cores Available : %d%n", Runtime.getRuntime().availableProcessors());
        System.out.printf("  - Sequential Stream   : %d ms (checksum: %.2f)%n", seqMs, seqResult);
        System.out.printf("  - Parallel Stream     : %d ms (checksum: %.2f)%n", parMs, parResult);
        System.out.println("  - Parallel Awareness  : Helps for large, stateless, CPU-bound maps; hurts on small collections,");
        System.out.println("                          boxing overhead, blocking I/O, or order-dependent/stateful operations.");
    }

    private static List<Order> generateOrders(int count) {
        String[] categories = {"ELECTRONICS", "BOOKS", "APPAREL", "HOME_OFFICE", "FITNESS"};
        String[][] catalog = {
                {"Wireless Mouse", "ELECTRONICS", "29.99"},
                {"Mechanical Keyboard", "ELECTRONICS", "119.50"},
                {"USB-C Hub", "ELECTRONICS", "45.00"},
                {"Effective Java", "BOOKS", "49.99"},
                {"Clean Code", "BOOKS", "42.00"},
                {"Campus Hoodie", "APPAREL", "55.00"},
                {"Running Cap", "APPAREL", "22.50"},
                {"Desk Lamp", "HOME_OFFICE", "38.75"},
                {"Ergonomic Stand", "HOME_OFFICE", "64.00"},
                {"Insulated Flask", "FITNESS", "31.25"}
        };
        String[] statuses = {"DELIVERED", "DELIVERED", "DELIVERED", "SHIPPED", "PENDING", "CANCELLED"};
        String[] customerNames = {
                "Asmitha B", "Rahul Sharma", "Priya Nair", "Karthik R", "Sneha Patel",
                "Vikram S", "Divya M", "Arun Kumar", "Kavya D", "Nithish P",
                "Varsha C", "Kabilan D", "Santhiya S", "Pranav Hari", "Meera K"
        };

        Random rng = new Random(42L); // deterministic seed for reproducible analytics
        LocalDate baseDate = LocalDate.of(2026, 12, 2);

        return IntStream.rangeClosed(1, count)
                .mapToObj(i -> {
                    int custIdx = rng.nextInt(customerNames.length);
                    String customerId = String.format("CUST-%03d", custIdx + 1);
                    String status = statuses[rng.nextInt(statuses.length)];
                    int itemCount = 1 + rng.nextInt(4);
                    List<OrderItem> items = IntStream.range(0, itemCount)
                            .mapToObj(j -> {
                                String[] prod = catalog[rng.nextInt(catalog.length)];
                                int qty = 1 + rng.nextInt(3);
                                return new OrderItem(prod[0], prod[1], qty, Double.parseDouble(prod[2]));
                            })
                            .collect(Collectors.toList());

                    return new Order(
                            String.format("ORD-%04d", i),
                            customerId,
                            customerNames[custIdx],
                            status,
                            baseDate.minusDays(rng.nextInt(30)),
                            items
                    );
                })
                .collect(Collectors.toUnmodifiableList());
    }
}
