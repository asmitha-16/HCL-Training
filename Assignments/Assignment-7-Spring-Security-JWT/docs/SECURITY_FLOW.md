# Security Flow Diagram — Login to Protected Request (JWT)

This document illustrates the end-to-end **stateless token-based authentication and role-based authorization flow** implemented in Assignment 7 using Spring Security and HMAC-SHA256 (`HS256`) JWTs.

---

## 1. Sequence Diagram (Mermaid)

```mermaid
sequenceDiagram
    autonumber
    actor Client as Client (Browser / Postman / CLI)
    participant Filter as JwtAuthenticationFilter
    participant AuthCtrl as AuthController (/api/auth/login)
    participant AuthMgr as AuthenticationManager
    participant UDS as InMemoryUserDetailsManager + BCrypt
    participant JwtSvc as JwtService (HS256)
    participant SecCtx as SecurityContextHolder
    participant Portal as CampusPortalController

    Note over Client,Portal: Phase 1 — Public Health Check (No Token Required)
    Client->>Filter: GET /api/public/health
    Filter->>Portal: No Bearer header -> pass through
    Portal-->>Client: 200 OK { status: "UP", access: "PUBLIC" }

    Note over Client,Portal: Phase 2 — Login & JWT Issuance (Test Credentials Only)
    Client->>AuthCtrl: POST /api/auth/login { username, password }
    AuthCtrl->>AuthMgr: authenticate(UsernamePasswordAuthenticationToken)
    AuthMgr->>UDS: loadUserByUsername(username)
    UDS-->>AuthMgr: UserDetails (BCrypt hash + roles)
    AuthMgr->>AuthMgr: BCrypt matches(rawPassword, hash)?
    alt Invalid credentials
        AuthMgr-->>AuthCtrl: BadCredentialsException
        AuthCtrl-->>Client: 401 Unauthorized (JSON ApiErrorResponse)
    else Valid credentials
        AuthMgr-->>AuthCtrl: Authenticated Principal + GrantedAuthorities
        AuthCtrl->>JwtSvc: generateToken(username, roles)
        JwtSvc-->>AuthCtrl: Signed JWT (header.payload.signature, exp = now + 900s)
        AuthCtrl-->>Client: 200 OK { tokenType: "Bearer", accessToken, expiresInSeconds, roles }
    end

    Note over Client,Portal: Phase 3 — Protected Request & Authorization Check
    Client->>Filter: GET /api/admin/users<br/>Authorization: Bearer <accessToken>
    Filter->>JwtSvc: validateAndParse(token)
    JwtSvc->>JwtSvc: Check 3 segments, alg==HS256, constant-time HMAC signature, iss, aud, nbf, exp
    alt Missing / tampered / expired / wrong alg JWT
        JwtSvc-->>Filter: JwtValidationException
        Filter->>SecCtx: clearContext() + request.setAttribute("jwt_error", reason)
        Filter-->>Client: 401 Unauthorized (AuthenticationEntryPoint JSON)
    else Valid JWT
        JwtSvc-->>Filter: JwtClaims (sub, roles, jti, iss, aud, iat, nbf, exp)
        Filter->>SecCtx: setAuthentication(UsernamePasswordAuthenticationToken)
        Filter->>Portal: Continue filter chain
        alt Role check fails (e.g., ROLE_STUDENT -> /api/admin/**)
            Portal-->>Client: 403 Forbidden (AccessDeniedHandler JSON)
        else Role check succeeds (e.g., ROLE_ADMIN -> /api/admin/**)
            Portal-->>Client: 200 OK (Protected JSON response)
        end
    end
```

---

## 2. ASCII Architecture Flow

```text
+--------+         1. POST /api/auth/login (username, password)          +--------------------+
| Client | ------------------------------------------------------------> |   AuthController   |
+--------+                                                               +--------------------+
    ^                                                                              |
    | 4. 200 OK { tokenType: "Bearer", accessToken, expiresAt, roles }             | 2. authenticate()
    |                                                                              v
    |                                                                    +--------------------+
    |                                                                    | AuthenticationMgr  |
    |                                                                    | + BCrypt Encoder   |
    |                                                                    +--------------------+
    |                                                                              |
    |                                                                              | 3. generateToken()
    |                                                                              v
    |                                                                    +--------------------+
    |                                                                    | JwtService (HS256) |
    +------------------------------------------------------------------- +--------------------+

+--------+   5. GET /api/admin/users (Authorization: Bearer <JWT>)       +-----------------------+
| Client | ------------------------------------------------------------> | JwtAuthenticationFilter|
+--------+                                                               +-----------------------+
    ^                                                                              |
    |   9a. 401 Unauthorized (missing / invalid signature / expired JWT)           | 6. validateAndParse()
    |   9b. 403 Forbidden    (valid JWT, insufficient role)                        v
    |   9c. 200 OK           (valid JWT + required role)                 +-----------------------+
    |                                                                    | SecurityContextHolder |
    |                                                                    +-----------------------+
    |                                                                              |
    |                                                                              | 7. URL & @PreAuthorize
    |                                                                              v
    |                                                                    +-----------------------+
    +------------------------------------------------------------------- | CampusPortalController|
                                                                         +-----------------------+
```

---

## 3. Step-by-Step Explanation

### Phase 1 — Login & Token Issuance
1. The client submits test credentials (`username`, `password`) to `POST /api/auth/login` over HTTPS (in production; HTTP locally during lab testing).
2. `AuthController` validates the JSON body with `@Valid` (`@NotBlank` on both fields). Blank input returns `400 Bad Request` immediately.
3. `AuthenticationManager` delegates to `InMemoryUserDetailsManager` and verifies the supplied password against the stored **BCrypt (strength 12)** hash.
4. On mismatch, `BadCredentialsException` is handled by `GlobalExceptionHandler` and returns `401 Unauthorized` with a generic message (`"Invalid username or password"`) so attackers cannot enumerate valid usernames.
5. On success, `JwtService` builds a compact JWT containing:
   - **Header:** `{"alg":"HS256","typ":"JWT"}`
   - **Payload (claims):** `jti`, `sub`, `roles`, `iss`, `aud`, `iat`, `nbf`, `exp` (15-minute / 900-second lifetime)
   - **Signature:** `Base64URL(HMAC-SHA256(secret, encodedHeader + "." + encodedPayload))`
6. No HTTP session is created (`SessionCreationPolicy.STATELESS`). The server forgets the login state after sending the token.

### Phase 2 — Protected Request & Verification
1. For protected routes, the client sends `Authorization: Bearer <accessToken>`.
2. `JwtAuthenticationFilter` (a `OncePerRequestFilter` registered before `UsernamePasswordAuthenticationFilter`) extracts the token and invokes `JwtService.validateAndParse(token)`.
3. Validation enforces, in order:
   - Exact three non-empty dot-separated segments (`header.payload.signature`)
   - Strict algorithm pinning (`alg` must equal `HS256`, blocking `alg: none`)
   - **Constant-time signature check** via `MessageDigest.isEqual(...)`
   - Non-blank required claims (`jti`, `sub`, `iss`, `aud`) and exact `iss`/`aud` match
   - Time-window checks (`nbf` and `exp`) with bounded `30s` clock skew
4. If valid, the filter stores a `UsernamePasswordAuthenticationToken` with the user's `ROLE_*` authorities inside `SecurityContextHolder` for the duration of this request only.
5. Spring Security checks **both** the URL rule in `SecurityConfig` and the `@PreAuthorize` annotation on `CampusPortalController` (defense in depth).

### Phase 3 — `401 Unauthorized` vs `403 Forbidden`
| Status Code | Meaning | Triggered When | Handler |
|---|---|---|---|
| **401 Unauthorized** | Identity not established or token invalid | Missing `Authorization` header, malformed JWT, wrong signature, `alg: none`, wrong `iss`/`aud`, expired JWT, bad login credentials | `AuthenticationEntryPoint` / `GlobalExceptionHandler` |
| **403 Forbidden** | Identity verified, permission denied | Valid `ROLE_STUDENT` JWT calls `/api/admin/users` or `/api/admin/overview` | `AccessDeniedHandler` / `GlobalExceptionHandler` |
