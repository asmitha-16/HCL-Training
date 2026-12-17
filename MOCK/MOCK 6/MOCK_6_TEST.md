# Mock 6 — Module 6: Spring Security and JWT

**Learning Outcome:** Understand identity verification, access control, and token-based API protection.  
**Suggested Time:** 50 minutes | **Total Marks:** 35

---

## Section A — Multiple Choice Questions (10 × 1 = 10 Marks)

1. Which statement accurately distinguishes **authentication** from **authorization**?
   - A) Authentication checks user roles; authorization verifies passwords
   - B) Authentication answers *"who are you?"*; authorization answers *"what are you allowed to do?"*
   - C) Authentication runs inside the database; authorization runs only in the browser
   - D) Authentication and authorization are identical terms in Spring Security

2. In Spring Security, how are incoming HTTP requests inspected before reaching a `@RestController`?
   - A) Through JPA entity lifecycle callbacks (`@PrePersist`)
   - B) Through a configured **security filter chain** (`SecurityFilterChain`)
   - C) Through Swagger UI annotations (`@Operation`)
   - D) Only inside `GlobalExceptionHandler`

3. What are the three dot-separated parts of a standard signed JSON Web Token (JWT / JWS)?
   - A) Username, Password, Role
   - B) Salt, Hash, Ciphertext
   - C) Header, Payload, Signature
   - D) Issuer, Cookie, Session ID

4. What does the **signature** segment of a standard JWT guarantee?
   - A) That the payload is encrypted and unreadable by clients
   - B) Integrity and authenticity of the header and payload (detecting tampering)
   - C) That the user's password was never hashed
   - D) That a server-side `HttpSession` exists

5. How should a stateless JWT-protected REST API configure Spring Security session management?
   - A) `SessionCreationPolicy.ALWAYS`
   - B) `SessionCreationPolicy.STATELESS`
   - C) Store every user's password in the `HttpSession`
   - D) Disable all security filters

6. Which password encoder is designed specifically for storing user passwords safely in Spring Security?
   - A) `Base64.getEncoder()`
   - B) `MessageDigest.getInstance("MD5")`
   - C) `BCryptPasswordEncoder` (adaptive salted password hashing)
   - D) `NoOpPasswordEncoder`

7. Which security risk occurs if **refresh tokens** are never rotated or cannot be revoked?
   - A) A stolen refresh token can be reused repeatedly to mint new access tokens until long-term expiry
   - B) Access tokens stop having a header segment
   - C) Spring MVC stops parsing JSON bodies
   - D) `BCryptPasswordEncoder` stops salting passwords

8. Which claim set should you **NEVER** place inside a standard JWT payload?
   - A) `sub` (subject), `iss` (issuer), `exp` (expiration)
   - B) `iat` (issued-at) and `aud` (audience)
   - C) Passwords, signing secrets, or sensitive personal data (e.g., SSN/credit card numbers)
   - D) Non-sensitive role names or scopes

9. When auditing **AI-generated** Spring Security code, which mistake would bypass endpoint authorization?
   - A) Placing `anyRequest().permitAll()` before specific role rules, or registering the JWT filter in the wrong order
   - B) Using constructor injection for `JwtService`
   - C) Returning `401 Unauthorized` on missing bearer tokens
   - D) Using `BCryptPasswordEncoder`

10. When validating an incoming JWT on a protected endpoint, which checks should the server perform?
    - A) Check only that the token contains two dots
    - B) Verify the cryptographic signature, expiration (`exp`), issuer (`iss`), and expected audience (`aud`)
    - C) Log the full `Authorization: Bearer ...` header for debugging
    - D) Decode the payload and trust it without verifying the signature

---

## Section B — Quick Knowledge Check (4 × 2.5 = 10 Marks)

1. Differentiate **authentication** and **authorization**.
2. Is a **JWT payload encrypted by default**? Explain what the encoding actually is and what the signature protects.
3. Why should **bearer/JWT tokens not be logged** (in application logs, error traces, or URLs)?
4. What is the principle of **least privilege**, and how does it apply to API roles and token scopes?

---

## Section C — Classroom Design & Hands-On Lab Exercises (15 Marks)

### Task 1 — Classroom Design Exercise: Login-to-Protected-Request Sequence (5 Marks)
Draw and annotate the end-to-end sequence from **login form / client login request** to a **token-protected API request**, explicitly identifying:
1. Where **credentials are checked**
2. Where the **JWT is created and signed**
3. Where the **JWT is validated** on subsequent stateless requests

### Task 2 — Spring Security & JWT Lab Implementation (6 Marks)
Using the starter/solution project in [`spring-security-jwt-lab/`](spring-security-jwt-lab/):
1. Configure one **public health endpoint** (`GET /api/public/health`) accessible without a token (`permitAll`).
2. Configure one **authenticated endpoint** (`GET /api/profile`) requiring a valid JWT (`authenticated`).
3. Define **two roles** (`STUDENT` and `ADMIN`) and restrict `GET /api/admin/audit` to `ADMIN` only (`hasRole("ADMIN")`), while `GET /api/student/dashboard` allows `STUDENT` (or `ADMIN`).
4. Verify with automated tests (`mvn clean test`) that unauthenticated requests get `401`, wrong-role requests get `403`, and valid tokens succeed (`200`).

### Task 3 — Inspect a Sample JWT Without Sharing a Real Token (4 Marks)
Inspect the synthetic (non-production) example JWT below (signed with a dummy test key `'example-only-not-a-real-secret'`) and identify its **Header**, **Payload Claims**, and **Signature** segment:

```text
eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJzdHVkZW50MSIsInJvbGVzIjpbIlNUVURFTlQiXSwiaXNzIjoiaGNsLW1vY2s2LWF1dGgiLCJhdWQiOiJzdHVkZW50LWFwaSIsImlhdCI6MTc2NTk1MDAwMCwiZXhwIjoxNzY1OTUzNjAwfQ.SAMPLE_SIGNATURE_SEGMENT_DO_NOT_REUSE
```
