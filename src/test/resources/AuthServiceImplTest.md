# AuthServiceImplTest
## Overview
Unit tests for `AuthServiceImpl` covering authentication, registration, OTP verification, password reset, and user profile completion.
## Test Class Information
- **Package**: `capstone.dhop.site.service.implement`
- **Testing**: `AuthServiceImpl`
- **Framework**: JUnit 5 with Mockito
- **Extension**: `MockitoExtension`
- **Display Name**: "Auth Service Unit Test"
## Mocked Dependencies
- `UserRepository` - User data persistence
- `PasswordEncoder` - Password encryption
- `TokenService` - JWT token generation
- `OtpService` - OTP generation and validation
- `RoleService` - Role management
- `StatusHelperService` - Status management
- `MailService` - Email sending
- `AreaService` - Area data retrieval
- `DanceTypeService` - Dance type retrieval
- `DancerRepository` - Dancer profile persistence
- `ChoreographyRepository` - Choreographer profile persistence
- `ApplicationEventPublisher` - Event publishing
## Configuration
- `REFRESHABLE_DURATION`: 3600 seconds
- `RESET_DURATION`: 300 seconds
## Test Cases
### Login Tests
#### ✅ Happy Case: Login success
**Test**: `login_Success()`
- **Scenario**: User logs in with correct credentials
- **Given**:
  - Email: test@email.com
  - Password: password (correct)
  - User status: ACTIVE
- **When**: `login(request)` is called
- **Then**:
  - Returns AuthResponse with access token
  - Tokens generated
- **Verifications**: TokenService generateTokenPair called
#### ❌ Bad Case: Login with wrong password throws exception
**Test**: `login_WrongPassword_ThrowsException()`
- **Scenario**: Incorrect password
- **Given**: Wrong password provided
- **When**: `login(request)` is called
- **Then**: `ApplicationException` with `PASSWORD_NOT_MATCH` error
- **Verifications**: No token generated
#### ❌ Bad Case: Login with banned user throws exception
**Test**: `login_BannedUser_ThrowsException()`
- **Scenario**: User account is banned
- **Given**: User status: BANNED
- **When**: `login(request)` is called
- **Then**: `ApplicationException` with `USER_BAN` error
- **Verifications**: No token generated
### Register Tests
#### ✅ Happy Case: Register success for User role
**Test**: `register_UserRole_Success()`
- **Scenario**: New user registration
- **Given**:
  - Email: new@mail.com
  - Role: USER
  - Email doesn't exist
- **When**: `register(request)` is called
- **Then**:
  - User created with INACTIVE status
  - OTP generated and sent
  - Email sent with OTP
- **Verifications**: 
  - User saved
  - Mail sent
#### ✅ Happy Case: Register success for Dancer role
**Test**: `register_DancerRole_Success()`
- **Scenario**: Dancer registration
- **Given**: 
  - Role: DANCER
  - Email doesn't exist
- **When**: `register(request)` is called
- **Then**:
  - User created
  - Dancer profile created
  - OTP sent
- **Verifications**:
  - User saved
  - Dancer saved
  - Email sent
#### ❌ Bad Case: Register with existing active email throws exception
**Test**: `register_EmailExistsActive_ThrowsException()`
- **Scenario**: Email already registered and active
- **Given**:
  - Email exists
  - User status: ACTIVE
- **When**: `register(request)` is called
- **Then**: `ApplicationException` with `EMAIL_ALREADY_EXISTS` error
- **Verifications**: No email sent
#### ✅ Happy Case: Register success for Choreographer role
**Test**: `register_ChoreographerRole_Success()`
- **Scenario**: Choreographer registration
- **Given**: Role: CHOREOGRAPHY
- **When**: `register(request)` is called
- **Then**:
  - User created
  - Choreography profile created
  - OTP sent
- **Verifications**:
  - User saved
  - Choreography saved
  - Email sent
### Verify OTP Tests
#### ✅ Happy Case: Verify OTP success - active user & return token
**Test**: `verifyOtp_Success()`
- **Scenario**: User verifies OTP after registration
- **Given**:
  - Valid email and OTP
  - OTP is correct
- **When**: `verifyOtpThenActiveUser(request)` is called
- **Then**:
  - User status → ACTIVE
  - OTP deleted
  - Tokens generated
- **Verifications**:
  - User saved
  - OTP deleted
### Dancer Fill Information Tests
#### ✅ Happy Case: Dancer fill info success - updates user & dancer, publishes event
**Test**: `dancerFillInformation_Success()`
- **Scenario**: Dancer completes profile
- **Given**:
  - Authenticated dancer user
  - Complete profile data (phone, avatar, areas, dance types)
- **When**: `dancerFillInformation(request)` is called
- **Then**:
  - User phone updated
  - Dancer profile updated
  - Events published (UserRegisterEvent, MetaDataEvent)
- **Verifications**:
  - User saved
  - Dancer saved
  - Events published
### Choreographer Fill Information Tests
#### ✅ Happy Case: Choreographer fill info success - updates user & choreographer, publishes event
**Test**: `choreographerFillInformation_Success()`
- **Scenario**: Choreographer completes profile
- **Given**:
  - Authenticated choreographer user
  - Complete profile data
- **When**: `choreographerFillInformation(request)` is called
- **Then**:
  - User phone updated
  - Choreography profile updated
  - Events published
- **Verifications**:
  - User saved
  - Choreography saved
  - Events published
### Refresh Token Tests
#### ✅ Happy Case: Refresh token success
**Test**: `refreshToken_Success()`
- **Scenario**: Get new token pair from refresh token
- **Given**: Valid refresh token
- **When**: `refreshToken(request)` is called
- **Then**: New token pair generated
- **Verifications**: Token verified and new pair generated
### Forgot Password Tests
#### ✅ Happy Case: Forgot password success - send OTP
**Test**: `forgotPassword_Success()`
- **Scenario**: User requests password reset
- **Given**: Valid email
- **When**: `forgotPassword(request)` is called
- **Then**:
  - OTP generated
  - Email sent with reset instructions
- **Verifications**: Mail sent
#### ❌ Bad Case: Forgot password email not found throws exception
**Test**: `forgotPassword_NotFound_ThrowsException()`
- **Scenario**: Email doesn't exist
- **Given**: Unknown email
- **When**: `forgotPassword(request)` is called
- **Then**: `ApplicationException` with `EMAIL_NOT_FOUND` error
- **Verifications**: No email sent
### Verify Forgot Password OTP Tests
#### ✅ Happy Case: Verify forgot password OTP success - return reset token
**Test**: `verifyForgotPasswordOtp_Success()`
- **Scenario**: User verifies OTP for password reset
- **Given**: Valid email and OTP
- **When**: `verifyForgotPasswordOtp(request)` is called
- **Then**:
  - Reset token generated
  - OTP deleted
- **Verifications**: OTP validated and deleted
### Reset Password Tests
#### ✅ Happy Case: Reset password success - update password & return new tokens
**Test**: `resetPassword_Success()`
- **Scenario**: User resets password with reset token
- **Given**:
  - Valid reset token
  - New password
- **When**: `resetPassword(request)` is called
- **Then**:
  - Password updated (encrypted)
  - New token pair generated
- **Verifications**:
  - User saved with new password
  - Tokens generated
### Resend OTP Tests
#### ✅ Happy Case: Resend OTP success - delete old & send new
**Test**: `resendOtp_Success()`
- **Scenario**: User requests new OTP
- **Given**: Valid email
- **When**: `resendOtp(request)` is called
- **Then**:
  - Old OTP deleted
  - New OTP generated
  - Email sent
- **Verifications**:
  - OTP deleted
  - Mail sent with new OTP
### Get Current User Tests
#### ✅ Happy Case: Get current user success
**Test**: `getCurrentUser_Success()`
- **Scenario**: Retrieve authenticated user
- **Given**: Valid authentication context
- **When**: `getCurrentUser()` is called
- **Then**: Returns current user
- **Verifications**: User retrieved from repository
#### ❌ Bad Case: Get current user not found throws exception
**Test**: `getCurrentUser_NotFound_ThrowsException()`
- **Scenario**: User UUID not found
- **Given**: Authentication with invalid UUID
- **When**: `getCurrentUser()` is called
- **Then**: `ApplicationException` with `USER_NOT_FOUND` error
- **Verifications**: Repository queried
## Summary
- **Total Test Cases**: 18
- **Happy Cases**: 14
- **Bad Cases**: 4
- **Coverage Areas**:
  - User authentication (login)
  - User registration (all roles)
  - OTP verification
  - Profile completion (Dancer/Choreographer)
  - Password reset flow
  - Token refresh
  - Current user retrieval
## User Registration Flow
```
1. Register (email, password, role) → INACTIVE user + OTP sent
2. Verify OTP → ACTIVE user + tokens
3. Fill profile info (for DANCER/CHOREOGRAPHY) → Complete profile
```
## Password Reset Flow
```
1. Forgot password (email) → OTP sent
2. Verify OTP → Reset token
3. Reset password (token + new password) → Password updated + tokens
```
## Role-Based Registration
- **USER**: Simple registration, no additional profile
- **DANCER**: User + Dancer profile + profile completion required
- **CHOREOGRAPHY**: User + Choreography profile + profile completion required
- **STAFF/ADMIN**: Created by system, not via registration
## Key Testing Patterns
1. **Security First**: Password encoding, OTP validation
2. **Email Verification**: OTP-based verification
3. **Multi-Role Support**: Different flows for different roles
4. **Event-Driven**: Profile completion triggers events
5. **Token Management**: JWT-based authentication
6. **Error Handling**: Clear error messages
