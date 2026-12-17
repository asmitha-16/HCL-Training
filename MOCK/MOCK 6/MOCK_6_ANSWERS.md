# Mock 6 — Answer Key & Explanations (Spring Security and JWT)

## Section A — Multiple Choice Answers

1. **B) Authentication answers *"who are you?"*; authorization answers *"what are you allowed to do?"*** — Authentication verifies identity; authorization enforces permissions/roles after identity is established.
2. **B) Through a configured security filter chain (`SecurityFilterChain`)** — Spring Security intercepts requests in Servlet filters before `DispatcherServlet` invokes controllers.
3. **C) Header, Payload, Signature** — Base64URL-encoded segments joined by `.` (`header.payload.signature`).
4. **B) Integrity and authenticity of the header and payload (detecting tampering)** — Anyone can decode Base64URL payload bytes, so the signature only proves the token was created by the trusted signer and was not altered.
5. **B) `SessionCreationPolicy.STATELESS`** — Each request authenticates independently via its token without creating or relying on an HTTP session.
6. **C) `BCryptPasswordEncoder`** — Uses an intentionally slow, salted adaptive hash designed for passwords (unlike fast hashes such as MD5/SHA-256 or reversible encoding like Base64).
7. **A) A stolen refresh token can be reused repeatedly to mint new access tokens until long-term expiry** — Refresh tokens require secure storage, rotation on use, short/bounded expiry, and a revocation strategy.
8. **C) Passwords, signing secrets, or sensitive personal data** — Because standard JWS payloads are Base64URL-encoded (readable by anyone holding the token), never embed secrets or sensitive PII.
9. **A) Placing `anyRequest().permitAll()` before specific role rules, or registering the JWT filter in the wrong order** — Route matchers are evaluated top-to-bottom (`first match wins`), so rule ordering and filter placement are critical in AI-generated security configs.
10. **B) Verify the cryptographic signature, expiration (`exp`), issuer (`iss`), and expected audience (`aud`)** — Never trust decoded claims without full signature and standard claim validation.

---

## Section B — Quick Knowledge Check Answers

1. **Differentiate authentication and authorization:**
   - **Authentication** verifies *who* the caller is (e.g., validating username + BCrypt password hash at `/api/auth/login`, or verifying a signed JWT on an API call). Failure typically returns `401 Unauthorized`.
   - **Authorization** determines *what* the authenticated principal is permitted to access (e.g., requiring `ROLE_ADMIN` for `/api/admin/audit`). Failure typically returns `403 Forbidden`.

2. **Is a JWT payload encrypted by default?**
   - **No.** A standard signed JWT (JWS) has a **Base64URL-encoded** header and payload, **not** an encrypted payload. Anyone who intercepts the token can Base64URL-decode and read the claims. The **signature** provides integrity and authenticity (proving the payload was not tampered with), not confidentiality. (Confidentiality requires HTTPS in transit and/or JWE if payload encryption is needed.)

3. **Why should tokens not be logged?**
   - A bearer token acts like a temporary credential ("whoever holds/bears this token is granted access"). If tokens appear in application logs, APM traces, browser history, or error dumps, anyone with log access can **replay the token** and impersonate the user until it expires.

4. **What is least privilege?**
   - **Least privilege** means granting each user, service, or token only the **minimum roles, scopes, and permissions** required to perform its intended task—and nothing more. For example, a student token should hold `STUDENT` access rather than `ADMIN` privileges, and public endpoints should never expose administrative actions.

---

## Section C — Classroom Design & Practical Lab Solutions

### Task 1 — Sequence Diagram: Login Form to Token-Protected API Request

```text
Client (Login Form)             AuthController          AuthenticationManager /       JwtService              JwtAuthenticationFilter      Protected Controller
        │                             │                    UserDetailsService +            │                            │                          │
        │  POST /api/auth/login       │                       PasswordEncoder              │                            │                          │
        │  {username, password}       │                              │                     │                            │                          │
        ├────────────────────────────>│                              │                     │                            │                          │
        │                             │  authenticate(user, pass)    │                     │                            │                          │
        │                             ├─────────────────────────────>│                     │                            │                          │
        │                             │  [1] CREDENTIALS CHECKED     │                     │                            │                          │
        │                             │  (BCrypt hash verified)      │                     │                            │                          │
        │                             │<─────────────────────────────┤                     │                            │                          │
        │                             │                              │                     │                            │                          │
        │                             │  generateToken(user, roles)  │                     │                            │                          │
        │                             ├───────────────────────────────────────────────────>│                            │                          │
        │                             │  [2] TOKEN CREATED & SIGNED  │                     │                            │                          │
        │                             │<───────────────────────────────────────────────────┤                            │                          │
        │  200 OK {accessToken}       │                              │                     │                            │                          │
        │<────────────────────────────┤                              │                     │                            │                          │
        │                             │                              │                     │                            │                          │
        │  GET /api/admin/audit       │                              │                     │                            │                          │
        │  Authorization: Bearer <jwt>│                              │                     │                            │                          │
        ├──────────────────────────────────────────────────────────────────────────────────────────────────────────────>│                          │
        │                             │                              │                     │  [3] TOKEN VALIDATED       │                          │
        │                             │                              │                     │<─(sig, iss, aud, exp)─────┤                          │
        │                             │                              │                     │  SecurityContext populated │                          │
        │                             │                              │                     │                            │  Role check (ADMIN)      │
        │                             │                              │                     │                            ├─────────────────────────>│
        │  200 OK / 403 Forbidden     │                              │                     │                            │                          │
        │<─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┤
```

1. **Where credentials are checked:** Inside `AuthenticationManager` / `DaoAuthenticationProvider` using `UserDetailsService` and `BCryptPasswordEncoder` during `POST /api/auth/login`.
2. **Where a token is created:** Inside `JwtService.generateToken(...)` right after successful authentication in `AuthController`, signing `sub`, `roles`, `iss`, `aud`, `iat`, and `exp`.
3. **Where a token is validated:** Inside `JwtAuthenticationFilter` (`OncePerRequestFilter` placed before `UsernamePasswordAuthenticationFilter` in `SecurityFilterChain`) on every protected request, verifying signature, issuer, audience, and expiry before setting `SecurityContextHolder`.

---

### Task 2 — Spring Security & JWT Lab Implementation

See [`spring-security-jwt-lab/`](spring-security-jwt-lab/) for the complete runnable Spring Boot 3.5 + Spring Security + JJWT implementation:

- **Public endpoint (`permitAll`):** `GET /api/public/health` in `DemoSecurityController`
- **Authenticated endpoint (any valid JWT):** `GET /api/profile`
- **Two roles (`STUDENT`, `ADMIN`):**
  - `GET /api/student/dashboard` -> requires `STUDENT` or `ADMIN` (`hasAnyRole("STUDENT", "ADMIN")`)
  - `GET /api/admin/audit` -> restricted strictly to `ADMIN` (`hasRole("ADMIN")`)
- **Security review safeguards applied:**
  - `SessionCreationPolicy.STATELESS`
  - CSRF disabled only for stateless token APIs
  - `BCryptPasswordEncoder` for passwords
  - Explicit `401 Unauthorized` entry point and `403 Forbidden` access-denied JSON handler
  - `JwtAuthenticationFilter` verifies signature, `iss`, `aud`, and `exp`, and **never** logs bearer tokens
  - Ordered route matchers (`requestMatchers` specific rules before `anyRequest().authenticated()`)

Run the automated test suite:
```bash
cd spring-security-jwt-lab
mvn clean test
```

---

### Task 3 — Inspecting the Sample JWT (Decoded Breakdown)

Given synthetic token:
```text
eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJzdHVkZW50MSIsInJvbGVzIjpbIlNUVURFTlQiXSwiaXNzIjoiaGNsLW1vY2s2LWF1dGgiLCJhdWQiOiJzdHVkZW50LWFwaSIsImlhdCI6MTc2NTk1MDAwMCwiZXhwIjoxNzY1OTUzNjAwfQ.SAMPLE_SIGNATURE_SEGMENT_DO_NOT_REUSE
```

1. **Header** (`eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9` -> Base64URL decoded):
   ```json
   {
     "alg": "HS256",
     "typ": "JWT"
   }
   ```
   Identifies the signing algorithm (`HMAC-SHA256`) and token type (`JWT`).

2. **Payload / Claims** (`eyJzdWIiOiJzdHVkZW50MSIs...` -> Base64URL decoded):
   ```json
   {
     "sub": "student1",
     "roles": ["STUDENT"],
     "iss": "hcl-mock6-auth",
     "aud": "student-api",
     "iat": 1765950000,
     "exp": 1765953600
   }
   ```
   Contains standard claims (`sub` subject, `iss` issuer, `aud` audience, `iat` issued-at, `exp` expiration) and non-sensitive `roles`. Notice no passwords, secrets, or sensitive PII are present.

3. **Signature** (`SAMPLE_SIGNATURE_SEGMENT_DO_NOT_REUSE`):
   Computed as `HMACSHA256(base64UrlEncode(header) + "." + base64UrlEncode(payload), signingSecret)`. Used by the server to detect tampering and confirm authenticity; real tokens and real signing secrets are never shared in docs or logs.
