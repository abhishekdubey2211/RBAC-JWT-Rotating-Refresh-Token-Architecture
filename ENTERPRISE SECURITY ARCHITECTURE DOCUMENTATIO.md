
---
# 🔐 ENTERPRISE SECURITY ARCHITECTURE DOCUMENTATION

## RBAC + JWT + Rotating Refresh Token Architecture

**Platform:** Spring Boot + Spring Security
**Audience:** Backend Team, DevOps, Security Engineers
**Author:** Senior Backend Engineering Team

---

# 1️⃣ Executive Summary

This document describes the **enterprise-grade authentication and authorization architecture** implemented in our application.

The system provides:

* Stateless JWT-based authentication
* Rotating refresh token mechanism
* Refresh token reuse detection
* Sliding + Absolute session expiration
* Device and IP session binding
* Global session revocation capability
* Enterprise RBAC (Role + Permission model)
* Hardened Spring Security configuration
* Production-ready cookie & CORS strategy

This architecture aligns with patterns used in modern IAM systems and OAuth2 authorization servers while maintaining API statelessness.

---

# 2️⃣ High-Level Architecture

## Authentication & Token Lifecycle

![Image](https://media2.dev.to/dynamic/image/width%3D1600%2Cheight%3D900%2Cfit%3Dcover%2Cgravity%3Dauto%2Cformat%3Dauto/https%3A%2F%2Fdev-to-uploads.s3.amazonaws.com%2Fuploads%2Farticles%2F8wiw2dbjerzq6br66qv8.png)

![Image](https://docs.spring.io/spring-security/reference/_images/servlet/architecture/securityfilterchain.png)

![Image](https://mintlify.s3.us-west-1.amazonaws.com/auth0/docs/images/cdy7uua7fh8z/3sf7RRsy81bt3zcXMnHUSe/2171fdab4ffeb0987c329aa897038abc/rt-and-at.png)

![Image](https://miro.medium.com/1%2Ah9YokLE0Wo3pHJ_yJJroxw.png)

```
Client
   │
   │ 1️⃣ Login (Username/Password)
   ▼
AuthenticationManager
   │
   ▼
Access Token (JWT) + Refresh Token (HttpOnly Cookie)
   │
   ▼
Protected APIs (JWT Filter Validation)
   │
   ▼
Refresh Endpoint (Rotation + Session Validation)
```

### Core Design Choice

* **Access token = Stateless**
* **Refresh token = Stateful**
* **Session tracking = Database-backed**

This hybrid design ensures performance + revocation capability.

---

# 3️⃣ Authentication Model

## 🔹 Access Token (JWT)

### Characteristics

* Short-lived (15 minutes recommended)
* Signed with server secret
* No DB lookup required
* Self-contained claims

### Claims Structure

```json
{
  "sub": "user@email.com",
  "uid": "USR-12345",
  "nonce": "hashed_refresh_value",
  "iat": 1710000000,
  "exp": 1710000900
}
```

### Claim Purpose

| Claim   | Purpose                         |
| ------- | ------------------------------- |
| `sub`   | Username                        |
| `uid`   | Internal unique identifier      |
| `nonce` | Hash of refresh token (binding) |
| `iat`   | Issued timestamp                |
| `exp`   | Expiry timestamp                |

### Design Decision

Access token contains `nonce` derived from refresh token hash.
This prevents stolen refresh tokens from being used independently.

---

## 🔹 Refresh Token

### Characteristics

* 256-bit cryptographically secure random
* Stored:

  * Client: HttpOnly cookie only
  * Server: Hashed form in DB
* Rotated on every refresh
* Never stored in localStorage
* Never sent in response body

### Expiry Strategy

| Type         | Duration | Purpose                 |
| ------------ | -------- | ----------------------- |
| Sliding TTL  | 3 days   | Extends on each refresh |
| Absolute TTL | 30 days  | Hard stop               |

---

# 4️⃣ Session Model

```
UserSession
---------------------------------
sessionId (UUID)
userUniqueId
loginId
refreshTokenHash
loginAt
logoutAt
logoutReason
ipAddress
userAgent
issuedAt
lastRotatedAt
expiresAt (sliding)
absoluteExpiry
revoked (boolean)
```

### Why DB-backed Sessions?

Even though access tokens are stateless, refresh tokens are stateful to allow:

* Global revocation
* Reuse detection
* Device validation
* Abuse detection
* Absolute expiration enforcement

---

# 5️⃣ Security Principles Applied

### ✔ Stateless Access Control

Protected APIs rely exclusively on JWT validation.

No session lookup during normal API execution.

---

### ✔ Refresh Token Rotation

On every refresh:

1. Old refresh token becomes invalid
2. New refresh token is generated
3. DB record is updated
4. Cookie replaced

Prevents replay attacks.

---

### ✔ Token Binding

Access token contains:

```
nonce = SHA256(refreshToken)
```

Validation ensures:

```
access.nonce == hash(stored_refresh)
```

Prevents mixing of stolen tokens.

---

### ✔ Refresh Reuse Detection

If a revoked refresh token is reused:

→ All sessions for that user are revoked immediately.

This protects against:

* Token theft
* Session cloning
* Parallel refresh attacks

---

### ✔ Sliding + Absolute Expiry

* Sliding: Extends by 3 days on valid rotation.
* Absolute: Hard cutoff at 30 days from login.

No infinite session extension possible.

---

### ✔ Abuse Detection

System detects:

* Refresh attempts < 2 seconds apart
* IP address mismatch
* User-Agent mismatch
* Nonce mismatch
* Expired absolute session
* Expired sliding session

Violation results in full session termination.

---

# 6️⃣ Refresh Flow – Final Implementation

## Allowed Conditions

Refresh allowed only if:

* Access token expired
  OR
* Access token expires within 5 minutes

Otherwise:
→ Return existing valid access token.

---

## Refresh Execution Flow

```
1. Extract refresh token from HttpOnly cookie
2. Extract access token from header
3. Parse access claims (even if expired)
4. Validate nonce binding
5. Load session from DB
6. Validate sliding + absolute expiry
7. Validate IP and User-Agent
8. Detect abuse patterns
9. Rotate refresh token
10. Generate new access token
11. Set new secure cookie
```

---

# 7️⃣ Security Policy Matrix

| Scenario                 | System Action          |
| ------------------------ | ---------------------- |
| Refresh token not found  | Reject request         |
| Refresh token revoked    | Kill all user sessions |
| Absolute expiry exceeded | Kill all sessions      |
| Sliding expiry exceeded  | Kill all sessions      |
| Binding mismatch         | Kill all sessions      |
| Rapid refresh abuse      | Kill all sessions      |
| IP mismatch              | Kill all sessions      |
| User-Agent mismatch      | Kill all sessions      |

---

# 8️⃣ RBAC Architecture (Role-Based Access Control)

## Entity Relationship

```
User → Groups → Roles → Permissions
```

## Roles

```
ROLE_ADMIN
ROLE_SUPERADMIN
ROLE_USER
ROLE_GUEST
```

## Permissions

```
user_create
user_update
user_view
user_delete
role_create
group_delete
```

### Implementation Strategy

* Roles stored in DB
* Permissions mapped to roles
* GrantedAuthorities built at authentication
* Method-level annotations enabled

Example:

```java
@PreAuthorize("hasAuthority('user_create')")
```

---

# 9️⃣ Spring Security Configuration

Key Configuration Decisions:

* `SessionCreationPolicy.STATELESS`
* Custom JWT Authentication Filter
* Custom AuthenticationEntryPoint
* Method-level security enabled
* CORS configured with credentials
* CSRF disabled (API mode only)
* Secure cookies enabled for production

---

# 🔟 Cookie Strategy

## Local Environment

* `Secure = false`
* `SameSite = Lax`
* `allowCredentials = true`

## Production

* `Secure = true`
* `SameSite = None`
* `allowCredentials = true`
* HTTPS mandatory

---

# 1️⃣1️⃣ Exception Handling Strategy

### Centralized Handling

* AuthenticationEntryPoint → 401
* GlobalExceptionHandler → 400/403/500

### Custom Exceptions

* JwtAuthenticationException
* RefreshTokenSecurityException
* AccountExpiredException
* LockedException
* DisabledException
* BadCredentialsException

All errors return structured JSON:

```json
{
  "code": "AUTH_401",
  "message": "Access token expired",
  "timestamp": "..."
}
```

---

# 1️⃣2️⃣ Security Hardening Measures

✔ JWT signature validation
✔ Algorithm enforcement (no none algorithm)
✔ Expired token safe parsing
✔ Clock skew tolerance
✔ HttpOnly cookies
✔ No refresh token in localStorage
✔ Refresh token hashing in DB
✔ BCrypt password hashing
✔ Account lock & expiration checks
✔ Duplicate login detection
✔ Absolute session limit
✔ Structured error codes
✔ Session revocation on anomaly

---

# 1️⃣3️⃣ Attack Protection Matrix

| Attack               | Protection                 |
| -------------------- | -------------------------- |
| Token replay         | Rotation + reuse detection |
| Stolen refresh       | Binding + IP/UA validation |
| Brute refresh        | Abuse detection window     |
| Session hijack       | Global session revoke      |
| JWT tampering        | Signature validation       |
| Expired abuse        | 5-minute refresh rule      |
| Token leakage        | HttpOnly cookies           |
| Privilege escalation | Reload UserDetails         |
| Cross-device cloning | Session-bound validation   |

---

# 1️⃣4️⃣ Production Hardening Recommendations

For distributed deployment:

* Use Redis for session store (cluster-safe)
* Enforce HTTPS only
* Enable HSTS
* Rotate JWT signing secrets periodically
* Add API rate limiting
* Implement login attempt throttling
* Add anomaly scoring
* Enable full audit logging
* Introduce MFA for high-risk sessions

---

# 1️⃣5️⃣ Security Strength Assessment

This architecture aligns with:

* OAuth2-style refresh rotation
* Enterprise IAM best practices
* Banking-grade session lifecycle controls
* Google-style refresh reuse detection model

---

# 1️⃣6️⃣ Security Guarantees

The system guarantees:

✔ No indefinite session refresh
✔ Stolen refresh triggers full revocation
✔ Access & refresh tokens cannot be mixed
✔ Sessions bound to device and IP
✔ Refresh abuse blocked
✔ Expired sessions cannot resurrect
✔ JWT integrity strictly enforced
✔ Role & permission enforcement at method level

---
