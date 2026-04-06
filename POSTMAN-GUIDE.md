# Postman Testing Guide

Complete guide to testing the MFA Demo API using Postman.

---

## 📥 Import Collection

### Method 1: Import File

1. Open Postman
2. Click **Import** button (top left)
3. Select **File** → Choose `MFA-Demo-Postman-Collection.json`
4. Click **Import**

### Method 2: Drag & Drop

1. Open Postman
2. Drag `MFA-Demo-Postman-Collection.json` into Postman window
3. Collection appears in left sidebar

---

## ⚙️ Configure Collection

The collection uses variables that auto-populate from API responses.

### Collection Variables (Pre-configured)

| Variable | Default Value | Description |
|----------|---------------|-------------|
| `baseUrl` | `http://localhost:8080` | API base URL |
| `accessToken` | _(auto-set)_ | JWT access token |
| `refreshToken` | _(auto-set)_ | Refresh token |
| `username` | `testuser` | Test username |
| `userId` | _(auto-set)_ | User ID |

### View/Edit Variables

1. Click collection **"MFA Demo - Complete API Collection"**
2. Click **Variables** tab
3. Modify as needed
4. Click **Save**

---

## 🧪 Testing Workflows

### Workflow 1: Register → Login → Profile (No 2FA)

This is the simplest flow for testing basic authentication.

#### Step 1: Register New User

**Endpoint:** `1. Authentication` → `Register New User`

1. Click the request
2. Review the JSON body (or change username/email)
3. Click **Send**
4. ✅ Expect `201 Created`
5. ✅ Check response has `accessToken` and `refreshToken`
6. ✅ Variables auto-populated

**Sample Response:**
```json
{
  "success": true,
  "message": "Registration successful",
  "data": {
    "accessToken": "eyJhbGc...",
    "refreshToken": "a1b2c3d4-...",
    "tokenType": "Bearer",
    "userId": 1,
    "username": "testuser",
    "email": "testuser@example.com",
    "role": "ROLE_USER",
    "totpEnabled": false
  }
}
```

#### Step 2: Get My Profile

**Endpoint:** `3. User Profile & Audit` → `Get My Profile`

1. Click the request
2. Notice **Authorization** tab → Type: `Bearer Token` → Token: `{{accessToken}}`
3. Click **Send**
4. ✅ Expect `200 OK`

**Sample Response:**
```json
{
  "success": true,
  "message": "Profile retrieved",
  "data": {
    "id": 1,
    "username": "testuser",
    "email": "testuser@example.com",
    "role": "ROLE_USER",
    "totpEnabled": false,
    "createdAt": "2025-03-08T10:30:00Z",
    "updatedAt": "2025-03-08T10:30:00Z"
  }
}
```

#### Step 3: Logout

**Endpoint:** `1. Authentication` → `Logout`

1. Click **Send**
2. ✅ Expect `200 OK`
3. All refresh tokens are now revoked

---

### Workflow 2: Setup 2FA Flow

Complete 2FA setup from start to finish.

#### Step 1: Login

**Endpoint:** `1. Authentication` → `Login (No 2FA)`

1. Update body with your username/password
2. Click **Send**
3. ✅ Tokens saved to variables

#### Step 2: Setup 2FA

**Endpoint:** `2. Two-Factor Authentication` → `Setup 2FA (Generate QR Code)`

1. Click **Send**
2. ✅ Expect `200 OK`
3. Copy the `qrCodeDataUri` from response

**Example response:**
```json
{
  "data": {
    "qrCodeDataUri": "data:image/png;base64,iVBORw0KG...",
    "manualEntrySecret": "JBSWY3DPEHPK3PXP",
    "otpauthUri": "otpauth://totp/MFA-Demo:testuser?secret=..."
  }
}
```

#### Step 3: Display QR Code

**Option A - Browser:**
1. Copy entire `qrCodeDataUri` value
2. Open new browser tab
3. Paste into address bar
4. Press Enter → QR code displays

**Option B - Manual Entry:**
1. Open Google Authenticator app
2. Tap **+** → **Enter a setup key**
3. Account: `testuser`
4. Key: `JBSWY3DPEHPK3PXP` (from `manualEntrySecret`)
5. Type: **Time based**

#### Step 4: Scan with Google Authenticator

1. Open Google Authenticator (or Authy, Microsoft Authenticator, etc.)
2. Tap **+** or **Add**
3. Choose **Scan QR code**
4. Scan the QR code from browser
5. App now shows 6-digit codes

#### Step 5: Enable 2FA

**Endpoint:** `2. Two-Factor Authentication` → `Enable 2FA (Confirm with Code)`

1. Look at Google Authenticator
2. Copy the current 6-digit code (e.g., `582341`)
3. In Postman, update request body:
   ```json
   {
     "code": "582341"
   }
   ```
4. Click **Send** (quickly, code expires in 30 seconds!)
5. ✅ Expect `200 OK`

#### Step 6: Logout and Test 2FA Login

**6a. Logout:**

**Endpoint:** `1. Authentication` → `Logout`
- Click **Send**

**6b. Login Step 1 (credentials only):**

**Endpoint:** `1. Authentication` → `Login (With 2FA - Step 1)`
1. Click **Send**
2. ✅ Expect `202 Accepted`
3. ✅ Response: `"totpRequired": true`
4. ✅ NO tokens issued yet

**Sample Response:**
```json
{
  "success": false,
  "message": "2FA code required",
  "data": {
    "username": "testuser",
    "totpEnabled": true,
    "totpRequired": true,
    "message": "2FA code required. Please re-submit your login with the TOTP code."
  }
}
```

**6c. Login Step 2 (with TOTP):**

**Endpoint:** `1. Authentication` → `Login (With 2FA - Step 2)`
1. Get fresh code from Google Authenticator
2. Update body:
   ```json
   {
     "username": "testuser",
     "password": "Test@1234",
     "totpCode": "123456"  ← Replace with current code
   }
   ```
3. Click **Send**
4. ✅ Expect `200 OK`
5. ✅ Full token response returned

---

### Workflow 3: Token Refresh

Test the refresh token flow.

#### Step 1: Login

Get initial tokens (any login endpoint)

#### Step 2: Wait or Manually Expire

For testing, you can just use refresh immediately.

#### Step 3: Refresh Token

**Endpoint:** `1. Authentication` → `Refresh Token`

1. Click **Send**
2. ✅ Expect `200 OK`
3. ✅ New `accessToken` and `refreshToken` in response
4. ✅ Variables auto-updated
5. ✅ Old refresh token is now revoked

**Sample Response:**
```json
{
  "success": true,
  "message": "Tokens refreshed successfully",
  "data": {
    "accessToken": "eyJhbGc...",
    "refreshToken": "new-uuid-...",
    "tokenType": "Bearer",
    "userId": 1,
    "username": "testuser",
    ...
  }
}
```

#### Step 4: Verify Old Token is Invalid

1. Manually save the old refresh token
2. Try using it again → ✅ Expect `401 Unauthorized`

---

### Workflow 4: Admin Access

Test role-based authorization.

#### Step 1: Login as Admin

**Endpoint:** `1. Authentication` → `Login as Admin`

Default credentials:
- Username: `admin`
- Password: `Admin@12345`

1. Click **Send**
2. ✅ Response shows `"role": "ROLE_ADMIN"`

#### Step 2: Access Admin Endpoint

**Endpoint:** `3. User Profile & Audit` → `Get User Profile (Admin Only)`

1. Update path variable: `:username` → `testuser`
2. Click **Send**
3. ✅ Expect `200 OK` (because you're admin)

#### Step 3: Try as Regular User (Should Fail)

1. Login as regular user first (not admin)
2. Try the same admin endpoint
3. ✅ Expect `403 Forbidden`

---

### Workflow 5: Audit Log

View security event history.

#### Step 1: Perform Various Actions

Do a few operations:
- Login
- Setup 2FA
- Enable 2FA
- Verify code (success/failure)
- Refresh token
- Logout

#### Step 2: Get Audit Log

**Endpoint:** `3. User Profile & Audit` → `Get My Audit Log`

1. Click **Send**
2. ✅ Expect `200 OK`
3. ✅ Array of audit events

**Sample Response:**
```json
{
  "success": true,
  "message": "Audit log retrieved",
  "data": [
    {
      "id": 10,
      "eventType": "LOGOUT",
      "detail": null,
      "ipAddress": null,
      "createdAt": "2025-03-08T11:30:00Z"
    },
    {
      "id": 9,
      "eventType": "TOKEN_REFRESHED",
      "detail": null,
      "ipAddress": null,
      "createdAt": "2025-03-08T11:25:00Z"
    },
    {
      "id": 8,
      "eventType": "TOTP_ENABLED",
      "detail": null,
      "ipAddress": null,
      "createdAt": "2025-03-08T11:20:00Z"
    },
    ...
  ]
}
```

---

## 🧩 Common Testing Scenarios

### Test Invalid Credentials

**Endpoint:** Any login endpoint

**Body:**
```json
{
  "username": "testuser",
  "password": "WrongPassword!"
}
```

**Expected:** `401 Unauthorized`

```json
{
  "status": 401,
  "error": "Unauthorized",
  "message": "Invalid username or password",
  "timestamp": "2025-03-08T10:00:00Z"
}
```

---

### Test Expired/Invalid TOTP Code

**Endpoint:** `Enable 2FA` or `Verify TOTP Code`

**Body:**
```json
{
  "code": "000000"
}
```

**Expected:** `400 Bad Request`

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid TOTP code. Please try again.",
  "timestamp": "2025-03-08T10:00:00Z"
}
```

---

### Test Password Validation

**Endpoint:** Register New User

**Test Cases:**

**Too Short:**
```json
{
  "username": "user123",
  "email": "user@test.com",
  "password": "Pass@1",
  "confirmPassword": "Pass@1"
}
```
✅ Expect: `400 - Password must be 8–100 characters`

**No Special Character:**
```json
{
  "password": "Password1234",
  "confirmPassword": "Password1234"
}
```
✅ Expect: `400 - Password must contain special character`

**Passwords Don't Match:**
```json
{
  "password": "Password@123",
  "confirmPassword": "Different@123"
}
```
✅ Expect: `400 - Password and confirm-password do not match`

---

### Test Protected Endpoints Without Token

**Endpoint:** Any protected endpoint (Profile, 2FA, etc.)

**Steps:**
1. Remove Bearer token from Authorization header
2. Click **Send**

**Expected:** `403 Forbidden`

---

### Test With Expired Token

**Endpoint:** Any protected endpoint

**Steps:**
1. Manually set an old/invalid token in Authorization
2. Click **Send**

**Expected:** `403 Forbidden`

---

## 📊 Postman Test Scripts Explained

The collection includes automated test scripts.

### Example: Register Request

**Test Tab contains:**
```javascript
if (pm.response.code === 201) {
    const jsonData = pm.response.json();
    if (jsonData.data) {
        pm.collectionVariables.set('accessToken', jsonData.data.accessToken);
        pm.collectionVariables.set('refreshToken', jsonData.data.refreshToken);
        pm.collectionVariables.set('userId', jsonData.data.userId);
        pm.collectionVariables.set('username', jsonData.data.username);
        console.log('✅ Registered successfully');
        console.log('Access Token:', jsonData.data.accessToken);
    }
}

pm.test('Status code is 201', () => {
    pm.response.to.have.status(201);
});

pm.test('Response has access token', () => {
    pm.expect(pm.response.json().data.accessToken).to.exist;
});
```

**This script:**
1. Saves tokens to collection variables (auto-used in other requests)
2. Logs success message
3. Runs automated assertions
4. Displays results in **Test Results** tab

### View Test Results

After sending a request:
1. Click **Test Results** tab (bottom panel)
2. See which tests passed ✅ or failed ❌
3. Check **Console** (View → Show Postman Console) for logs

---

## 🔄 Running Collection with Collection Runner

Test all endpoints sequentially.

### Setup

1. Click collection **"MFA Demo - Complete API Collection"**
2. Click **Run** button
3. Select which requests to run
4. Click **Run MFA Demo - Complete API Collection**

### Run Order for Full Test

Recommended order:
1. ✅ Register New User
2. ✅ Get My Profile
3. ✅ Setup 2FA
4. ✅ Enable 2FA (update TOTP code first!)
5. ✅ Logout
6. ✅ Login (With 2FA - Step 2)
7. ✅ Get My Audit Log
8. ✅ Refresh Token
9. ✅ Logout

### View Results

- **Passed/Failed count** displayed
- Click each request to see details
- Export results if needed

---

## 💡 Tips & Best Practices

### 1. Use Environments for Multiple Servers

Create environments for different deployments:

**Dev Environment:**
- `baseUrl`: `http://localhost:8080`

**Staging Environment:**
- `baseUrl`: `https://staging.mfa-demo.com`

**Production Environment:**
- `baseUrl`: `https://api.mfa-demo.com`

### 2. Save Responses as Examples

After successful requests:
1. Click **Save Response** → **Save as example**
2. Other developers can see expected responses

### 3. Use Pre-request Scripts

Automatically generate fresh TOTP codes (advanced - requires library):
```javascript
// In Pre-request Script tab
// (Requires external TOTP library - for demo purposes only)
```

### 4. Monitor API Performance

Check response times in test results:
```javascript
pm.test("Response time is less than 500ms", () => {
    pm.expect(pm.response.responseTime).to.be.below(500);
});
```

### 5. Chain Requests

Variables allow chaining without manual copy-paste:
- Register → Profile (uses auto-saved `accessToken`)
- Login → 2FA Setup → Enable (all use same session)

---

## 🐛 Troubleshooting

### Connection Refused

**Error:** `Could not send request`

**Solutions:**
1. Check application is running: `mvn spring-boot:run`
2. Verify URL in `baseUrl` variable
3. Check port `8080` is not in use

### 401 Unauthorized on Protected Endpoints

**Cause:** Missing or invalid token

**Solutions:**
1. Login first to get fresh token
2. Check `accessToken` variable is set
3. Verify Authorization header: `Bearer {{accessToken}}`

### 403 Forbidden

**Cause:** Valid token but insufficient permissions

**Solutions:**
1. For admin endpoints, login as admin
2. Check user role in profile response

### TOTP Code Invalid

**Causes:**
- Code expired (30-second window)
- Wrong code copied
- Time sync issue

**Solutions:**
1. Get fresh code from Google Authenticator
2. Send request immediately
3. Check device time is synchronized

### Variables Not Auto-Saving

**Cause:** Test scripts not executing

**Solutions:**
1. Check **Test Results** tab for errors
2. Ensure collection variables exist
3. Re-import collection if needed

---

## 📖 Next Steps

After testing with Postman:

1. ✅ All endpoints working
2. ✅ 2FA flow tested
3. ✅ Token refresh working
4. ▶️ **Integrate with frontend**
5. ▶️ **Add more test scenarios**
6. ▶️ **Setup CI/CD with Newman** (Postman CLI)

---

## 🔗 Resources

- [Postman Documentation](https://learning.postman.com/)
- [Writing Tests in Postman](https://learning.postman.com/docs/writing-scripts/test-scripts/)
- [Newman - Postman CLI](https://github.com/postmanlabs/newman)
- [Google Authenticator](https://support.google.com/accounts/answer/1066447)
