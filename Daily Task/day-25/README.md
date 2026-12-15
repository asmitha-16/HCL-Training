# Day 25: Spring Core Concepts (`IoC`, Constructor DI, Scopes, Lifecycle, `@Primary` / `@Qualifier`)

## Project: Campus Lost and Found Portal (JFS-40)
**Curriculum Module:** Module 6 (Spring Core & Dependency Injection)  
**Deliverables:** `NotificationLab/` Maven project, `PROJECT_BEANS_PLAN.md`, `README.md`  
**Location:** `Daily Task/day-25/`

---

## 1. Deliverables Summary

1. **[`NotificationLab/`](NotificationLab/)** — Executable Spring Core 6.1.6 Maven project demonstrating:
   - **Strict Constructor Injection Only:** [`CampusNotificationService`](NotificationLab/src/main/java/com/campus/notificationlab/service/CampusNotificationService.java) receives `@Primary NotificationSender` (`EmailNotificationSender`), `@Qualifier("smsSender") NotificationSender` (`SmsNotificationSender`), and `@Bean AlertAuditRecorder` solely via constructor parameters.
   - **`@Configuration` + `@Bean` vs `@Component` / `@Service`:** [`AppConfig`](NotificationLab/src/main/java/com/campus/notificationlab/config/AppConfig.java) combines `@ComponentScan` with an explicit `@Bean` factory for `AlertAuditRecorder`.
   - **Bean Lifecycle Logging:** `@PostConstruct` and `@PreDestroy` hooks log initialization and graceful shutdown (`try (AnnotationConfigApplicationContext ctx = ...)`).
   - **Scopes Demonstrated (`System.identityHashCode`):** [`SingletonMetricsRegistry`](NotificationLab/src/main/java/com/campus/notificationlab/scope/SingletonMetricsRegistry.java) returns identical identity hashes (`sameInstance=true`), while `@Scope("prototype")` [`PrototypeClaimTicket`](NotificationLab/src/main/java/com/campus/notificationlab/scope/PrototypeClaimTicket.java) produces distinct instances (`sameInstance=false`) on every `getBean()` call.
   - **Automated JUnit 5 Verification:** [`NotificationLabTest`](NotificationLab/src/test/java/com/campus/notificationlab/NotificationLabTest.java).
2. **[`PROJECT_BEANS_PLAN.md`](PROJECT_BEANS_PLAN.md)** — Full Campus Lost & Found bean inventory (`@Service`, `@Repository`, `@Component`, `@Bean`, `singleton` vs `prototype`) and constructor-injection wiring plan.

---

## 2. How to Run & Test

```bash
cd NotificationLab
mvn test
mvn compile exec:java
```
