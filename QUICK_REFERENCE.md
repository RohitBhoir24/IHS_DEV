# IHS Authentication - Quick Reference Guide

## 🚀 Quick Start

### Prerequisites
- Java 21
- PostgreSQL running
- Maven

### Setup
```bash
# 1. Update database config in application.properties
# 2. Build project
mvn clean install

# 3. Run application
mvn spring-boot:run
```

The application starts on `http://localhost:8080`

---

## 📋 REST API Quick Reference

### Endpoints Base URL: `http://localhost:8080/api/auth`

| Method | Endpoint | Purpose | Auth Required |
|--------|----------|---------|---------------|
| POST | `/register` | Create new account | No |
| POST | `/login` | Login & get token | No |
| POST | `/logout` | Logout | Yes |
| GET | `/validate-token` | Check token validity | Yes |

---

## 🔐 Authentication

**Include token in requests:**
```
Authorization: Bearer YOUR_JWT_TOKEN
```

**Token format:**
- Expiration: 24 hours
- Algorithm: HMAC-SHA512
- Claims: userId, username, role

---

## 📝 Request/Response Examples

### Register
```json
// Request
POST /register
{
  "username": "john",
  "email": "john@example.com",
  "password": "Pass@123",
  "confirmPassword": "Pass@123",
  "role": "WORKER"
}

// Success Response (201)
{
  "success": true,
  "message": "Registration successful",
  "data": { /* user object */ }
}

// Error Response (400)
{
  "success": false,
  "message": "Username already exists"
}
```

### Login
```json
// Request
POST /login
{
  "username": "john",
  "password": "Pass@123",
  "role": "WORKER"
}

// Success Response (200)
{
  "success": true,
  "message": "Login successful",
  "data": {
    "userId": 1,
    "username": "john",
    "email": "john@example.com",
    "role": "WORKER",
    "token": "eyJ..."
  }
}

// Error Response (401)
{
  "success": false,
  "message": "Invalid password"
}
```

### Logout
```json
// Request
POST /logout
Header: Authorization: Bearer TOKEN

// Success Response (200)
{
  "success": true,
  "message": "Logout successful"
}
```

---

## 👥 User Roles

| Role | Purpose |
|------|---------|
| WORKER | Healthcare professionals (doctors, nurses, staff) |
| APPLICANT | Individuals seeking services (patients, applicants) |

---

## 🛠️ Project Files

**Models & Entities:**
- `User.java` - User entity with JPA annotations
- `UserRole.java` - Enum for role types

**DTOs:**
- `ApiResponse.java` - Standard API response wrapper
- `LoginRequest.java` - Login request payload
- `LoginResponse.java` - Login response payload
- `RegistrationRequest.java` - Registration request payload

**Database:**
- `UserRepository.java` - Spring Data JPA repository

**Business Logic:**
- `AuthenticationService.java` - Auth operations (register, login, logout)
- `JwtTokenProvider.java` - JWT token generation and validation

**REST API:**
- `AuthenticationController.java` - REST endpoints

**Configuration:**
- `SecurityConfig.java` - Spring Security setup

---

## 🔑 Key Features

✅ Secure password hashing with BCrypt  
✅ JWT token-based authentication  
✅ Email and username uniqueness validation  
✅ Role-based login (WORKER/APPLICANT)  
✅ Token validation endpoint  
✅ User account status management  
✅ Automatic timestamp tracking  

---

## ⚙️ Configuration

**File:** `application.properties`

```properties
# Database
spring.datasource.url=jdbc:postgresql://localhost:5432/IHS_DEV
spring.datasource.username=postgres
spring.datasource.password=123456

# JWT
jwt.secret.key=your-secret-key-minimum-256-bits
jwt.expiration.time=86400000  # 24 hours in milliseconds
```

---

## 🧪 Quick Tests

### Register Worker
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"worker1","email":"w1@test.com","password":"Pass@123","confirmPassword":"Pass@123","role":"WORKER"}'
```

### Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"worker1","password":"Pass@123","role":"WORKER"}'
```

### Validate Token (replace TOKEN)
```bash
curl -X GET http://localhost:8080/api/auth/validate-token \
  -H "Authorization: Bearer TOKEN"
```

---

## 🐛 Common Issues

| Issue | Solution |
|-------|----------|
| "Username already exists" | Use unique username |
| "Passwords do not match" | Ensure both passwords are identical |
| "Invalid password" | Verify password is correct |
| "Invalid username or role" | Check username and role match saved user |
| "Invalid or expired token" | Login again, token may have expired |
| Database connection error | Check PostgreSQL is running and config is correct |

---

## 📚 Documentation Files

- `API_DOCUMENTATION.md` - Detailed API reference
- `AUTHENTICATION_README.md` - Complete authentication guide
- `TESTING_GUIDE.md` - Comprehensive testing guide and examples

---

## 🔒 Security Considerations

- **Production:** Change jwt.secret.key to a strong, secure value (256+ bits)
- **HTTPS:** Always use HTTPS in production
- **Token Storage:** Store tokens securely on client (httpOnly cookies preferred)
- **Password:** Minimum length validation recommended
- **CORS:** Configure CORS if frontend is on different domain
- **Rate Limiting:** Implement rate limiting to prevent brute force

---

## 📦 Dependencies Added

```xml
<!-- Spring Security -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>

<!-- JWT -->
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.12.3</version>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-impl</artifactId>
    <version>0.12.3</version>
    <scope>runtime</scope>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-jackson</artifactId>
    <version>0.12.3</version>
    <scope>runtime</scope>
</dependency>
```

---

## 🔄 API Flow Diagram

```
User Interface
     |
     v
POST /register
     |
     v
POST /login -------> JWT Token
     |                  |
     v                  v
Include Token in Header
     |
     v
POST /logout
     |
     v
Session Ends
```

---

## 💡 Next Steps

Consider implementing:
- [ ] Password reset functionality
- [ ] Email verification
- [ ] Two-factor authentication
- [ ] Token refresh endpoint
- [ ] Role-based access control middleware
- [ ] User profile endpoints
- [ ] Activity logging and audit trail
- [ ] Account lockout after failed attempts

---

## 📞 Support

For detailed documentation, refer to:
1. `API_DOCUMENTATION.md` - API endpoints reference
2. `AUTHENTICATION_README.md` - Setup and architecture
3. `TESTING_GUIDE.md` - Testing procedures and examples

---

**Version:** 1.0  
**Last Updated:** August 22, 2026  
**Framework:** Spring Boot 4.1.1 with Spring Security & JWT
