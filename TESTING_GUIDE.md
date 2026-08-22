# Testing Guide - IHS Authentication API

## API Testing with cURL Commands

### 1. Register as WORKER

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "doctor_john",
    "email": "john.doctor@ihs.com",
    "password": "SecurePass123!",
    "confirmPassword": "SecurePass123!",
    "role": "WORKER"
  }'
```

**Expected Response (201 Created):**
```json
{
  "success": true,
  "message": "Registration successful. Please login with your credentials.",
  "data": {
    "id": 1,
    "username": "doctor_john",
    "email": "john.doctor@ihs.com",
    "role": "WORKER",
    "isActive": true,
    "createdAt": "2026-08-22T10:30:00",
    "updatedAt": "2026-08-22T10:30:00"
  }
}
```

---

### 2. Register as APPLICANT

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "patient_ram",
    "email": "ram.patient@ihs.com",
    "password": "PatientPass123!",
    "confirmPassword": "PatientPass123!",
    "role": "APPLICANT"
  }'
```

---

### 3. Login as WORKER

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "doctor_john",
    "password": "SecurePass123!",
    "role": "WORKER"
  }'
```

**Expected Response (200 OK):**
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "userId": 1,
    "username": "doctor_john",
    "email": "john.doctor@ihs.com",
    "role": "WORKER",
    "token": "eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCJ9.eyJ1c2VySWQiOjEsInJvbGUiOiJXT1JLRVIiLCJzdWIiOiJkb2N0b3Jfam9obiIsImlhdCI6MTY5MjcwODYwMCwiZXhwIjoxNjkyNzk1MDAwfQ.signature...",
    "message": "Login successful"
  }
}
```

Copy the token from the response for subsequent requests.

---

### 4. Login as APPLICANT

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "patient_ram",
    "password": "PatientPass123!",
    "role": "APPLICANT"
  }'
```

---

### 5. Validate Token

Replace `<TOKEN>` with the JWT token received from login:

```bash
curl -X GET http://localhost:8080/api/auth/validate-token \
  -H "Authorization: Bearer <TOKEN>"
```

**Example:**
```bash
curl -X GET http://localhost:8080/api/auth/validate-token \
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCJ9.eyJ1c2VySWQiOjEsInJvbGUiOiJXT1JLRVIiLCJzdWIiOiJkb2N0b3Jfam9obiIsImlhdCI6MTY5MjcwODYwMCwiZXhwIjoxNjkyNzk1MDAwfQ.signature..."
```

**Expected Response (200 OK):**
```json
{
  "success": true,
  "message": "Token is valid",
  "data": {
    "success": true,
    "message": "userId: 1, username: doctor_john, role: WORKER"
  }
}
```

---

### 6. Logout

```bash
curl -X POST http://localhost:8080/api/auth/logout \
  -H "Authorization: Bearer <TOKEN>"
```

**Expected Response (200 OK):**
```json
{
  "success": true,
  "message": "Logout successful"
}
```

---

## Error Test Cases

### Test 1: Register with existing username

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "doctor_john",
    "email": "another@example.com",
    "password": "Pass123!",
    "confirmPassword": "Pass123!",
    "role": "WORKER"
  }'
```

**Expected Response (400 Bad Request):**
```json
{
  "success": false,
  "message": "Username already exists"
}
```

---

### Test 2: Password mismatch during registration

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "new_user",
    "email": "new@example.com",
    "password": "Pass123",
    "confirmPassword": "DifferentPass123",
    "role": "WORKER"
  }'
```

**Expected Response (400 Bad Request):**
```json
{
  "success": false,
  "message": "Passwords do not match"
}
```

---

### Test 3: Wrong password during login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "doctor_john",
    "password": "WrongPassword",
    "role": "WORKER"
  }'
```

**Expected Response (401 Unauthorized):**
```json
{
  "success": false,
  "message": "Invalid password"
}
```

---

### Test 4: Login with wrong role

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "doctor_john",
    "password": "SecurePass123!",
    "role": "APPLICANT"
  }'
```

**Expected Response (401 Unauthorized):**
```json
{
  "success": false,
  "message": "Invalid username or role"
}
```

---

### Test 5: Login with non-existent user

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "nonexistent_user",
    "password": "AnyPass123",
    "role": "WORKER"
  }'
```

**Expected Response (401 Unauthorized):**
```json
{
  "success": false,
  "message": "Invalid username or role"
}
```

---

### Test 6: Validate with invalid token

```bash
curl -X GET http://localhost:8080/api/auth/validate-token \
  -H "Authorization: Bearer invalid_token_here"
```

**Expected Response (401 Unauthorized):**
```json
{
  "success": false,
  "message": "Invalid or expired token"
}
```

---

### Test 7: Logout without token

```bash
curl -X POST http://localhost:8080/api/auth/logout
```

**Expected Response (400 Bad Request):**
```json
{
  "success": false,
  "message": "Token is required"
}
```

---

## API Testing Workflow

### Complete User Journey Test

1. **Register a new user**
   ```bash
   # Register with WORKER role
   curl -X POST http://localhost:8080/api/auth/register \
     -H "Content-Type: application/json" \
     -d '{"username":"test_worker","email":"worker@test.com","password":"Test@123","confirmPassword":"Test@123","role":"WORKER"}'
   ```

2. **Login with the user**
   ```bash
   # Login should return a token
   curl -X POST http://localhost:8080/api/auth/login \
     -H "Content-Type: application/json" \
     -d '{"username":"test_worker","password":"Test@123","role":"WORKER"}'
   ```

3. **Validate the token** (Use token from login response)
   ```bash
   curl -X GET http://localhost:8080/api/auth/validate-token \
     -H "Authorization: Bearer <TOKEN_FROM_LOGIN>"
   ```

4. **Logout**
   ```bash
   curl -X POST http://localhost:8080/api/auth/logout \
     -H "Authorization: Bearer <TOKEN_FROM_LOGIN>"
   ```

5. **Try to validate expired token**
   ```bash
   curl -X GET http://localhost:8080/api/auth/validate-token \
     -H "Authorization: Bearer <TOKEN_FROM_LOGIN>"
   ```

---

## CSV Test Data

Use this data to quickly test multiple users:

| Username | Email | Password | Role | Action |
|----------|-------|----------|------|--------|
| worker_1 | worker1@ihs.com | Worker@123 | WORKER | Register & Login |
| worker_2 | worker2@ihs.com | Worker@456 | WORKER | Register & Login |
| applicant_1 | applicant1@ihs.com | Applicant@123 | APPLICANT | Register & Login |
| applicant_2 | applicant2@ihs.com | Applicant@456 | APPLICANT | Register & Login |

---

## Debugging Tips

### Check API Status
```bash
curl -v http://localhost:8080/api/auth/register
```

### View Request Headers
```bash
curl -i -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"test","password":"test","role":"WORKER"}'
```

### Pretty Print JSON Response
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"test","password":"test","role":"WORKER"}' | jq
```

### Decode JWT Token
Online tool: https://jwt.io

Paste your token to see the payload and verify the claims.

---

## Expected HTTP Status Codes

| Scenario | Status Code |
|----------|-------------|
| Successful registration | 201 |
| Successful login | 200 |
| Successful logout | 200 |
| Successful token validation | 200 |
| Bad request (validation failure) | 400 |
| Unauthorized (auth failure) | 401 |
| Server error | 500 |

---

## Notes

- Always replace `<TOKEN>` with actual JWT token from login response
- Token expires after 24 hours by default
- After logout, use the same token to verify it still works (it will since we're doing stateless JWT)
- For production, implement token blacklisting
- Keep token secure, never expose in logs or version control
