# Day 17: Java 9–21 Features, Immutable Collections & Modern APIs

## Project: Campus Lost and Found Portal (JFS-40)
**Curriculum Module:** Module 2 (Modern Java — Java 9–21 Key Features & Modern APIs)  
**Deliverables:** `ModernJavaLab.java`, `CampusModernJavaApp.java`, Refactored Project Records/Sealed Statuses/Text Blocks, `README.md`  
**Location:** `Daily Task/day-17/`

---

## 1. Key Concepts Covered

1. **Records & Compact Constructors:** Immutable data carriers (`Circle`, `Rectangle`, `Triangle`, `MatchResult`, `AnalyticsReport`) with compact constructor validation guards.
2. **Sealed Interfaces (`permits`) & Exhaustive Pattern-Matching `switch`:** `sealed interface Shape permits Circle, Rectangle, Triangle` and `ItemStatus` / `ClaimStatus` modeling closed domain state hierarchies with compiler-checked `switch` expressions.
3. **Pattern Matching for `instanceof`:** Guarded type narrowing (`if (shape instanceof Rectangle r && ...)`).
4. **Text Blocks (`"""..."""`):** Multi-line formatted invoice emails and Campus Lost & Found notification templates without fragile string concatenation.
5. **`var` Guidelines:** Local variable type inference when the RHS makes the type obvious (e.g., `var shapes = List.<Shape>of(...)`), avoiding `var` where readability suffers.
6. **Immutable Collections (`List.of()`, `Set.of()`, `Map.of()`):** Unmodifiable factory collections throwing `UnsupportedOperationException` on mutation attempts.
7. **Modern `String` Methods:** `.strip()` (Unicode-aware trim), `.isBlank()`, `.lines()`, and `.repeat()`.

---

## 2. Refactored Campus Lost & Found Project (`campus/` & `Project/`)

- **DTO-like Classes Converted to `record`s:**
  - [`campus/.../MatchResult.java`](../../campus/src/main/java/com/campus/lostandfound/strategy/MatchResult.java): Converted to `record MatchResult(FoundItem foundItem, double score, String strategyUsed)` with compact constructor bounds validation (`0.0 <= score <= 1.0`).
  - [`campus/.../LostAndFoundService.java`](../../campus/src/main/java/com/campus/lostandfound/service/LostAndFoundService.java): Converted `AnalyticsReport` static DTO class to `record AnalyticsReport(...)`.
- **Sealed Status Hierarchies + `switch` Expressions:**
  - [`campus/.../ItemStatus.java`](../../campus/src/main/java/com/campus/lostandfound/model/status/ItemStatus.java): `sealed interface ItemStatus` with `LifecyclePhase` enum and `switch` expressions (`code()`, `displayLabel()`, `isLockedForClaims()`, `nextStepHint()`, `fromCode()`), integrated into `FoundItem`, `LostItem`, and `Claim`.
  - [`Project/.../ClaimStatus.java`](../../Project/src/main/java/com/campus/lostandfound/common/status/ClaimStatus.java): `sealed interface ClaimStatus` with `ClaimPhase` enum and `switch` expressions for transition rules (`canTransitionTo`, `isTerminal`, `displayName`), integrated into `Project/.../Claim.java`.
- **Text Block Notification Templates:**
  - [`campus/.../NotificationTemplateService.java`](../../campus/src/main/java/com/campus/lostandfound/service/NotificationTemplateService.java)
  - [`Project/.../NotificationTemplates.java`](../../Project/src/main/java/com/campus/lostandfound/notification/service/NotificationTemplates.java) wired into `ClaimService`, `HandoverService`, and `MatchingEngineService`.
- **Immutable `List.of()` & Modern String Sanitization:**
  - [`campus/.../Constants.java`](../../campus/src/main/java/com/campus/lostandfound/constant/Constants.java) migrated `CATEGORIES`, `LOCATIONS`, and `CUSTODY_LOCKERS` to `List.of(...)`; validation across models uses `.strip()` and `.isBlank()`.

---

## 3. How to Compile and Run

```bash
javac -encoding UTF-8 -d bin ModernJavaLab.java CampusModernJavaApp.java
java -cp bin ModernJavaLab
java -cp bin CampusModernJavaApp
```
