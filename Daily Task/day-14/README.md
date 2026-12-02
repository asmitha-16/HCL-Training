# Day 14: Streams API, Collectors & Parallel Streams Awareness

## Project: Campus Lost and Found Portal (JFS-40)
**Curriculum Module:** Module 2 (Modern Java — Streams API)  
**Deliverables:** `SalesAnalytics.java`, `CampusStreamsReportApp.java`, Refactored Project Reports (`StatisticsService.java`, `ItemExpiryService.java`, `LostAndFoundService.java`), `README.md`  
**Location:** `Daily Task/day-14/`

---

## 1. Executive Summary

Day 14 transitions data aggregation and reporting pipelines to the **Java Streams API** and **`Collectors` API** with **zero external mutation inside streams**:

1. **Stream Creation:** `Collection.stream()`, `Stream.of()`, `Arrays.stream()`, `IntStream.rangeClosed()`.
2. **Intermediate & Terminal Operations:** `filter`, `map`, `flatMap`, `sorted`, `distinct`, `limit`, `reduce`, `collect`, `count`, `anyMatch`.
3. **Collectors API:**
   - `Collectors.groupingBy` + `Collectors.summingDouble` / `Collectors.counting()`
   - `Collectors.partitioningBy`
   - `Collectors.toMap` (with merge function and map supplier)
   - `Collectors.joining`
   - `Collectors.summarizingDouble` / `Collectors.summarizingInt`
4. **Laziness & Short-Circuiting:** Intermediate operations execute only when a terminal operation runs, and `.limit()` / `.anyMatch()` stop processing early.
5. **Parallel Streams Awareness:** Benchmarked sequential vs parallel execution on a CPU-heavy `map` across 1,000 orders and documented when parallelism helps vs hurts.

---

## 2. SalesAnalytics.java Requirements Matrix (1,000 Orders)

| Requirement | Stream Pipeline / Collector |
|:---|:---|
| **Revenue by category** | `orders.stream().filter(...).flatMap(o -> o.items().stream()).collect(Collectors.groupingBy(OrderItem::category, Collectors.summingDouble(OrderItem::lineTotal)))` |
| **Top 3 customers** | `groupingBy(customer, summingDouble(Order::totalAmount))` $\rightarrow$ `.entrySet().stream().sorted(...reversed()).limit(3)` |
| **Orders partitioned by status** | `Collectors.partitioningBy(o -> "DELIVERED".equals(o.status()))` + `Collectors.groupingBy(Order::status, Collectors.counting())` |
| **Average basket size** | `Collectors.summarizingDouble(Order::totalAmount)` & `Collectors.summarizingInt(Order::totalUnits)` |
| **Comma-joined product list** | `flatMap` $\rightarrow$ `map(OrderItem::productName)` $\rightarrow$ `distinct()` $\rightarrow$ `sorted()` $\rightarrow$ `Collectors.joining(", ")` |
| **Sequential vs Parallel timing** | `orders.stream()` vs `orders.parallelStream()` over a CPU-heavy `mapToDouble` workload |

---

## 3. Refactored Campus Lost & Found Reports

- [`Project/.../StatisticsService.java`](../../Project/src/main/java/com/campus/lostandfound/claim/service/StatisticsService.java): Eliminated imperative turnaround loop; all metrics (`foundByCategory`, `lostByCategory`, `itemsByLocation`, `averageTurnaroundDays`, `partitionFoundItemsByResolution`, `getClaimsCountByStatus`, `getTopCampusLocations`, `getActiveCategoriesSummary`, `getTurnaroundStatistics`) use Streams + `Collectors`.
- [`Project/.../ItemExpiryService.java`](../../Project/src/main/java/com/campus/lostandfound/item/service/ItemExpiryService.java): Rewrote 60-day expiry scan with Streams + `Collectors.groupingBy` / `partitioningBy` with zero external mutation.
- [`campus/.../LostAndFoundService.java`](../../campus/src/main/java/com/campus/lostandfound/service/LostAndFoundService.java): Rewrote `generateAnalyticsReport()`, `scanAndBatchExpiredItems()`, `findMatches()`, and added Stream-based category, location, valuation, top-reporter, and custody-partition reports.

---

## 4. How to Compile and Run

```bash
javac -encoding UTF-8 -d bin SalesAnalytics.java CampusStreamsReportApp.java
java -cp bin SalesAnalytics
java -cp bin CampusStreamsReportApp
```
