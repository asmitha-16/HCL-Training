# Campus Lost & Found Portal (JFS-40) — Spring Bean & Constructor Injection Plan

**Deliverable:** Project service/repository/strategy bean inventory and dependency wiring plan (Day 25).  
**Rule Enforced:** **100% Constructor Injection** across all Spring-managed beans (no `@Autowired` field injection, ensuring `final` immutable dependencies, fail-fast startup validation, circular dependency detection, and zero-Spring unit testing).

---

## 1. Why Constructor Injection Only?

| Criterion | Constructor Injection (`final` fields) | Field Injection (`@Autowired` on field) | Setter Injection |
| :--- | :--- | :--- | :--- |
| **Immutability** | Dependencies are `private final` | Mutable fields | Mutable fields |
| **Testability** | Plain `new Service(mockRepo)` in JUnit | Requires Spring or reflection | Error-prone partial init |
| **Required Guarantees** | Fails at compile/startup if missing | Allows partially constructed objects | Optional dependencies only |
| **Circular Dependency Check** | Detected immediately at context startup | Masked until runtime | Masked until runtime |

---

## 2. Campus Lost & Found Bean Inventory (`ApplicationContext`)

| Stereotype / Config | Bean Name / Class | Domain Module | Scope | Lifecycle / Annotations | Constructor-Injected Dependencies |
| :--- | :--- | :--- | :---: | :--- | :--- |
| `@Repository` | `LostReportRepository` | `item-service` | `singleton` | `@PostConstruct` (load/verify schema) | `JdbcTemplate` / `DataSource` |
| `@Repository` | `FoundItemRepository` | `item-service` | `singleton` | `@PostConstruct` | `JdbcTemplate` / `DataSource` |
| `@Repository` | `ClaimRepository` | `claim-service` | `singleton` | — | `JdbcTemplate` / `DataSource` |
| `@Repository` | `HandoverRepository` | `claim-service` | `singleton` | — | `JdbcTemplate` / `DataSource` |
| `@Repository` | `AuditTrailRepository` | `claim-service` | `singleton` | — | `JdbcTemplate` / `DataSource` |
| `@Component` | `WeightedMatchScoringStrategy` | `item-service` | `singleton` | `@Primary` (35/25/20/20 weights) | None (stateless strategy) |
| `@Component` | `ExactCategoryScoringStrategy` | `item-service` | `singleton` | `@Qualifier("exactMatchStrategy")` | None (stateless strategy) |
| `@Component` | `ItemFactory` | `item-service` | `singleton` | `@PostConstruct` (60-day rule check) | `ItemPortalProperties` |
| `@Component` | `PhotoPrivacyService` | `item-service` | `singleton` | NFR-P1 masking policy | `ItemPortalProperties` |
| `@Service` | `ItemReportService` | `item-service` | `singleton` | `@PostConstruct` / `@PreDestroy` | `LostReportRepository`, `FoundItemRepository`, `ItemFactory`, `PhotoPrivacyService`, `MatchingEngineService` |
| `@Service` | `MatchingEngineService` | `item-service` | `singleton` | `@PreDestroy` (shutdown `ExecutorService`) | `@Primary MatchScoringStrategy`, `NotificationService`, `ExecutorService` (`@Bean`) |
| `@Service` | `ItemExpiryService` | `item-service` | `singleton` | Scheduled 60-day batch scan (FR7) | `FoundItemRepository`, `NotificationService` |
| `@Service` | `ClaimService` | `claim-service` | `singleton` | `@Transactional` FR6 lock guard | `ClaimRepository`, `ItemServiceClient`, `AuditTrailService`, `NotificationService` |
| `@Service` | `HandoverService` | `claim-service` | `singleton` | `@Transactional` FR5 release | `HandoverRepository`, `ClaimRepository`, `ItemServiceClient`, `AuditTrailService`, `NotificationService` |
| `@Service` | `StatisticsService` | `claim-service` | `singleton` | FR8 KPI aggregation | `LostReportRepository`, `FoundItemRepository`, `ClaimRepository`, `HandoverRepository` |
| `@Component` (`@Primary`) | `EmailNotificationSender` | `notification` | `singleton` | `@PostConstruct` / `@PreDestroy` | Mail config `@ConfigurationProperties` |
| `@Component` (`@Qualifier("smsSender")`) | `SmsNotificationSender` | `notification` | `singleton` | `@PostConstruct` / `@PreDestroy` | SMS gateway `@Bean` |
| `@Service` | `NotificationService` | `notification` | `singleton` | Bounded per-user retention | `@Primary NotificationSender`, `@Qualifier("smsSender") NotificationSender` |
| `@Component` | `VerificationChallengeContext` | `claim-service` | **`prototype`** | Fresh quiz state per claim attempt | None (per-request stateful holder) |
| `@Configuration` + `@Bean` | `MatchingExecutorConfig.matchingExecutor()` | `item-service` | `singleton` | `@Bean(destroyMethod = "shutdown")` | `ItemPortalProperties` |

---

## 3. Constructor Wiring Diagram

```mermaid
flowchart LR
    C1["@Primary EmailNotificationSender"] --> NS["@Service NotificationService"]
    C2["@Qualifier('smsSender') SmsNotificationSender"] --> NS
    S1["@Primary WeightedMatchScoringStrategy"] --> ME["@Service MatchingEngineService"]
    EB["@Bean ExecutorService"] --> ME
    NS --> ME
    LR["@Repository LostReportRepository"] --> IRS["@Service ItemReportService"]
    FR["@Repository FoundItemRepository"] --> IRS
    IF["@Component ItemFactory"] --> IRS
    PP["@Component PhotoPrivacyService"] --> IRS
    ME --> IRS
    CR["@Repository ClaimRepository"] --> CS["@Service ClaimService"]
    IC["ItemServiceClient"] --> CS
    AT["@Service AuditTrailService"] --> CS
    NS --> CS
```
