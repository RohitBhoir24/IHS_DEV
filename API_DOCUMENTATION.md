# IHS Authentication API Documentation

## Overview
This API provides authentication and authorization functionality for the Indian Health Services (IHS) application. It supports two types of users: **WORKER** and **APPLICANT**.

## Base URL
```
http://localhost:8080/api/auth
```

---

## Endpoints

### 1. Registration

**Endpoint:** `POST /register`

**Description:** Register a new user (Worker or Applicant)

**Request Body:**
```json
{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "SecurePassword123",
  "confirmPassword": "SecurePassword123",
  "role": "WORKER"
}
```

**Role Options:**
- `WORKER` - For healthcare workers
- `APPLICANT` - For applicants/patients

**Success Response (201 Created):**
```json
{
  "success": true,
  "message": "Registration successful. Please login with your credentials.",
  "data": {
    "id": 1,
    "username": "john_doe",
    "email": "john@example.com",
    "role": "WORKER",
    "isActive": true,
    "createdAt": "2026-08-22T10:30:00",
    "updatedAt": "2026-08-22T10:30:00"
  }
}
```

**Error Response (400 Bad Request):**
```json
{
  "success": false,
  "message": "Username already exists"
}
```

**Possible Error Messages:**
- "Username is required"
- "Email is required"
- "Password is required"
- "Passwords do not match"
- "Role is required"
- "Username already exists"
- "Email already exists"
- "Invalid role. Must be WORKER or APPLICANT"

---

### 2. Login

**Endpoint:** `POST /login`

**Description:** Login with username, password, and role

**Request Body:**
```json
{
  "username": "john_doe",
  "password": "SecurePassword123",
  "role": "WORKER"
}
```

**Success Response (200 OK):**
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "userId": 1,
    "username": "john_doe",
    "email": "john@example.com",
    "role": "WORKER",
    "token": "eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCJ9...",
    "message": "Login successful"
  }
}
```

**Error Response (401 Unauthorized):**
```json
{
  "success": false,
  "message": "Invalid username or role"
}
```

**Possible Error Messages:**
- "Username is required"
- "Password is required"
- "Role is required"
- "Invalid role. Must be WORKER or APPLICANT"
- "Invalid username or role"
- "User account is deactivated"
- "Invalid password"

---

### 3. Logout

**Endpoint:** `POST /logout`

**Description:** Logout the current user

**Request Header:**
```
Authorization: Bearer <JWT_TOKEN>
```

**Success Response (200 OK):**
```json
{
  "success": true,
  "message": "Logout successful"
}
```

**Error Response (401 Unauthorized):**
```json
{
  "success": false,
  "message": "Invalid token"
}
```

**Possible Error Messages:**
- "Token is required"
- "Invalid token"
- "User not found"

---

### 4. Validate Token

**Endpoint:** `GET /validate-token`

**Description:** Validate JWT token and get user information

**Request Header:**
```
Authorization: Bearer <JWT_TOKEN>
```

**Success Response (200 OK):**
```json
{
  "success": true,
  "message": "Token is valid",
  "data": {
    "success": true,
    "message": "userId: 1, username: john_doe, role: WORKER"
  }
}
```

**Error Response (401 Unauthorized):**
```json
{
  "success": false,
  "message": "Invalid or expired token"
}
```

---

## Authentication

This API uses **JWT (JSON Web Tokens)** for authentication. After successful login, the client receives a JWT token that should be included in the `Authorization` header of subsequent requests.

### Token Format:
```
Authorization: Bearer <JWT_TOKEN>
```

### Token Expiration:
- Default: 24 hours (86400000 milliseconds)
- Configured in: `application.properties` → `jwt.expiration.time`

### Token Refresh:
When the token expires, the user must login again to get a new token.

---

## Security Considerations

1. **Password Encryption:** Passwords are encrypted using BCrypt algorithm
2. **Token Security:** Tokens are signed using HMAC SHA-512
3. **HTTPS:** Always use HTTPS in production
4. **Secret Key:** Change the JWT secret key in `application.properties` for production

### Production Configuration:
```properties
jwt.secret.key=your-very-secure-secret-key-at-least-256-bits-long
jwt.expiration.time=86400000
```

---

## Example Usage

### Step 1: Register a User

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "worker1",
    "email": "worker1@example.com",
    "password": "Password123",
    "confirmPassword": "Password123",
    "role": "WORKER"
  }'
```

### Step 2: Login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "worker1",
    "password": "Password123",
    "role": "WORKER"
  }'
```

Response:
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "userId": 1,
    "username": "worker1",
    "email": "worker1@example.com",
    "role": "WORKER",
    "token": "eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCJ9...",
    "message": "Login successful"
  }
}
```

### Step 3: Use the Token in Subsequent Requests

```bash
curl -X GET http://localhost:8080/api/protected-endpoint \
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCJ9..."
```

### Step 4: Logout

```bash
curl -X POST http://localhost:8080/api/auth/logout \
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCJ9..."
```

---

## Database Schema

### Users Table

```sql
CREATE TABLE users (
  id BIGSERIAL PRIMARY KEY,
  username VARCHAR(255) NOT NULL UNIQUE,
  email VARCHAR(255) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  role VARCHAR(50) NOT NULL,
  is_active BOOLEAN NOT NULL DEFAULT true,
  created_at TIMESTAMP DEFAULT NOW(),
  updated_at TIMESTAMP DEFAULT NOW()
);
```

---

## Troubleshooting

### Issue: "User not found" after login
**Solution:** Ensure the username and role combination exists in the database

### Issue: Invalid token error
**Solution:** 
- Check if token has expired
- Verify token is not tampered with
- Ensure JWT secret key is correctly configured

### Issue: Passwords do not match
**Solution:** Ensure password and confirmPassword fields match exactly during registration

### Issue: Database connection error
**Solution:** Verify PostgreSQL is running and connection details in `application.properties` are correct

---

## Future Enhancements

- [ ] Token refresh endpoint
- [ ] Password reset functionality
- [ ] Email verification during registration
- [ ] Two-factor authentication
- [ ] Role-based access control (RBAC)
- [ ] Token blacklisting for logout
- [ ] Account lockout after failed login attempts
- [ ] User profile management
- [ ] Activity logging

---

## Support

For issues or questions, please contact the development team or create an issue in the project repository.
