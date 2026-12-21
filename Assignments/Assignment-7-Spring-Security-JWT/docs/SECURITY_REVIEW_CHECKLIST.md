# Security Configuration Review & Checklist

## 1. Sample Vulnerable Security Configuration (For Review)

Below is a realistic but intentionally **insecure** Spring Security configuration reviewed for weaknesses and missing controls:

```java
@Configuration
public class InsecureSecurityConfig {

    private static final String JWT_SECRET = "secret123"; // <-- Weak & hardcoded

    @Bean
    public PasswordEncoder passwordEncoder() {
        return NoOpPasswordEncoder.getInstance(); // <-- Plaintext passwords
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                .csrf().disable()                       // <-- Disabled without confirming stateless Bearer-only auth
                .cors().configurationSource(req -> {
                    CorsConfiguration c = new CorsConfiguration();
                    c.addAllowedOrigin("*");
                    c.setAllowCredentials(true);        // <-- Wildcard origin + credentials misconfiguration
                    return c;
                }).and()
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/**", "/h2-console/**", "/actuator/**").permitAll() // <-- Overly broad
                        .anyRequest().permitAll()       // <-- Fail-open default
                )
                .headers().disable()                    // <-- Disables clickjacking, MIME-sniffing, HSTS protections
                .build();
                // Missing: STATELESS session policy, JWT filter, role rules, 401/403 JSON handlers
    }
}
```

---

## 2. Identified Weaknesses & Missing Controls (8 Findings)

| # | Weakness / Missing Control | Risk / Impact | Remediation |
|---|---|---|---|
| 1 | **Hardcoded, low-entropy JWT secret (`"secret123"`)** | Anyone reading source/bytecode or running a fast dictionary brute-force attack can forge `ROLE_ADMIN` JWTs. | Externalize secret via `JWT_SECRET` environment variable / vault and enforce ≥ 32 UTF-8 bytes (256 bits) at startup (`JwtProperties`). |
| 2 | **Plaintext password encoder (`NoOpPasswordEncoder`)** | Database/config exposure immediately reveals every user's raw password. | Use adaptive hashing such as `BCryptPasswordEncoder(12)` (or Argon2). |
| 3 | **Fail-open authorization (`anyRequest().permitAll()`) and broad `permitAll()` (`/api/**`, `/h2-console/**`, `/actuator/**`)** | New endpoints, database consoles, and diagnostic endpoints are exposed anonymously to the internet. | Permit only explicit public routes (`GET /api/public/health`, `POST /api/auth/login`), enforce role checks (`/api/admin/**`, `/api/students/**`), and end with `.anyRequest().authenticated()`. |
| 4 | **Missing `SessionCreationPolicy.STATELESS`** | Spring Security may create HTTP `JSESSIONID` sessions, increasing server memory load and risking session-fixation / CSRF exposure. | Configure `.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))`. |
| 5 | **CSRF disabled blindly without context** | Safe only for pure cookie-less `Authorization: Bearer` APIs; dangerous if any cookie/session auth is introduced later (e.g., refresh token cookies). | Document the exact justification and ensure no auth cookies are used; if cookies are added later, enable CSRF protection + `SameSite`. |
| 6 | **Permissive CORS (`*` origin with `allowCredentials(true)`)** | Allows untrusted origins to interact with APIs (and violates secure browser CORS expectations). | Whitelist explicit origins (`http://localhost:3000`, `http://localhost:8080`), explicit methods/headers, and set `allowCredentials(false)` for Bearer-only APIs. |
| 7 | **Security headers disabled (`.headers().disable()`)** | Exposes clients to clickjacking, MIME-type sniffing, downgrade attacks, and cross-origin framing. | Keep default headers enabled and configure `X-Frame-Options: DENY`, `Content-Security-Policy`, `X-Content-Type-Options: nosniff`, and `HSTS`. |
| 8 | **Missing JWT filter, role-based access control, custom `401`/`403` handlers, and login rate limiting** | Unauthenticated or low-privilege requests aren't properly blocked or reported; brute-force login attempts go unchecked; raw tokens or stack traces risk leaking. | Register `JwtAuthenticationFilter`, enforce URL + `@PreAuthorize` checks, return structured JSON errors via `AuthenticationEntryPoint`/`AccessDeniedHandler`, suppress stack traces (`include-stacktrace: never`), redact tokens in logs, and add rate limiting/lockout in production (e.g., Bucket4j/API Gateway). |

---

## 3. Security Review Checklist

| Control | Vulnerable Sample | Assignment 7 Status | Evidence / File |
|---|---|---|---|
| Public vs protected routes explicitly defined | ❌ Fail-open | ✅ Implemented | `SecurityConfig.java` |
| Fail-closed fallback (`anyRequest().authenticated()`) | ❌ `permitAll()` | ✅ Implemented & tested | `SecurityIntegrationTest.java` |
| Role-based authorization (`ADMIN` & `STUDENT`) | ❌ Missing | ✅ URL + `@PreAuthorize` | `SecurityConfig.java`, `CampusPortalController.java` |
| Stateless session management (`STATELESS`) | ❌ Missing | ✅ Implemented | `SecurityConfig.java` |
| Strong password hashing (`BCrypt` strength 12) | ❌ `NoOpPasswordEncoder` | ✅ Implemented | `SecurityConfig.java` |
| Strong externalized JWT key (≥ 256 bits) | ❌ `"secret123"` | ✅ Validated at startup | `JwtProperties.java`, `application.yml` |
| Algorithm pinning (`HS256`) & constant-time HMAC check | ❌ Missing | ✅ Implemented & tested | `JwtService.java`, `JwtServiceTest.java` |
| Claims verified (`jti`, `sub`, `iss`, `aud`, `nbf`, `exp`) | ❌ Missing | ✅ Implemented & tested | `JwtService.java`, `JwtServiceTest.java` |
| Explicit CORS allowlist (no wildcard `*`) | ❌ `*` + credentials | ✅ Implemented | `SecurityConfig.java` |
| Security headers (`DENY`, `nosniff`, `CSP`, `HSTS`) | ❌ Disabled | ✅ Implemented & tested | `SecurityConfig.java`, `SecurityIntegrationTest.java` |
| Safe `401` / `403` / `400` JSON errors (no stack traces) | ❌ Missing | ✅ Implemented & tested | `SecurityConfig.java`, `GlobalExceptionHandler.java` |
| Test credentials only / no raw JWTs logged | ❌ Unchecked | ✅ Verified | `application.yml`, `endpoint-test-evidence.txt` |
| Refresh-token rotation & login rate limiting | ❌ Missing | ⚠️ Documented for prod | `JWT_SECURITY_CONCEPTS.md` |
