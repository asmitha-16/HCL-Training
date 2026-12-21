# JWT Security Concepts — Expiry, Signature Validation, and Refresh-Token Risks

## 1. Anatomy of a JWT (Encoding ≠ Encryption)

A compact JWT has three Base64URL-encoded segments separated by dots:

```text
<header>.<payload>.<signature>
```

- **Header:** declares token type (`typ: "JWT"`) and signing algorithm (`alg: "HS256"`).
- **Payload:** contains claims such as `jti`, `sub`, `roles`, `iss`, `aud`, `iat`, `nbf`, and `exp`.
- **Signature:** proves integrity and authenticity — anyone with the header and payload can **decode and read** them, because Base64URL is **encoding, not encryption**.

> **Rule of thumb:** Never place passwords, SSNs, secrets, or sensitive personal data inside a JWT payload.

---

## 2. Token Expiry (`exp`, `iat`, `nbf`)

Because JWTs are **stateless**, the server does not keep an active session record in memory or a database to invalidate them on demand. Token lifetime is therefore your primary containment boundary if a token leaks.

| Claim | Purpose | Assignment 7 Value |
|---|---|---|
| `iat` (Issued At) | Epoch timestamp when the token was minted | Current UTC epoch |
| `nbf` (Not Before) | Rejects tokens used before their valid window | Same as `iat` |
| `exp` (Expiration) | Hard deadline after which the token must be rejected | `iat + 900` seconds (15 minutes) |
| Clock skew | Small tolerance for minor clock drift across servers | `30` seconds |

### Why Expiry Matters
- **Too long (e.g., 30 days):** A leaked access token grants attackers full access for weeks even if the user logs out or changes their password.
- **Too short (e.g., 10 seconds):** Causes excessive re-authentication and breaks user experience unless paired with a well-secured refresh flow.
- **Best practice:** Use **short-lived access tokens** (5–15 minutes). In this project, `expiration-seconds` is set to `900` (15 minutes) and enforced on every request inside `JwtService.validateAndParse`.
- **Revocation trade-off:** To revoke a JWT *before* `exp` (e.g., stolen token or suspended account), applications must add a server-side denylist keyed by `jti` (stored in Redis/DB with TTL = remaining `exp`) or rotate the signing key (which invalidates all tokens signed by the old key).

---

## 3. Signature Validation

Signature validation guarantees that **neither the header nor the payload was tampered with** and that the token came from a trusted issuer holding the signing secret/private key.

### Key Security Controls Implemented Here
1. **Algorithm Pinning (`alg == "HS256"`):**
   - Rejects `alg: "none"` (unsigned token forgery attack).
   - Prevents **algorithm confusion attacks** (e.g., persuading a verifier expecting `RS256` to verify an `HS256` token using the public key as the HMAC secret).
2. **Strong Key Length & Externalized Secret:**
   - `HS256` requires at least **256 bits (32 bytes)** of entropy. `JwtProperties` rejects shorter secrets at startup.
   - Real deployments inject `JWT_SECRET` from a secret manager/vault, never from source code.
3. **Constant-Time Comparison:**
   - `JwtService` compares the recomputed HMAC with the supplied signature using `MessageDigest.isEqual(...)` rather than `String.equals(...)` to avoid timing side-channel leaks.
4. **Claim Validation After Signature Verification:**
   - Always verify the signature **before trusting any claim** (`sub`, `roles`, `exp`).
   - Verify `iss` (issuer) and `aud` (audience) so a token issued for one microservice cannot be replayed against another.
5. **Symmetric (`HS256`) vs Asymmetric (`RS256` / `ES256`):**
   - `HS256` uses one shared secret — every service that validates tokens could also *mint* tokens.
   - In multi-service architectures, prefer `RS256` or `ES256`: only the auth server holds the private key to sign, while resource servers only hold the public key (often distributed via JWKS with `kid` rotation) to verify.

---

## 4. Refresh-Token Risks and Mitigations

Because access tokens expire quickly, production apps often issue a longer-lived **refresh token** so users do not have to re-enter passwords every 15 minutes. However, refresh tokens are high-value targets because they can silently mint new access tokens.

| Risk | How It Happens | Impact | Mitigation |
|---|---|---|---|
| **Token Theft via XSS** | Refresh token stored in `localStorage` / `sessionStorage` is read by injected JavaScript | Persistent account takeover | Store refresh tokens in `HttpOnly`, `Secure`, `SameSite=Strict` (or `Lax`) cookies — never in `localStorage` |
| **CSRF on Cookie-Based Refresh Endpoint** | Browser automatically attaches cookie on cross-site `POST /auth/refresh` | Attacker triggers silent token refresh or session confusion | Combine `SameSite=Strict/Lax`, origin checks, and/or CSRF tokens specifically on the refresh endpoint |
| **Replay of Stolen Refresh Token** | Attacker intercepts or copies a static, reusable refresh token | Both attacker and victim keep minting access tokens undetected | Implement **Refresh Token Rotation** (each refresh issues a new refresh token and invalidates the old one) |
| **No Reuse Detection** | Old rotated token is rejected silently without alerting/revoking | Attacker may still have a live rotated sibling token | Track token family IDs server-side; if a previously used refresh token reappears, **revoke the entire token family** and force re-login |
| **Lack of Server-Side Revocation** | Stateless JWT refresh tokens cannot be killed on logout, password reset, or device loss | Compromised token remains usable until expiry | Store hashed (`SHA-256`) refresh tokens server-side (opaque or JWT `jti`) so logout/admin actions delete/revoke them immediately |
| **Long Lifetime Exposure** | Refresh token valid for months without idle timeout | Extended window of compromise | Enforce both an **idle timeout** (e.g., 7 days) and an **absolute max lifetime** (e.g., 30 days) |
| **Credential/Token Leakage in Logs** | Full `Authorization` header, token string, or cookie logged in server/proxy logs | Anyone with log access impersonates users | Redact `Authorization`, `Cookie`, and `accessToken`/`refreshToken` fields in logs and error reports |

> **Why Assignment 7 intentionally omits a refresh endpoint:** Keeping this lab focused on short-lived Bearer access tokens avoids storing unencrypted refresh state in memory. In production, a refresh flow should add server-side hashed token storage, rotation with reuse detection, and `HttpOnly` + `Secure` + `SameSite` cookie transport.
