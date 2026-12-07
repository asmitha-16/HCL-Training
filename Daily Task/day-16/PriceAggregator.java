import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.*;

/**
 * PriceAggregator.java
 *
 * Day 16 Hands-on Lab: Concurrency Essentials
 * -----------------------------------------------------------------------------
 * Demonstrates:
 * 1. Threads vs Executors (ExecutorService fixed thread pool vs raw Threads)
 * 2. Runnable vs Callable (returning typed SupplierQuote + checked exceptions)
 * 3. Blocking Future.get() with ExecutorService + Callable
 * 4. CompletableFuture: supplyAsync, thenApply, thenCombine, allOf, exceptionally
 * 5. Price Aggregator: 3 simulated slow suppliers (sleep 1-2 s) fetched:
 *      (a) Sequentially
 *      (b) Via ExecutorService + Callable + Future.get()
 *      (c) Via CompletableFuture.allOf (with 1 supplier failing, handled via exceptionally)
 *    and prints a timing comparison.
 * 6. When async helps (blocking I/O) vs when it doesn't (tiny CPU-bound work).
 * -----------------------------------------------------------------------------
 */
public class PriceAggregator {

    private static final double GST_RATE = 0.18;

    public record SupplierQuote(
            String supplierName,
            String itemName,
            double basePriceInr,
            double finalPriceWithTaxInr,
            long latencyMs,
            String status
    ) {
        public boolean isAvailable() {
            return "OK".equals(status);
        }
    }

    public record AggregatedComparison(
            List<SupplierQuote> quotes,
            SupplierQuote bestQuote,
            double priceSpreadInr,
            long totalElapsedMs
    ) {}

    public static void main(String[] args) throws Exception {
        System.out.println("===============================================================================");
        System.out.println("   DAY 16: CONCURRENCY ESSENTIALS — PRICE AGGREGATOR & TIMING COMPARISON       ");
        System.out.println("===============================================================================");

        String targetItem = "Campus Security RFID Smart Locker Kit";

        // 0. Briefly contrast Runnable (fire-and-forget) vs Callable (returns value)
        demonstrateRunnableVsCallable();

        // 1. Sequential execution (~1200 + 1800 + 1400 = ~4400 ms)
        System.out.println("\n[1] SEQUENTIAL FETCH (3 slow suppliers, 1.2s - 1.8s each)...");
        AggregatedComparison seqResult = fetchSequentially(targetItem);
        printComparison("Sequential", seqResult);

        // 2. ExecutorService + Callable + Future.get() (~max(1200, 1800, 1400) = ~1800 ms)
        System.out.println("\n[2] EXECUTOR SERVICE + CALLABLE + FUTURE.GET()...");
        AggregatedComparison execResult = fetchWithExecutorCallable(targetItem);
        printComparison("ExecutorService + Callable", execResult);

        // 3. CompletableFuture.allOf + supplyAsync + thenApply + thenCombine + exceptionally
        System.out.println("\n[3] COMPLETABLEFUTURE.ALLOF (1 supplier fails -> handled via exceptionally)...");
        AggregatedComparison cfResult = fetchWithCompletableFutureAllOf(targetItem, true);
        printComparison("CompletableFuture.allOf (Resilient)", cfResult);

        // 4. Side-by-side Timing Comparison
        printTimingComparison(seqResult.totalElapsedMs(), execResult.totalElapsedMs(), cfResult.totalElapsedMs());

        // 5. When Async Helps (I/O) vs When It Doesn't (tiny CPU-bound arithmetic)
        demonstrateWhenAsyncDoesNotHelp();
    }

    private static void demonstrateRunnableVsCallable() throws Exception {
        ExecutorService single = Executors.newSingleThreadExecutor();
        try {
            Runnable auditTask = () -> System.out.println("  [Runnable]  Logging price audit start on thread: "
                    + Thread.currentThread().getName());
            Callable<String> healthCheckTask = () -> {
                Thread.sleep(50);
                return "Supplier Gateway Healthy (" + Thread.currentThread().getName() + ")";
            };

            System.out.println("\n[0] THREADS VS EXECUTORS & RUNNABLE VS CALLABLE:");
            Future<?> runnableFuture = single.submit(auditTask);
            runnableFuture.get(); // Returns null for Runnable

            Future<String> callableFuture = single.submit(healthCheckTask);
            String health = callableFuture.get(); // Blocks until Callable returns typed value
            System.out.println("  [Callable]  Future.get() returned -> " + health);
        } finally {
            single.shutdown();
        }
    }

    public static AggregatedComparison fetchSequentially(String itemName) {
        Instant start = Instant.now();
        List<SupplierQuote> quotes = List.of(
                applyGstTax(simulateSupplierCall("Supplier-Alpha", itemName, 1200, 14_500.00, false)),
                applyGstTax(simulateSupplierCall("Supplier-Beta", itemName, 1800, 13_800.00, false)),
                applyGstTax(simulateSupplierCall("Supplier-Gamma", itemName, 1400, 15_200.00, false))
        );
        long elapsedMs = Duration.between(start, Instant.now()).toMillis();
        return summarize(quotes, elapsedMs);
    }

    public static AggregatedComparison fetchWithExecutorCallable(String itemName)
            throws InterruptedException, ExecutionException {
        Instant start = Instant.now();
        ExecutorService executor = Executors.newFixedThreadPool(3);
        try {
            List<Callable<SupplierQuote>> tasks = List.of(
                    () -> applyGstTax(simulateSupplierCall("Supplier-Alpha", itemName, 1200, 14_500.00, false)),
                    () -> applyGstTax(simulateSupplierCall("Supplier-Beta", itemName, 1800, 13_800.00, false)),
                    () -> applyGstTax(simulateSupplierCall("Supplier-Gamma", itemName, 1400, 15_200.00, false))
            );

            // Submit all Callables concurrently, then block on Future.get()
            List<Future<SupplierQuote>> futures = new ArrayList<>();
            for (Callable<SupplierQuote> task : tasks) {
                futures.add(executor.submit(task));
            }

            List<SupplierQuote> quotes = new ArrayList<>();
            for (Future<SupplierQuote> future : futures) {
                quotes.add(future.get()); // Blocking get()
            }

            long elapsedMs = Duration.between(start, Instant.now()).toMillis();
            return summarize(quotes, elapsedMs);
        } finally {
            executor.shutdown();
        }
    }

    public static AggregatedComparison fetchWithCompletableFutureAllOf(String itemName, boolean simulateBetaFailure) {
        Instant start = Instant.now();
        ExecutorService ioPool = Executors.newFixedThreadPool(3);
        try {
            CompletableFuture<SupplierQuote> alphaFuture = CompletableFuture
                    .supplyAsync(() -> simulateSupplierCall("Supplier-Alpha", itemName, 1200, 14_500.00, false), ioPool)
                    .thenApply(PriceAggregator::applyGstTax)
                    .exceptionally(ex -> fallbackQuote("Supplier-Alpha", itemName, ex));

            CompletableFuture<SupplierQuote> betaFuture = CompletableFuture
                    .supplyAsync(() -> simulateSupplierCall("Supplier-Beta", itemName, 1500, 13_800.00, simulateBetaFailure), ioPool)
                    .thenApply(PriceAggregator::applyGstTax)
                    .exceptionally(ex -> fallbackQuote("Supplier-Beta", itemName, ex));

            CompletableFuture<SupplierQuote> gammaFuture = CompletableFuture
                    .supplyAsync(() -> simulateSupplierCall("Supplier-Gamma", itemName, 1400, 15_200.00, false), ioPool)
                    .thenApply(PriceAggregator::applyGstTax)
                    .exceptionally(ex -> fallbackQuote("Supplier-Gamma", itemName, ex));

            // Demonstrate thenCombine between Alpha and Gamma while Beta runs
            CompletableFuture<String> pairComparisonFuture = alphaFuture.thenCombine(gammaFuture,
                    (alpha, gamma) -> String.format("Alpha-vs-Gamma spread: INR %.2f",
                            Math.abs(alpha.finalPriceWithTaxInr() - gamma.finalPriceWithTaxInr())));

            // Coordinate all 3 futures without blocking intermediate steps
            CompletableFuture<Void> allDone = CompletableFuture.allOf(alphaFuture, betaFuture, gammaFuture, pairComparisonFuture);
            allDone.join();

            System.out.println("  [thenCombine] " + pairComparisonFuture.join());

            List<SupplierQuote> quotes = List.of(alphaFuture.join(), betaFuture.join(), gammaFuture.join());
            long elapsedMs = Duration.between(start, Instant.now()).toMillis();
            return summarize(quotes, elapsedMs);
        } finally {
            ioPool.shutdown();
        }
    }

    private static SupplierQuote simulateSupplierCall(
            String supplier, String itemName, long delayMs, double price, boolean shouldFail) {
        Instant t0 = Instant.now();
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while calling " + supplier, e);
        }
        if (shouldFail) {
            throw new RuntimeException("503 Service Unavailable from " + supplier + " after " + delayMs + " ms");
        }
        long actualMs = Duration.between(t0, Instant.now()).toMillis();
        return new SupplierQuote(supplier, itemName, price, price, actualMs, "OK");
    }

    private static SupplierQuote applyGstTax(SupplierQuote raw) {
        double withTax = Math.round(raw.basePriceInr() * (1.0 + GST_RATE) * 100.0) / 100.0;
        return new SupplierQuote(raw.supplierName(), raw.itemName(), raw.basePriceInr(), withTax, raw.latencyMs(), raw.status());
    }

    private static SupplierQuote fallbackQuote(String supplier, String itemName, Throwable ex) {
        Throwable cause = ex instanceof CompletionException && ex.getCause() != null ? ex.getCause() : ex;
        System.out.println("  [exceptionally] Recovered from " + supplier + " failure -> " + cause.getMessage());
        return new SupplierQuote(supplier, itemName, 0.0, 0.0, 0L, "FALLBACK_UNAVAILABLE");
    }

    private static AggregatedComparison summarize(List<SupplierQuote> quotes, long elapsedMs) {
        List<SupplierQuote> available = quotes.stream()
                .filter(SupplierQuote::isAvailable)
                .sorted(Comparator.comparingDouble(SupplierQuote::finalPriceWithTaxInr))
                .toList();

        SupplierQuote best = available.isEmpty() ? null : available.get(0);
        double spread = available.size() >= 2
                ? available.get(available.size() - 1).finalPriceWithTaxInr() - available.get(0).finalPriceWithTaxInr()
                : 0.0;
        return new AggregatedComparison(quotes, best, spread, elapsedMs);
    }

    private static void printComparison(String label, AggregatedComparison result) {
        for (SupplierQuote q : result.quotes()) {
            if (q.isAvailable()) {
                System.out.printf("  - %-15s | Base: INR %8.2f | Incl 18%% GST: INR %8.2f | Latency: %4d ms | %s%n",
                        q.supplierName(), q.basePriceInr(), q.finalPriceWithTaxInr(), q.latencyMs(), q.status());
            } else {
                System.out.printf("  - %-15s | Unavailable (Fallback handled safely) | Status: %s%n",
                        q.supplierName(), q.status());
            }
        }
        if (result.bestQuote() != null) {
            System.out.printf("  => Best Quote (%s): %s at INR %.2f | Total Elapsed: %d ms%n",
                    label, result.bestQuote().supplierName(), result.bestQuote().finalPriceWithTaxInr(), result.totalElapsedMs());
        }
    }

    private static void printTimingComparison(long seqMs, long execMs, long cfMs) {
        double execSpeedup = execMs > 0 ? (double) seqMs / execMs : 0.0;
        double cfSpeedup = cfMs > 0 ? (double) seqMs / cfMs : 0.0;

        System.out.println("\n-------------------------------------------------------------------------------");
        System.out.println("  TIMING COMPARISON (3 Simulated I/O Suppliers)");
        System.out.println("-------------------------------------------------------------------------------");
        System.out.printf("  %-38s : %5d ms  (1.00x baseline)%n", "1. Sequential Calls", seqMs);
        System.out.printf("  %-38s : %5d ms  (%.2fx faster)%n", "2. ExecutorService + Callable", execMs, execSpeedup);
        System.out.printf("  %-38s : %5d ms  (%.2fx faster, failure safe)%n", "3. CompletableFuture.allOf", cfMs, cfSpeedup);
        System.out.println("-------------------------------------------------------------------------------");
    }

    private static void demonstrateWhenAsyncDoesNotHelp() {
        System.out.println("\n[4] WHEN ASYNC HELPS VS WHEN IT DOESN'T (Tiny CPU-bound task):");
        int iterations = 10_000;

        long seqStart = System.nanoTime();
        long seqSum = 0;
        for (int i = 1; i <= iterations; i++) {
            seqSum += (long) i * i;
        }
        long seqMicros = (System.nanoTime() - seqStart) / 1_000;

        long asyncStart = System.nanoTime();
        CompletableFuture<Long> f1 = CompletableFuture.supplyAsync(() -> {
            long s = 0;
            for (int i = 1; i <= iterations / 2; i++) s += (long) i * i;
            return s;
        });
        CompletableFuture<Long> f2 = CompletableFuture.supplyAsync(() -> {
            long s = 0;
            for (int i = (iterations / 2) + 1; i <= iterations; i++) s += (long) i * i;
            return s;
        });
        long asyncSum = f1.thenCombine(f2, Long::sum).join();
        long asyncMicros = (System.nanoTime() - asyncStart) / 1_000;

        System.out.printf("  - Tiny CPU Sum (n=10k) Sequential : %6d us (sum=%d)%n", seqMicros, seqSum);
        System.out.printf("  - Tiny CPU Sum (n=10k) Async      : %6d us (sum=%d)%n", asyncMicros, asyncSum);
        System.out.println("  -> Takeaway: Async excels for blocking I/O (HTTP, DB, mail); thread scheduling");
        System.out.println("     overhead hurts tiny in-memory CPU loops.");
        System.out.println("===============================================================================");
    }
}
