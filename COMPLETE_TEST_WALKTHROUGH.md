# Complete Test Walkthrough - IHS Authentication System

## 🎯 End-to-End Testing Guide

This guide walks you through testing the complete authentication system for the IHS application.

---

## Prerequisites

✅ PostgreSQL running on localhost:5432  
✅ Database created: `IHS_DEV`  
✅ Application built and running: `mvn spring-boot:run`  
✅ Application accessible at: `http://localhost:8080`  
✅ curl or Postman installed  

---

## Test Scenario 1: Complete User Journey - WORKER Registration and Login

### Step 1.1: Register a New Worker

**Test:** Register a new healthcare worker

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "dr_smith",
    "email": "dr.smith@ihs.gov.in",
    "password": "DocPass@2026",
    "confirmPassword": "DocPass@2026",
    "role": "WORKER"
  }'
```

**Expected Response:**
```json
{
  "success": true,
  "message": "Registration successful. Please login with your credentials.",
  "data": {
    "id": 1,
    "username": "dr_smith",
    "email": "dr.smith@ihs.gov.in",
    "role": "WORKER",
    "isActive": true,
    "createdAt": "2026-08-22T10:30:00",
    "updatedAt": "2026-08-22T10:30:00"
  }
}
```

**✅ Success Criteria:**
- Status code: 201 Created
- `success: true`
- User object returned with all fields
- `createdAt` and `updatedAt` timestamps present

---

### Step 1.2: Login as Worker

**Test:** Login with the newly registered worker credentials

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "dr_smith",
    "password": "DocPass@2026",
    "role": "WORKER"
  }'
```

**Expected Response:**
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "userId": 1,
    "username": "dr_smith",
    "email": "dr.smith@ihs.gov.in",
    "role": "WORKER",
    "token": "eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCJ9.eyJ1c2VySWQiOjEsInJvbGUiOiJXT1JLRVIiLCJzdWIiOiJkcl9zbWl0aCIsImlhdCI6MTY5MjcwODYwMCwiZXhwIjoxNjkyNzk1MDAwfQ.signature...",
    "message": "Login successful"
  }
}
```

**✅ Success Criteria:**
- Status code: 200 OK
- `success: true`
- User info returned
- JWT token present and starts with "eyJ"
- Token can be decoded

**📝 Note:** Copy the token for next tests

---

### Step 1.3: Validate Token

**Test:** Validate the JWT token received from login

```bash
curl -X GET http://localhost:8080/api/auth/validate-token \
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCJ9.eyJ1c2VySWQiOjEsInJvbGUiOiJXT1JLRVIiLCJzdWIiOiJkcl9zbWl0aCIsImlhdCI6MTY5MjcwODYwMCwiZXhwIjoxNjkyNzk1MDAwfQ.signature..."
```

**Expected Response:**
```json
{
  "success": true,
  "message": "Token is valid",
  "data": {
    "success": true,
    "message": "userId: 1, username: dr_smith, role: WORKER"
  }
}
```

**✅ Success Criteria:**
- Status code: 200 OK
- `success: true`
- Token validity confirmed
- User info extracted and displayed

---

### Step 1.4: Logout

**Test:** Logout the user

```bash
curl -X POST http://localhost:8080/api/auth/logout \
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCJ9.eyJ1c2VySWQiOjEsInJvbGUiOiJXT1JLRVIiLCJzdWIiOiJkcl9zbWl0aCIsImlhdCI6MTY5MjcwODYwMCwiZXhwIjoxNjkyNzk1MDAwfQ.signature..."
```

**Expected Response:**
```json
{
  "success": true,
  "message": "Logout successful"
}
```

**✅ Success Criteria:**
- Status code: 200 OK
- `success: true`
- Logout message confirmed

---

## Test Scenario 2: Complete User Journey - APPLICANT Registration and Login

### Step 2.1: Register a New Applicant

**Test:** Register a new applicant/patient

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "ram_patel",
    "email": "ram.patel@example.com",
    "password": "PatientPass@123",
    "confirmPassword": "PatientPass@123",
    "role": "APPLICANT"
  }'
```

**Expected Response:**
```json
{
  "success": true,
  "message": "Registration successful. Please login with your credentials.",
  "data": {
    "id": 2,
    "username": "ram_patel",
    "email": "ram.patel@example.com",
    "role": "APPLICANT",
    "isActive": true,
    "createdAt": "2026-08-22T10:35:00",
    "updatedAt": "2026-08-22T10:35:00"
  }
}
```

---

### Step 2.2: Login as Applicant

**Test:** Login with the applicant credentials

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "ram_patel",
    "password": "PatientPass@123",
    "role": "APPLICANT"
  }'
```

**✅ Success Criteria:**
- Status code: 200 OK
- Token received
- Role is "APPLICANT"

---

## Test Scenario 3: Validation Error Test Cases

### Test 3.1: Duplicate Username

**Test:** Try to register with an existing username

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "dr_smith",
    "email": "another.email@ihs.gov.in",
    "password": "Pass@2026",
    "confirmPassword": "Pass@2026",
    "role": "WORKER"
  }'
```

**Expected Response:**
```json
{
  "success": false,
  "message": "Username already exists"
}
```

**✅ Success Criteria:**
- Status code: 400 Bad Request
- `success: false`
- Appropriate error message

---

### Test 3.2: Duplicate Email

**Test:** Try to register with an existing email

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "nurse_john",
    "email": "dr.smith@ihs.gov.in",
    "password": "Pass@2026",
    "confirmPassword": "Pass@2026",
    "role": "WORKER"
  }'
```

**Expected Response:**
```json
{
  "success": false,
  "message": "Email already exists"
}
```

---

### Test 3.3: Password Mismatch

**Test:** Register with mismatched passwords

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "new_worker",
    "email": "worker@ihs.gov.in",
    "password": "Pass@2026",
    "confirmPassword": "DifferentPass@2026",
    "role": "WORKER"
  }'
```

**Expected Response:**
```json
{
  "success": false,
  "message": "Passwords do not match"
}
```

---

### Test 3.4: Invalid Role

**Test:** Register with an invalid role

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin_user",
    "email": "admin@ihs.gov.in",
    "password": "AdminPass@2026",
    "confirmPassword": "AdminPass@2026",
    "role": "ADMIN"
  }'
```

**Expected Response:**
```json
{
  "success": false,
  "message": "Invalid role. Must be WORKER or APPLICANT"
}
```

---

### Test 3.5: Missing Required Fields

**Test A: Missing Email**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "user_without_email",
    "password": "Pass@2026",
    "confirmPassword": "Pass@2026",
    "role": "WORKER"
  }'
```

**Expected:** "Email is required" error

**Test B: Missing Password**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "user_without_password",
    "email": "test@example.com",
    "confirmPassword": "Pass@2026",
    "role": "WORKER"
  }'
```

**Expected:** "Password is required" error

---

## Test Scenario 4: Login Error Cases

### Test 4.1: Wrong Password

**Test:** Login with correct username but wrong password

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "dr_smith",
    "password": "WrongPassword",
    "role": "WORKER"
  }'
```

**Expected Response:**
```json
{
  "success": false,
  "message": "Invalid password"
}
```

**✅ Success Criteria:**
- Status code: 401 Unauthorized
- `success: false`
- Generic error message (doesn't reveal password was wrong directly)

---

### Test 4.2: Wrong Role

**Test:** Login with correct username but wrong role

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "dr_smith",
    "password": "DocPass@2026",
    "role": "APPLICANT"
  }'
```

**Expected Response:**
```json
{
  "success": false,
  "message": "Invalid username or role"
}
```

---

### Test 4.3: Non-existent User

**Test:** Login with username that doesn't exist

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "nonexistent_user",
    "password": "AnyPassword",
    "role": "WORKER"
  }'
```

**Expected Response:**
```json
{
  "success": false,
  "message": "Invalid username or role"
}
```

---

## Test Scenario 5: Token Validation Error Cases

### Test 5.1: Missing Authorization Header

**Test:** Call validate-token without Authorization header

```bash
curl -X GET http://localhost:8080/api/auth/validate-token
```

**Expected Response:**
```json
{
  "success": false,
  "message": "Token is required"
}
```

**✅ Success Criteria:**
- Status code: 400 Bad Request

---

### Test 5.2: Invalid Token

**Test:** Call validate-token with malformed token

```bash
curl -X GET http://localhost:8080/api/auth/validate-token \
  -H "Authorization: Bearer invalid.token.here"
```

**Expected Response:**
```json
{
  "success": false,
  "message": "Invalid or expired token"
}
```

**✅ Success Criteria:**
- Status code: 401 Unauthorized

---

### Test 5.3: Expired Token

**Test:** After 24 hours, validate token should fail

**Note:** For testing purposes, you can:
1. Modify `jwt.expiration.time` in application.properties to a smaller value (e.g., 1000 ms)
2. Restart the application
3. Login and immediately wait for token to expire
4. Try to validate the expired token

```bash
curl -X GET http://localhost:8080/api/auth/validate-token \
  -H "Authorization: Bearer <expired-token>"
```

**Expected Response:**
```json
{
  "success": false,
  "message": "Invalid or expired token"
}
```

---

## Test Scenario 6: Logout Error Cases

### Test 6.1: Logout without Token

**Test:** Call logout without Authorization header

```bash
curl -X POST http://localhost:8080/api/auth/logout
```

**Expected Response:**
```json
{
  "success": false,
  "message": "Token is required"
}
```

---

### Test 6.2: Logout with Invalid Token

**Test:** Call logout with invalid token

```bash
curl -X POST http://localhost:8080/api/auth/logout \
  -H "Authorization: Bearer invalid.token.here"
```

**Expected Response:**
```json
{
  "success": false,
  "message": "Invalid token"
}
```

---

## Test Scenario 7: Bearer Token Format Variations

**Test:** Token with and without "Bearer" prefix should work

### Variant 1: With "Bearer" prefix
```bash
curl -X GET http://localhost:8080/api/auth/validate-token \
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCJ9..."
```

### Variant 2: Without "Bearer" prefix
```bash
curl -X GET http://localhost:8080/api/auth/validate-token \
  -H "Authorization: eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCJ9..."
```

**✅ Both should work successfully**

---

## Performance Test Scenarios

### Test 1: Multiple Rapid Registrations

```bash
for i in {1..5}; do
  curl -X POST http://localhost:8080/api/auth/register \
    -H "Content-Type: application/json" \
    -d "{
      \"username\": \"bulk_user_$i\",
      \"email\": \"bulk_user_$i@test.com\",
      \"password\": \"BulkPass@123\",
      \"confirmPassword\": \"BulkPass@123\",
      \"role\": \"WORKER\"
    }"
done
```

**✅ All should complete successfully without errors**

---

### Test 2: Multiple Rapid Logins

```bash
for i in {1..5}; do
  curl -X POST http://localhost:8080/api/auth/login \
    -H "Content-Type: application/json" \
    -d "{
      \"username\": \"bulk_user_$i\",
      \"password\": \"BulkPass@123\",
      \"role\": \"WORKER\"
    }"
done
```

**✅ All should login successfully with unique tokens**

---

## Database Verification Tests

### Test 1: Verify User Created in Database

After registration, verify user exists in database:

```bash
# Connect to PostgreSQL
psql -U postgres -d IHS_DEV

# Check users table
SELECT * FROM users;

-- Expected output:
-- id | username    | email              | role   | is_active | created_at | updated_at
-- 1  | dr_smith    | dr.smith@ihs...    | WORKER | t         | 2026-...   | 2026-...
```

### Test 2: Verify Password is Hashed

```bash
-- Check that password is not stored in plain text
SELECT id, username, password FROM users WHERE username = 'dr_smith';

-- Expected: Password should be a BCrypt hash starting with '$2a$' or '$2b$'
-- NOT the original password
```

---

## Test Results Summary Template

Use this template to record your test results:

```
=== IHS Authentication System - Test Results ===

Date: [DATE]
Tester: [NAME]
System: [ENVIRONMENT]

✅ Test Scenario 1: WORKER Registration and Login
   - Registration: PASS/FAIL
   - Login: PASS/FAIL
   - Token Validation: PASS/FAIL
   - Logout: PASS/FAIL

✅ Test Scenario 2: APPLICANT Registration and Login
   - Registration: PASS/FAIL
   - Login: PASS/FAIL
   - Token Validation: PASS/FAIL

✅ Test Scenario 3: Validation Error Cases
   - Duplicate Username: PASS/FAIL
   - Duplicate Email: PASS/FAIL
   - Password Mismatch: PASS/FAIL
   - Invalid Role: PASS/FAIL
   - Missing Fields: PASS/FAIL

✅ Test Scenario 4: Login Error Cases
   - Wrong Password: PASS/FAIL
   - Wrong Role: PASS/FAIL
   - Non-existent User: PASS/FAIL

✅ Test Scenario 5: Token Validation Errors
   - Missing Header: PASS/FAIL
   - Invalid Token: PASS/FAIL
   - Expired Token: PASS/FAIL

✅ Test Scenario 6: Logout Error Cases
   - Missing Token: PASS/FAIL
   - Invalid Token: PASS/FAIL

✅ Test Scenario 7: Bearer Token Formats
   - With Bearer Prefix: PASS/FAIL
   - Without Bearer Prefix: PASS/FAIL

✅ Performance Tests
   - Multiple Registrations: PASS/FAIL
   - Multiple Logins: PASS/FAIL

✅ Database Verification
   - User Creation: PASS/FAIL
   - Password Hashing: PASS/FAIL

Overall Status: ✅ PASS / ❌ FAIL

Notes/Issues:
[ANY ISSUES OR OBSERVATIONS]

Recommendations:
[ANY IMPROVEMENTS OR NEXT STEPS]
```

---

## Automation Script (Optional)

Create a `test.sh` file to automate all tests:

```bash
#!/bin/bash

echo "=== IHS Authentication System Testing ==="
echo ""

# Test 1: Register Worker
echo "Test 1: Register Worker"
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"test_worker_'$(date +%s)'","email":"test'$(date +%s)'@ihs.com","password":"TestPass@2026","confirmPassword":"TestPass@2026","role":"WORKER"}'
echo -e "\n"

# Test 2: Register Applicant
echo "Test 2: Register Applicant"
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"test_appl_'$(date +%s)'","email":"appl'$(date +%s)'@ihs.com","password":"ApplPass@2026","confirmPassword":"ApplPass@2026","role":"APPLICANT"}'
echo -e "\n"

# Additional tests...
```

---

## Troubleshooting

### Issue: Connection refused
**Cause:** Application not running  
**Solution:** `mvn spring-boot:run`

### Issue: Invalid JWT exception
**Cause:** jwt.secret.key not configured  
**Solution:** Verify application.properties has jwt.secret.key set

### Issue: User not found
**Cause:** Username and role don't match a database record  
**Solution:** Ensure you registered with correct username and role

---

**Testing Guide Version:** 1.0  
**Last Updated:** August 22, 2026
