# Authentication System - Indian Health Services (IHS)

## Overview

This authentication system provides secure login and registration functionality for the Indian Health Services application with support for two user roles: **WORKER** and **APPLICANT**.

## Features

✅ User Registration with email and username validation
✅ Login with role-based authentication (WORKER/APPLICANT)  
✅ JWT (JSON Web Token) based authentication
✅ Logout functionality
✅ Token validation endpoint
✅ Secure password encryption using BCrypt
✅ User account status management

## Project Structure

```
src/main/java/com/ryb/ihs/
├── model/
│   ├── User.java              # User entity
│   └── UserRole.java          # Enum for user roles
├── dto/
│   ├── ApiResponse.java       # Generic API response wrapper
│   ├── LoginRequest.java      # Login request DTO
│   ├── LoginResponse.java     # Login response DTO
│   └── RegistrationRequest.java # Registration request DTO
├── repository/
│   └── UserRepository.java    # User data access layer
├── service/
│   └── AuthenticationService.java # Authentication business logic
├── security/
│   └── JwtTokenProvider.java  # JWT token handling
├── controller/
│   └── AuthenticationController.java # REST endpoints
├── config/
│   └── SecurityConfig.java    # Spring Security configuration
└── IhsApplication.java        # Main application class
```

## Setup Instructions

### 1. Database Setup

Ensure PostgreSQL is running and create the database:

```sql
CREATE DATABASE IHS_DEV;
```

### 2. Configure Application Properties

Update `src/main/resources/application.properties`:

```properties
# Database
spring.datasource.url=jdbc:postgresql://localhost:5432/IHS_DEV
spring.datasource.username=postgres
spring.datasource.password=123456

# JPA
spring.jpa.hibernate.ddl-auto=update

# JWT
jwt.secret.key=your-secret-key-change-this-in-production
jwt.expiration.time=86400000
```

### 3. Build the Application

```bash
mvn clean install
```

### 4. Run the Application

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## API Endpoints

### Base URL: `/api/auth`

#### 1. Register a New User
```
POST /register
```

#### 2. Login
```
POST /login
```

#### 3. Logout
```
POST /logout
```

#### 4. Validate Token
```
GET /validate-token
```

For detailed API documentation, see [API_DOCUMENTATION.md](./API_DOCUMENTATION.md)

## User Roles

### WORKER
- Healthcare professionals, doctors, nurses, staff
- Access to worker-specific features and dashboards

### APPLICANT  
- Individuals seeking health services
- Access to applicant-specific features and procedures

## Authentication Flow

```
1. User submits registration form
   ↓
2. System validates input and checks for duplicates
   ↓
3. Password is encrypted using BCrypt
   ↓
4. User record is saved to database
   ↓
5. User can now login with username, password, and role
   ↓
6. System validates credentials
   ↓
7. JWT token is generated and returned
   ↓
8. Client includes token in Authorization header for subsequent requests
   ↓
9. Server validates token before processing requests
   ↓
10. User can logout by sending their token
```

## JWT Token

**Payload Structure:**
```json
{
  "userId": 1,
  "role": "WORKER",
  "username": "john_doe",
  "iat": 1692708600,
  "exp": 1692795000
}
```

**Default Expiration:** 24 hours

**Format:** `Authorization: Bearer <token>`

## Security Features

- ✅ BCrypt password hashing
- ✅ JWT token-based stateless authentication
- ✅ HMAC SHA-512 token signing
- ✅ Username and email uniqueness validation
- ✅ User account status management
- ✅ Token expiration handling

## Dependencies Added

```xml
<!-- Spring Security -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>

<!-- JWT Library -->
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

## Environment Variables Configuration

For production, set these environment-specific values:

```properties
# Production JWT Secret (Use at least 256-bit key)
jwt.secret.key=${JWT_SECRET_KEY}

# Token expiration time in milliseconds (default: 24 hours)
jwt.expiration.time=${JWT_EXPIRATION_TIME:86400000}

# Database credentials
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.datasource.url=${DB_URL}
```

## Testing the API

### Using cURL:

**Register:**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "test_user",
    "email": "test@example.com",
    "password": "Pass123",
    "confirmPassword": "Pass123",
    "role": "APPLICANT"
  }'
```

**Login:**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "test_user",
    "password": "Pass123",
    "role": "APPLICANT"
  }'
```

**Logout:**
```bash
curl -X POST http://localhost:8080/api/auth/logout \
  -H "Authorization: Bearer <your_token>"
```

## Common Issues

### Issue: 401 Unauthorized
- **Cause:** Invalid or expired token
- **Solution:** Login again to get a new token

### Issue: Username already exists
- **Cause:** User registered with that username
- **Solution:** Use a different username

### Issue: Database connection error
- **Cause:** PostgreSQL not running or wrong connection details
- **Solution:** Check PostgreSQL service and connection properties

## Future Enhancements

- [ ] Password reset functionality
- [ ] Email verification
- [ ] Two-factor authentication
- [ ] Token refresh endpoint
- [ ] Role-based access control filters
- [ ] Account lockout after failed attempts
- [ ] Activity audit logging
- [ ] User profile management

## File Checklist

After implementing, you should have these new files:

- ✅ `src/main/java/com/ryb/ihs/model/User.java`
- ✅ `src/main/java/com/ryb/ihs/model/UserRole.java`
- ✅ `src/main/java/com/ryb/ihs/dto/ApiResponse.java`
- ✅ `src/main/java/com/ryb/ihs/dto/LoginRequest.java`
- ✅ `src/main/java/com/ryb/ihs/dto/LoginResponse.java`
- ✅ `src/main/java/com/ryb/ihs/dto/RegistrationRequest.java`
- ✅ `src/main/java/com/ryb/ihs/repository/UserRepository.java`
- ✅ `src/main/java/com/ryb/ihs/service/AuthenticationService.java`
- ✅ `src/main/java/com/ryb/ihs/security/JwtTokenProvider.java`
- ✅ `src/main/java/com/ryb/ihs/controller/AuthenticationController.java`
- ✅ `src/main/java/com/ryb/ihs/config/SecurityConfig.java`

## License

This project is part of the Indian Health Services (IHS) application.

## Support

For questions or issues, please contact the development team.
