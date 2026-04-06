# 🔐 Spring Boot + Google Authenticator 2FA — Production Ready

A production-grade reference implementation of:
- **Spring Security 6** stateless JWT authentication
- **Google Authenticator TOTP** two-factor authentication
- **PostgreSQL** database with connection pooling
- Complete entity/DTO/service/controller layers
- Refresh token rotation, audit logging, role-based access
- **Comprehensive Postman collection** for testing

---

## 🚀 Quick Start

### Option 1: PostgreSQL (Production-like)

```bash
# 1. Start PostgreSQL with Docker
docker-compose up -d postgres

# 2. Run the application
./mvnw spring-boot:run

# 3. Test with Postman
# Import: MFA-Demo-Postman-Collection.json
```

### Option 2: H2 In-Memory (Development)

```bash
# Run with dev profile (uses H2, no PostgreSQL needed)
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

# H2 Console: http://localhost:8080/h2-console
```

**Server starts at:** http://localhost:8080

---

## 📦 What's New (PostgreSQL Edition)

### Added Files
- ✅ `docker-compose.yml` - PostgreSQL + pgAdmin containers
- ✅ `setup-database.sql` - Database setup script
- ✅ `MFA-Demo-Postman-Collection.json` - Complete API tests
- ✅ `POSTGRESQL-SETUP.md` - Database setup guide
- ✅ `POSTMAN-GUIDE.md` - API testing guide
- ✅ `application-dev.yml` - H2 profile for development
- ✅ `application-test.yml` - Test configuration

### Updated Files
- ✅ `pom.xml` - PostgreSQL driver added
- ✅ `application.yml` - PostgreSQL configuration
- ✅ `SecurityConfig.java` - Removed H2 console from production

---

## 🗄️ Database Setup

### PostgreSQL (Production)

**Method 1: Docker Compose (Recommended)**

```bash
# Start PostgreSQL
docker-compose up -d postgres

# Verify
docker-compose ps

# Optional: Start pgAdmin GUI
docker-compose up -d pgadmin
# Access: http://localhost:5050
# Email: admin@mfa-demo.local / Password: admin
```

**Connection Details:**
- Host: `localhost`
- Port: `5432`
- Database: `mfa_demo_db`
- Username: `mfa_user`
- Password: `mfa_password`

**Method 2: Manual Installation**

```bash
# Install PostgreSQL, then:
psql -U postgres -f setup-database.sql
```

**📖 Full Guide:** See [POSTGRESQL-SETUP.md](POSTGRESQL-SETUP.md)

### H2 In-Memory (Development)

```bash
# Use dev profile
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

# Access H2 Console
# URL: http://localhost:8080/h2-console
# JDBC URL: jdbc:h2:mem:mfadb
# Username: sa
# Password: (empty)
```

---

## 🧪 Testing with Postman

### Import Collection

1. Open Postman
2. **Import** → Select `MFA-Demo-Postman-Collection.json`
3. Collection appears with 15+ pre-configured requests

### Quick Test Flow

**1. Register User**
```
POST /api/v1/auth/register
Body: { username, email, password, confirmPassword }
→ Returns tokens (auto-saved to variables)
```

**2. Get Profile**
```
GET /api/v1/users/me
Authorization: Bearer {{accessToken}}
→ Shows user info
```

**3. Setup 2FA**
```
POST /api/v1/2fa/setup
→ Returns QR code (base64 PNG)
```

**4. Scan QR Code**
- Copy `qrCodeDataUri` from response
- Paste in browser → Scan with Google Authenticator

**5. Enable 2FA**
```
POST /api/v1/2fa/enable
Body: { "code": "123456" }  ← From Google Authenticator
→ 2FA enabled
```

**6. Login with 2FA**
```
POST /api/v1/auth/login
Body: { username, password, totpCode: "123456" }
→ Returns tokens
```

**📖 Full Guide:** See [POSTMAN-GUIDE.md](POSTMAN-GUIDE.md)

---

## 🔑 Default Credentials

### Admin Account (Auto-Seeded)

| Field | Value |
|---|---|
| Username | `admin` |
| Password | `Admin@12345` |
| Role | `ROLE_ADMIN` |

### Test Account (Create via API)

| Field | Value |
|---|---|
| Username | `testuser` |
| Password | `Test@1234` |
| Role | `ROLE_USER` |

**Password Requirements:**
- Minimum 8 characters
- At least one uppercase letter
- At least one lowercase letter  
- At least one digit
- At least one special character (@$!%*?&#^()_+=-)

---

## 📁 Project Structure

```
src/main/java/com/mfa/demo/
│
├── MfaDemoApplication.java
│
├── config/
│   ├── AppConfig.java            ← @EnableAsync, @EnableScheduling
│   ├── DataSeeder.java           ← Seeds admin user on startup
│   ├── JwtProperties.java        ← Binds app.jwt.* YAML props
│   ├── SecurityConfig.java       ← Full Spring Security config
│   └── TotpProperties.java       ← Binds app.totp.* YAML props
│
├── controller/
│   ├── AuthController.java       ← /register /login /refresh /logout
│   ├── TotpController.java       ← /2fa/setup /enable /disable /verify
│   └── UserController.java       ← /users/me  /users/me/audit
│
├── dto/
│   ├── request/
│   │   ├── LoginRequest.java
│   │   ├── RefreshTokenRequest.java
│   │   ├── RegisterRequest.java
│   │   └── TotpVerifyRequest.java
│   └── response/
│       ├── ApiErrorResponse.java
│       ├── ApiSuccessResponse.java
│       ├── AuthResponse.java
│       ├── TotpSetupResponse.java
│       └── UserProfileResponse.java
│
├── entity/
│   ├── AuditLog.java             ← Immutable event log
│   ├── RefreshToken.java         ← Rotating refresh token
│   ├── Role.java                 ← ROLE_USER / ROLE_ADMIN
│   └── User.java                 ← Implements UserDetails
│
├── exception/
│   ├── BadCredentialsException.java
│   ├── GlobalExceptionHandler.java
│   ├── InvalidRefreshTokenException.java
│   ├── InvalidTotpCodeException.java
│   ├── PasswordMismatchException.java
│   ├── TotpNotEnabledException.java
│   ├── UserAlreadyExistsException.java
│   └── UserNotFoundException.java
│
├── filter/
│   └── JwtAuthenticationFilter.java
│
├── repository/
│   ├── AuditLogRepository.java
│   ├── RefreshTokenRepository.java
│   └── UserRepository.java
│
├── security/
│   └── JwtService.java           ← Token create / parse / validate
│
├── service/
│   ├── AuthService.java
│   ├── AuditService.java
│   ├── TotpService.java
│   ├── UserService.java
│   └── impl/
│       ├── AuthServiceImpl.java
│       ├── AuditServiceImpl.java
│       ├── TotpServiceImpl.java
│       └── UserServiceImpl.java
│
└── util/
    ├── TotpUtil.java             ← Google Authenticator + QR code
    └── UserMapper.java           ← MapStruct entity→DTO
```

---

## 🚀 Quick Start

```bash
# Requires Java 17+
./mvnw spring-boot:run
```

Server starts at **http://localhost:8080**

### With PostgreSQL (Recommended)

```bash
# 1. Start database
docker-compose up -d postgres

# 2. Run application  
./mvnw spring-boot:run

# 3. Import Postman collection and test!
```

### With H2 (No PostgreSQL needed)

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

---

## 🔗 Quick Links

| Resource | Link |
|----------|------|
| **API Docs** | Below in this README |
| **PostgreSQL Setup** | [POSTGRESQL-SETUP.md](POSTGRESQL-SETUP.md) |
| **Postman Testing** | [POSTMAN-GUIDE.md](POSTMAN-GUIDE.md) |
| **Postman Collection** | `MFA-Demo-Postman-Collection.json` |
| **Database Script** | `setup-database.sql` |
| **Docker Compose** | `docker-compose.yml` |

**Seeded credentials**

| Field | Value |
|---|---|
| Username | `admin` |
| Password | `Admin@12345` |
| Role | `ROLE_ADMIN` |

---

## 🔑 Complete Workflow

### 1 — Register

```http
POST /api/v1/auth/register
Content-Type: application/json

{
  "username":        "alice",
  "email":           "alice@example.com",
  "password":        "Alice@1234",
  "confirmPassword": "Alice@1234"
}
```

Response `201`:
```json
{
  "success": true,
  "message": "Registration successful",
  "data": {
    "accessToken":  "<JWT>",
    "refreshToken": "<UUID>",
    "tokenType":    "Bearer",
    "userId":       1,
    "username":     "alice",
    "email":        "alice@example.com",
    "role":         "ROLE_USER",
    "totpEnabled":  false
  }
}
```

---

### 2 — Login (no 2FA yet)

```http
POST /api/v1/auth/login
Content-Type: application/json

{
  "username": "alice",
  "password": "Alice@1234"
}
```

Response `200` → contains `accessToken` + `refreshToken`.

---

### 3 — Setup Google Authenticator

```http
POST /api/v1/2fa/setup
Authorization: Bearer <accessToken>
```

Response `200`:
```json
{
  "data": {
    "qrCodeDataUri":    "data:image/png;base64,iVBOR...",
    "manualEntrySecret": "JBSWY3DPEHPK3PXP",
    "otpauthUri":       "otpauth://totp/MFA-Demo:alice?secret=...",
    "message":          "Scan the QR code then call /enable with your first code."
  }
}
```

**Render the `qrCodeDataUri` in a browser:**
```html
<img src="data:image/png;base64,iVBOR..." />
```
Scan with **Google Authenticator** (or Authy).

---

### 4 — Confirm & Enable 2FA

Submit the first 6-digit code from the app:

```http
POST /api/v1/2fa/enable
Authorization: Bearer <accessToken>
Content-Type: application/json

{ "code": "123456" }
```

Response `200` → `"Two-factor authentication has been enabled."`

---

### 5 — Login with 2FA

**Step A** — Submit credentials only:
```http
POST /api/v1/auth/login
{ "username": "alice", "password": "Alice@1234" }
```
Response `202` — `"totpRequired": true`, **no tokens yet**.

**Step B** — Re-submit with current code:
```http
POST /api/v1/auth/login
{
  "username":  "alice",
  "password":  "Alice@1234",
  "totpCode":  "123456"
}
```
Response `200` → full token pair issued.

---

### 6 — Refresh Tokens

```http
POST /api/v1/auth/refresh
Content-Type: application/json

{ "refreshToken": "<UUID from login>" }
```
Old token is revoked; new pair returned.

---

### 7 — Logout

```http
POST /api/v1/auth/logout
Authorization: Bearer <accessToken>
```
All refresh tokens for the user are revoked.

---

### 8 — Disable 2FA

```http
POST /api/v1/2fa/disable
Authorization: Bearer <accessToken>
```

---

### 9 — View Audit Log

```http
GET /api/v1/users/me/audit
Authorization: Bearer <accessToken>
```

---

## 📋 All Endpoints

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/api/v1/auth/register` | Public | Create account |
| POST | `/api/v1/auth/login` | Public | Login (+ optional TOTP) |
| POST | `/api/v1/auth/refresh` | Public | Rotate tokens |
| POST | `/api/v1/auth/logout` | Bearer | Revoke refresh tokens |
| POST | `/api/v1/2fa/setup` | Bearer | Generate QR code |
| POST | `/api/v1/2fa/enable` | Bearer | Confirm & activate 2FA |
| POST | `/api/v1/2fa/disable` | Bearer | Remove 2FA |
| POST | `/api/v1/2fa/verify` | Bearer | Stand-alone code check |
| GET | `/api/v1/users/me` | Bearer | My profile |
| GET | `/api/v1/users/me/audit` | Bearer | My audit log |
| GET | `/api/v1/users/{username}` | ADMIN | Any user profile |

---

## 🏗️ Architecture Decisions

| Concern | Decision |
|---|---|
| Sessions | Stateless (JWT) — `SessionCreationPolicy.STATELESS` |
| CSRF | Disabled — not needed with JWT |
| Password hashing | BCrypt with strength 12 |
| JWT algorithm | HMAC-SHA256 |
| Access token TTL | 24 h (configurable) |
| Refresh token TTL | 7 d, rotated on every use |
| TOTP window | ±1 interval (tolerates 30s clock skew) |
| Audit | Written in `REQUIRES_NEW` tx — never lost |
| Role-based access | `@EnableMethodSecurity` + `@PreAuthorize` |

---

## ⚙️ Configuration Reference (`application.yml`)

```yaml
app:
  jwt:
    secret: <64-char hex string>
    expiration-ms: 86400000       # 24 h
    refresh-expiration-ms: 604800000  # 7 d

  totp:
    issuer: MyApp        # shown in Google Authenticator
    window-size: 1       # ±30s tolerance
    qr-width: 300
    qr-height: 300
```

---

## 🧪 Running Tests

```bash
./mvnw test
```

8 integration tests covering: context load, register, duplicate register, password mismatch, login success, wrong password, protected endpoint without token, protected endpoint with token.

---

## 🔄 Next Steps for Production

- [ ] Replace H2 with PostgreSQL / MySQL
- [ ] Store JWT secret in Vault / AWS Secrets Manager
- [ ] Add rate limiting on `/auth/login` (Bucket4j / Spring Cloud Gateway)
- [ ] Add TOTP backup codes (one-time recovery codes)
- [ ] Email verification on registration
- [ ] Password reset flow
- [ ] Docker / docker-compose setup
- [ ] Kubernetes manifests
