# Day 26: Spring Boot Fundamentals (`item-service` Skeleton, `@ConfigurationProperties`, Actuator, `dev` / `prod` Profiles)

## Project: Campus Lost and Found Portal (JFS-40)
**Curriculum Module:** Module 6 (Spring Boot Fundamentals — `M2 Reports Intake Service`)  
**Deliverables:** `item-service/` Spring Boot Maven project, `autoconfig-debug-report.txt`, `README.md`  
**Location:** `Daily Task/day-26/`

---

## 1. Deliverables Summary

1. **[`item-service/`](item-service/)** — First Spring Boot 3.5.16 domain microservice skeleton for **Campus Lost & Found Portal (`M2 Reports Intake Service`)** with layered packages:
   - **`config/ItemPortalProperties.java`:** `@ConfigurationProperties(prefix = "campus.item")` externalizing 5 type-safe settings (`environmentLabel`, `expiryDays`, `defaultLockerPrefix`, `privacyMaskEnabled`, `maxCatalogPageSize`).
   - **`model/ItemRecord.java`:** Immutable Java record domain model.
   - **`repository/ItemCatalogRepository.java`:** `@Repository` data layer.
   - **`service/ItemCatalogService.java`:** `@Service` business layer (constructor-injected repository + properties).
   - **`controller/ItemServiceController.java`:** `@RestController` exposing `/api/v1/items/config-info` and `/api/v1/items/summary`.
   - **YAML Profiles (`src/main/resources/`):** [`application.yml`](item-service/src/main/resources/application.yml), [`application-dev.yml`](item-service/src/main/resources/application-dev.yml), [`application-prod.yml`](item-service/src/main/resources/application-prod.yml), and [`application-test.yml`](item-service/src/main/resources/application-test.yml).
   - **Starters Included:** `spring-boot-starter-web`, `spring-boot-starter-actuator` (`/actuator/health`, `/actuator/info`, `/actuator/env`), `spring-boot-devtools`, and `spring-boot-starter-test`.
2. **[`autoconfig-debug-report.txt`](autoconfig-debug-report.txt)** — Excerpt from `--debug` startup showing Spring Boot's `CONDITIONS EVALUATION REPORT` (positive & negative conditional auto-configurations such as `DispatcherServletAutoConfiguration`, `HealthEndpointAutoConfiguration`, `JacksonAutoConfiguration`).

---

## 2. Profile Verification Results (`dev` vs `prod`)

| Setting (`campus.item.*`) | `dev` Profile (`port 8081`) | `prod` Profile (`port 8082`) |
| :--- | :--- | :--- |
| `environmentLabel` | `DEV-SANDBOX` | `PRODUCTION-CAMPUS` |
| `expiryDays` | `60` | `60` |
| `defaultLockerPrefix` | `DEV-LOCKER-` | `LOCKER-SEC-` |
| `privacyMaskEnabled` | `false` | `true` (NFR-P1 enforced) |
| `maxCatalogPageSize` | `20` | `50` |
| `/actuator/health` | `{"status":"UP"}` | `{"status":"UP"}` |

---

## 3. How to Run in `dev` and `prod` Profiles

```bash
cd item-service
mvn test

# Start in DEV profile with auto-configuration report:
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev --debug"

# Start in PROD profile:
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=prod"
```
