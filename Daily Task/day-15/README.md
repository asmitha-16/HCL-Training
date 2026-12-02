# Day 15: Optional Class Patterns & java.time API

## Project: Campus Lost and Found Portal (JFS-40)
**Curriculum Module:** Module 2 (Modern Java — Optional & Date/Time)  
**Deliverables:** `SubscriptionCalculator.java`, `CampusOptionalDateTimeApp.java`, Refactored Project Lookups & `java.time` Dates, `README.md`  
**Location:** `Daily Task/day-15/`

---

## 1. Executive Summary

Day 15 eliminates `null`-returning lookup methods and legacy date handling across both the standalone drill and the **Campus Lost & Found Portal (JFS-40)**:

1. **Optional Patterns:** `Optional.of()`, `Optional.ofNullable()`, `Optional.empty()`, `.map()`, `.flatMap()`, `.filter()`, `.orElse()`, `.orElseGet()`, and `.orElseThrow()` with custom exceptions.
2. **When NOT to Use Optional:** Avoid `Optional` on entity fields, method parameters, or wrapping collections (return empty collections instead).
3. **`java.time` API:** `LocalDate`, `LocalDateTime`, `ZonedDateTime`, `Instant`, `Period`, `Duration`, `ChronoUnit`, and `DateTimeFormatter` for expiry calculation, days remaining, grace windows, and `Asia/Kolkata` (IST) $\leftrightarrow$ `UTC` conversions.
4. **Zero `null` Returns & Zero `java.util.Date`:** Every `findById` / lookup method in the project returns `Optional<T>`, and all date/time fields use `java.time`.

---

## 2. Refactored Project Lookups (`findById` $\rightarrow$ `Optional<T>`)

- [`campus/.../CampusDataStore.java`](../../campus/src/main/java/com/campus/lostandfound/store/CampusDataStore.java):
  - `findFoundItemById(String id)` $\rightarrow$ `Optional<FoundItem>`
  - `findLostItemById(String id)` $\rightarrow$ `Optional<LostItem>`
  - `findClaimById(String id)` $\rightarrow$ `Optional<Claim>`
  - `findUserByUsername(String username)` $\rightarrow$ `Optional<User>`
- [`campus/.../LostAndFoundService.java`](../../campus/src/main/java/com/campus/lostandfound/service/LostAndFoundService.java):
  - All service lookups consume `Optional` with `.orElseThrow(() -> new ItemNotFoundException(...))`.
  - Added `java.time` custody expiry days remaining and IST/UTC timestamp formatting helpers.
- [`Project/.../ApiRouter.java`](../../Project/src/main/java/com/campus/lostandfound/web/ApiRouter.java):
  - `extractQueryParam(...)` refactored from `return null` to `Optional<String>`.
- [`Project/.../MatchingEngineService.java`](../../Project/src/main/java/com/campus/lostandfound/item/matching/service/MatchingEngineService.java), [`NotificationService.java`](../../Project/src/main/java/com/campus/lostandfound/notification/service/NotificationService.java), and [`AuditTrailService.java`](../../Project/src/main/java/com/campus/lostandfound/claim/audit/AuditTrailService.java):
  - Added `Optional` `getSuggestionById`, `getNotificationById`, and `getEntryById` lookups.

---

## 3. How to Compile and Run

```bash
javac -encoding UTF-8 -d bin SubscriptionCalculator.java CampusOptionalDateTimeApp.java
java -cp bin SubscriptionCalculator
java -cp bin CampusOptionalDateTimeApp
```
