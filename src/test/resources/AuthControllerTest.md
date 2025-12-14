# AuthControllerTest

## Overview
Unit tests for `AuthController` REST API endpoints covering authentication, registration, OTP verification, password reset, and profile completion operations.

## Test Class Information
- **Package**: `capstone.dhop.site.controller`
- **Testing**: `AuthController`
- **Framework**: JUnit 5 with Spring MockMvc
- **Annotation**: `@WebMvcTest(AuthController.class)`
- **Display Name**: "Auth Controller Unit Test"
- **Security**: `@AutoConfigureMockMvc(addFilters = false)` - Disabled for testing

## Mocked Dependencies
- `AuthService` - Authentication and registration business logic

## Test Data Setup
All test data is constructed inline for each test method, demonstrating various request scenarios.

## API Endpoints Tested

### POST /auth/login
- **Purpose**: User authentication
- **Request Body**: AuthRequest (email, password)
- **Response**: 200 OK with AuthResponse (tokens)

### POST /auth/register
- **Purpose**: New user registration
- **Request Body**: RegisterRequest (email, name, password, role)
- **Response**: 201 CREATED with ResponseData

### POST /auth/refresh
- **Purpose**: Refresh access token
- **Request Body**: TokenRequest (refresh token)
- **Response**: 200 OK with AuthResponse (new tokens)

### POST /auth/verify-otp
- **Purpose**: Verify OTP after registration
- **Request Body**: OtpRequest (email, otp)
- **Response**: 200 OK with AuthResponse (tokens)

### POST /auth/forgot-password
- **Purpose**: Request password reset
- **Request Body**: ForgotPasswordRequest (email)
- **Response**: 200 OK with ResponseData

### POST /auth/reset-password
- **Purpose**: Reset password with token
- **Request Body**: ResetPasswordRequest (token, newPassword)
- **Response**: 200 OK with AuthResponse (tokens)

### POST /auth/verify-reset-password
- **Purpose**: Verify OTP for password reset
- **Request Body**: OtpRequest (email, otp)
- **Response**: 200 OK with ForgotPasswordResponse (reset token)

### POST /auth/dancer
- **Purpose**: Complete dancer profile
- **Request Body**: DancerRegisterRequest (profile data)
- **Response**: 200 OK with ResponseData

### POST /auth/choreographer
- **Purpose**: Complete choreographer profile
- **Request Body**: ChoreographerRegisterRequest (profile data)
- **Response**: 200 OK with ResponseData

## Test Cases

### Login Tests

#### ✅ Happy Case: POST /auth/login - Success
**Test**: `login_Success()`
- **Scenario**: User logs in successfully
- **Given**: 
  - Email: test@mail.com
  - Password: password
  - Service returns tokens
- **When**: POST /auth/login with credentials
- **Then**: 
  - Status: 200 OK
  - Response contains accessToken
- **Verifications**: AuthService login called

**Request Example**:
```json
{
  "email": "test@mail.com",
  "password": "password"
}
```

**Response Example**:
```json
{
  "accessToken": "access-token",
  "refreshToken": "refresh-token"
}
```

### Register Tests

#### ✅ Happy Case: POST /auth/register - Success (Returns 201)
**Test**: `register_Success()`
- **Scenario**: New user registration
- **Given**: 
  - Email: new@mail.com
  - Name: Name
  - Password: DHopSite!@2025
  - Role: USER
- **When**: POST /auth/register with user data
- **Then**: 
  - Status: 201 CREATED
  - Response message: "Register success"
- **Verifications**: AuthService register called

**Request Example**:
```json
{
  "email": "new@mail.com",
  "name": "Name",
  "password": "DHopSite!@2025",
  "role": "USER"
}
```

**Response Example**:
```json
{
  "code": 200,
  "message": "Register success"
}
```

### Refresh Token Tests

#### ✅ Happy Case: POST /auth/refresh - Success
**Test**: `refreshToken_Success()`
- **Scenario**: Refresh access token
- **Given**: 
  - Valid refresh token
  - Service returns new token pair
- **When**: POST /auth/refresh with refresh token
- **Then**: 
  - Status: 200 OK
  - Response contains new accessToken
- **Verifications**: AuthService refreshToken called

**Request Example**:
```json
{
  "token": "old-refresh-token"
}
```

**Response Example**:
```json
{
  "accessToken": "new-access",
  "refreshToken": "new-refresh"
}
```

### Verify OTP Tests

#### ✅ Happy Case: POST /auth/verify-otp - Success
**Test**: `verifyOtp_Success()`
- **Scenario**: User verifies OTP after registration
- **Given**: 
  - Email: test@mail.com
  - OTP: 123456
  - Service returns tokens
- **When**: POST /auth/verify-otp with email and OTP
- **Then**: Status: 200 OK
- **Verifications**: AuthService verifyOtpThenActiveUser called

**Request Example**:
```json
{
  "email": "test@mail.com",
  "otp": "123456"
}
```

**Response Example**:
```json
{
  "accessToken": "access",
  "refreshToken": "refresh"
}
```

### Forgot Password Tests

#### ✅ Happy Case: POST /auth/forgot-password - Success
**Test**: `forgotPassword_Success()`
- **Scenario**: User requests password reset
- **Given**: 
  - Email: test@mail.com
  - Service sends OTP
- **When**: POST /auth/forgot-password with email
- **Then**: 
  - Status: 200 OK
  - Response message: "Email sent"
- **Verifications**: AuthService forgotPassword called

**Request Example**:
```json
{
  "email": "test@mail.com"
}
```

**Response Example**:
```json
{
  "code": 200,
  "message": "Email sent"
}
```

### Reset Password Tests

#### ✅ Happy Case: POST /auth/reset-password - Success
**Test**: `resetPassword_Success()`
- **Scenario**: User resets password with token
- **Given**: 
  - Reset token: token
  - New password: newPass
  - Service returns new tokens
- **When**: POST /auth/reset-password with token and password
- **Then**: Status: 200 OK
- **Verifications**: AuthService resetPassword called

**Request Example**:
```json
{
  "token": "token",
  "newPassword": "newPass"
}
```

**Response Example**:
```json
{
  "accessToken": "new-access",
  "refreshToken": "new-refresh"
}
```

### Verify Reset Password OTP Tests

#### ✅ Happy Case: POST /auth/verify-reset-password - Success
**Test**: `verifyForgotPasswordOtp_Success()`
- **Scenario**: Verify OTP for password reset
- **Given**: 
  - Email and OTP
  - Service returns reset token
- **When**: POST /auth/verify-reset-password with email and OTP
- **Then**: 
  - Status: 200 OK
  - Response contains resetToken
- **Verifications**: AuthService verifyForgotPasswordOtp called

**Request Example**:
```json
{
  "email": "mail",
  "otp": "otp"
}
```

**Response Example**:
```json
{
  "resetToken": "reset-token"
}
```

### Dancer Fill Info Tests

#### ✅ Happy Case: POST /auth/dancer - Success
**Test**: `dancerFillInfo_Success()`
- **Scenario**: Dancer completes profile after registration
- **Given**: 
  - Complete dancer profile data:
    - Dance types: [1, 2]
    - Years experience: 10
    - Dance group name: "abc"
    - Areas: [1, 2]
    - Avatar URL
    - Price: 1,000,000 VND
    - Team size: 10
    - Business license
    - Identification document
    - Bank account
    - Phone: 0987654321
- **When**: POST /auth/dancer with profile data
- **Then**: 
  - Status: 200 OK
  - Response message: "Updated"
- **Verifications**: AuthService dancerFillInformation called

**Request Example**:
```json
{
  "danceType": [1, 2],
  "yearExperience": 10,
  "danceGroupName": "abc",
  "areaId": [1, 2],
  "avatar": "https://avatar.com/abc.jpg",
  "price": 1000000,
  "teamSize": 10,
  "businessLicense": "business license",
  "identificationDocument": "identification document",
  "bankAccount": "bank account",
  "phone": "0987654321"
}
```

### Choreographer Fill Info Tests

#### ✅ Happy Case: POST /auth/choreographer - Success
**Test**: `choreographerFillInfo_Success()`
- **Scenario**: Choreographer completes profile after registration
- **Given**: 
  - Complete choreographer profile data:
    - Dance types: [1, 2]
    - Years experience: 10
    - Nickname: "abc"
    - Areas: [1, 2]
    - Avatar URL
    - Price: 1,000,000 VND
    - Business license
    - Identification document
    - Bank account
    - Phone: 0987654321
- **When**: POST /auth/choreographer with profile data
- **Then**: 
  - Status: 200 OK
  - Response message: "Updated"
- **Verifications**: AuthService choreographerFillInformation called

**Request Example**:
```json
{
  "danceType": [1, 2],
  "yearExperience": 10,
  "nickname": "abc",
  "areaId": [1, 2],
  "avatar": "https://avatar.com/abc.jpg",
  "price": 1000000,
  "businessLicense": "business license",
  "identificationDocument": "identification document",
  "bankAccount": "bank account",
  "phone": "0987654321"
}
```

## Summary
- **Total Test Cases**: 9
- **Happy Cases**: 9 (100% success scenarios)
- **Bad Cases**: 0 (focused on success paths)
- **Coverage Areas**:
  - User login
  - User registration (all roles)
  - Token refresh
  - OTP verification
  - Password reset flow
  - Profile completion (Dancer/Choreographer)

## Authentication Flows

### Registration Flow
```
1. POST /auth/register → User created (INACTIVE) + OTP sent
2. POST /auth/verify-otp → User activated + tokens returned
3. POST /auth/dancer or /auth/choreographer → Profile completed
```

### Password Reset Flow
```
1. POST /auth/forgot-password → OTP sent to email
2. POST /auth/verify-reset-password → Reset token returned
3. POST /auth/reset-password → Password updated + new tokens
```

### Login Flow
```
1. POST /auth/login → Tokens returned
2. Use access token for API calls
3. POST /auth/refresh → Get new tokens when access token expires
```

## HTTP Status Codes

| Status | When Used |
|--------|-----------|
| 200 OK | Successful login, refresh, verify, reset operations |
| 201 CREATED | Successful registration |

## Role Types
- **USER**: Regular user (no additional profile)
- **DANCER**: Dance group (requires profile completion)
- **CHOREOGRAPHY**: Choreographer (requires profile completion)
- **STAFF**: System role (not via registration)
- **ADMIN**: System role (not via registration)

## Key Testing Patterns
1. **Happy Path Focus**: Tests successful scenarios
2. **MockMvc Integration**: Full HTTP request/response testing
3. **JSON Serialization**: Request/response body conversion
4. **Service Mocking**: Business logic isolated from controller
5. **Status Code Verification**: Correct HTTP status for each operation
6. **Response Body Validation**: JSON path assertions
7. **Security Disabled**: Filters disabled for pure controller testing

## Test Utilities
- **@WebMvcTest**: Load only web layer (controller)
- **@AutoConfigureMockMvc(addFilters = false)**: Disable security
- **MockMvc**: Perform HTTP requests
- **ObjectMapper**: JSON serialization
- **@MockitoBean**: Mock service layer

## Profile Completion Requirements

### Dancer Profile
- Dance types (required)
- Years of experience (required)
- Dance group name (required)
- Areas (required)
- Avatar (required)
- Price (required)
- Team size (required)
- Business license (required)
- Identification document (required)
- Bank account (required)
- Phone (required)

### Choreographer Profile
- Dance types (required)
- Years of experience (required)
- Nickname (required)
- Areas (required)
- Avatar (required)
- Price (required)
- Business license (required)
- Identification document (required)
- Bank account (required)
- Phone (required)

## Best Practices Applied
1. ✅ Test all authentication endpoints
2. ✅ Test complete registration flows
3. ✅ Test profile completion for each role
4. ✅ Verify response structure and status codes
5. ✅ Use descriptive test names
6. ✅ Organize tests by endpoint
7. ✅ Mock service layer properly
8. ✅ Validate JSON responses

