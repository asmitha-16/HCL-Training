# Day 16: Concurrency Essentials — `Callable`, `Future` & `CompletableFuture`

## Project: Campus Lost and Found Portal (JFS-40)
**Curriculum Module:** Module 2 (Modern Java — Concurrency Essentials)  
**Deliverables:** `PriceAggregator.java`, `CampusConcurrencyApp.java`, Refactored Concept Hook Async Pipelines (`LostAndFoundService.java`, `NotificationService.java`, `MatchingEngineService.java`), `README.md`  
**Location:** `Daily Task/day-16/`

---

## 1. Key Concepts Covered

1. **Threads vs Executors:** Raw `new Thread(...)` creates unmanaged OS threads with no reuse or lifecycle control; `ExecutorService` (`Executors.newFixedThreadPool`) reuses worker threads, bounds concurrency, and decouples task submission from execution.
2. **`Runnable` vs `Callable`:**
   - `Runnable.run()` returns `void` and cannot throw checked exceptions.
   - `Callable<V>.call()` returns a typed result `V` and can throw checked exceptions.
3. **`Future.get()` Blocking:** Calling `future.get()` blocks the calling thread until the background computation finishes, making composition awkward without callbacks.
4. **`CompletableFuture` Pipeline:**
   - `supplyAsync(supplier, executor)` for non-blocking I/O work.
   - `thenApply(fn)` to transform results cleanly without blocking.
   - `thenCombine(other, biFn)` to merge two independent futures.
   - `CompletableFuture.allOf(...)` to fan out and await multiple async tasks in parallel.
   - `exceptionally(fn)` to recover from individual task failures without crashing the batch.
5. **When Async Helps vs When It Doesn't:**
   - **Helps (I/O-bound):** Network calls, database queries, external notification gateways (e.g., 3 slow suppliers taking 1.2–1.8 s each).
   - **Doesn't Help (tiny CPU-bound):** Small in-memory arithmetic loops where thread-pool scheduling overhead outweighs the computation itself.

---

## 2. Price Aggregator Timing Comparison (`PriceAggregator.java`)

| Execution Strategy | Behaviour on 3 Slow Suppliers (1.2s–1.8s) | Measured Elapsed Time | Speedup | Failure Handling |
|:---|:---|---:|---:|:---|
| **1. Sequential** | Runs one supplier after another | 4,431 ms | 1.00x | Crashes on failure |
| **2. `ExecutorService` + `Callable`** | Runs in 3-thread pool; blocks on `Future.get()` | 1,804 ms | 2.46x | Throws `ExecutionException` |
| **3. `CompletableFuture.allOf`** | Non-blocking pipeline (`supplyAsync` $\rightarrow$ `thenApply` $\rightarrow$ `thenCombine`) | 1,539 ms | 2.88x | `Supplier-Beta` 503 failure recovered via `exceptionally` |

Tiny CPU-bound loop (`n = 10,000` sum of squares): Sequential `327 us` vs Async `4,717 us` — proving async overhead hurts tiny CPU tasks.

---

## 3. Concept Hook Implementation in Campus Lost & Found (JFS-40)

- [`campus/.../LostAndFoundService.java`](../../campus/src/main/java/com/campus/lostandfound/service/LostAndFoundService.java):
  - `findMatchesAsync(...)` & `checkParallelAvailabilityAsync(...)` evaluate candidate matches across multiple lost reports concurrently via `CompletableFuture.allOf` + `exceptionally`.
  - `sendBulkNotificationsAsync(...)` dispatches parallel alerts and isolates invalid/failing channels via `exceptionally`.
- [`Project/.../NotificationService.java`](../../Project/src/main/java/com/campus/lostandfound/notification/service/NotificationService.java):
  - `sendBulkNotificationsAsync(List<BulkNotificationRequest>)` dispatches bulk notifications in parallel via `CompletableFuture.supplyAsync`, `thenApply`, `allOf`, and `exceptionally`.
- [`Project/.../MatchingEngineService.java`](../../Project/src/main/java/com/campus/lostandfound/item/matching/service/MatchingEngineService.java):
  - `findMatchesAcrossReportsAsync(...)` aggregates multi-report match scans with `CompletableFuture.allOf` + `thenCombine` + `exceptionally`.

---

## 4. How to Compile and Run

```bash
javac -encoding UTF-8 -d bin PriceAggregator.java CampusConcurrencyApp.java
java -cp bin PriceAggregator
java -cp bin CampusConcurrencyApp
```
