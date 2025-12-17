# TokenServiceImplTest

## Overview
Unit tests for `TokenServiceImpl` covering JWT token generation, verification, introspection, and extraction functionality.

## Test Class Information
- **Package**: `capstone.dhop.site.service.implement`
- **Testing**: `TokenServiceImpl`
- **Framework**: JUnit 5 with Mockito
- **Extension**: `MockitoExtension`
- **Display Name**: "Token Service Unit Test"

## Test Configuration
- **JWT Key**: "test-secret-key-that-is-long-enough-for-hs512-algorithm-minimum-64-bytes"
- **Valid Duration**: 3600 seconds (1 hour)
- **Refreshable Duration**: 86400 seconds (24 hours)
- **Reset Duration**: 1800 seconds (30 minutes)
- **Algorithm**: HS512

## Test Data Setup
```java
@BeforeEach
void setUp() {
    // Setup test user with roles and permissions
    testUser = new User();
    testUser.setUserUUID("test-uuid-123");
    testUser.setEmail("test@example.com");
    
    // Setup STAFF role with VIEW_USER and CREATE_AREA permissions
    Role staffRole = new Role();
    staffRole.setName(RoleEnum.STAFF);
    staffRole.setPermissions(Set.of(viewUserPermission, createAreaPermission));
    testUser.setRoles(Set.of(staffRole));
    
    // Initialize signer and verifier
    tokenService.init();
}
```

## Test Cases

### Generate Token Pair Tests

#### ✅ Happy Case: Generate token pair successfully
**Test**: `testGenerateTokenPair_Success()`
- **Scenario**: Generate access and refresh tokens for user
- **Given**: Valid user with roles and permissions
- **When**: `generateTokenPair()` is called
- **Then**: 
  - Returns both access and refresh tokens
  - Tokens are different from each other
  - Neither token is empty

#### ✅ Happy Case: Generate token pair for user without roles
**Test**: `testGenerateTokenPair_UserWithoutRoles()`
- **Scenario**: Generate tokens for user with no roles
- **Given**: User with empty roles set
- **When**: `generateTokenPair()` is called
- **Then**: Successfully generates token pair

#### ✅ Happy Case: Access token contains user information
**Test**: `testGenerateTokenPair_AccessTokenContainsUserInfo()`
- **Scenario**: Verify access token claims
- **Given**: User with complete profile
- **When**: Token generated and claims extracted
- **Then**: Token contains:
  - Subject (userUUID)
  - Issuer ("dhop.site")
  - JWT ID
  - Type ("access")
  - Scope (roles)
  - Permissions
  - Subscriptions

#### ✅ Happy Case: Refresh token has correct type
**Test**: `testGenerateTokenPair_RefreshTokenHasCorrectType()`
- **Scenario**: Verify refresh token type claim
- **Given**: Generated token pair
- **When**: Refresh token claims extracted
- **Then**: 
  - Type claim equals "refresh"
  - Subject matches userUUID

### Verify Token Tests

#### ✅ Happy Case: Verify valid access token
**Test**: `testVerifyToken_ValidAccessToken()`
- **Scenario**: Verify unexpired access token
- **Given**: Freshly generated access token
- **When**: `verifyToken()` is called with access token
- **Then**: 
  - Returns valid JWT claims
  - Subject matches user UUID
  - Type is "access"

#### ✅ Happy Case: Verify valid refresh token
**Test**: `testVerifyToken_ValidRefreshToken()`
- **Scenario**: Verify unexpired refresh token
- **Given**: Freshly generated refresh token
- **When**: `verifyToken()` is called with refresh token
- **Then**: 
  - Returns valid JWT claims
  - Type is "refresh"

#### ❌ Bad Case: Verify token with invalid signature
**Test**: `testVerifyToken_InvalidSignature()`
- **Scenario**: Token with tampered signature
- **Given**: Token with invalid signature
- **When**: `verifyToken()` is called
- **Then**: `ApplicationException` thrown

#### ❌ Bad Case: Verify token with wrong type (access as refresh)
**Test**: `testVerifyToken_WrongTypeAccessAsRefresh()`
- **Scenario**: Access token used where refresh expected
- **Given**: Access token
- **When**: `verifyToken()` called expecting refresh token
- **Then**: `ApplicationException` with `INVALID_TOKEN` error

#### ❌ Bad Case: Verify token with wrong type (refresh as access)
**Test**: `testVerifyToken_WrongTypeRefreshAsAccess()`
- **Scenario**: Refresh token used where access expected
- **Given**: Refresh token
- **When**: `verifyToken()` called expecting access token
- **Then**: `ApplicationException` with `INVALID_TOKEN` error

#### ❌ Bad Case: Verify expired token
**Test**: `testVerifyToken_ExpiredToken()`
- **Scenario**: Token past expiration time
- **Given**: Token with -1 second duration (already expired)
- **When**: `verifyToken()` is called
- **Then**: `ApplicationException` thrown

#### ❌ Bad Case: Verify token with malformed format
**Test**: `testVerifyToken_MalformedToken()`
- **Scenario**: Invalid JWT format
- **Given**: String "this.is.not.a.valid.jwt.token"
- **When**: `verifyToken()` is called
- **Then**: `ParseException` thrown

#### ❌ Bad Case: Verify token without expiration time
**Test**: `testVerifyToken_NoExpirationTime()`
- **Scenario**: Token missing exp claim
- **Given**: Token without expiration
- **When**: `verifyToken()` is called
- **Then**: `Exception` thrown

### Introspect Token Tests

#### ✅ Happy Case: Introspect valid token
**Test**: `testIntrospectToken_ValidToken()`
- **Scenario**: Check if token is valid
- **Given**: Valid access token
- **When**: `introspectToken()` is called
- **Then**: 
  - Response isValid() returns true
  - UserUUID matches token subject

#### ❌ Bad Case: Introspect invalid token
**Test**: `testIntrospectToken_InvalidToken()`
- **Scenario**: Check invalid token
- **Given**: Malformed token "invalid.token.here"
- **When**: `introspectToken()` is called
- **Then**: 
  - Response isValid() returns false
  - UserUUID is null

#### ❌ Bad Case: Introspect expired token
**Test**: `testIntrospectToken_ExpiredToken()`
- **Scenario**: Check expired token
- **Given**: Token with -1 second duration
- **When**: `introspectToken()` is called
- **Then**: 
  - Response isValid() returns false

#### ❌ Bad Case: Introspect refresh token
**Test**: `testIntrospectToken_RefreshToken()`
- **Scenario**: Introspect refresh token (expects access)
- **Given**: Valid refresh token
- **When**: `introspectToken()` is called
- **Then**: 
  - Response isValid() returns false
  - Refresh tokens not valid for introspection

### Generate Reset Token Tests

#### ✅ Happy Case: Generate reset token successfully
**Test**: `testGenerateResetToken_Success()`
- **Scenario**: Generate password reset token
- **Given**: Valid user
- **When**: `generateResetToken()` is called
- **Then**: Non-empty reset token returned

#### ✅ Happy Case: Reset token contains user information
**Test**: `testGenerateResetToken_ContainsUserInfo()`
- **Scenario**: Verify reset token claims
- **Given**: Generated reset token
- **When**: Claims extracted
- **Then**: Contains userUUID, issuer, JWT ID, and type "access"

#### ✅ Happy Case: Reset token has shorter duration than access token
**Test**: `testGenerateResetToken_ShorterDuration()`
- **Scenario**: Reset token expires faster
- **Given**: Reset token and access token
- **When**: Expiration times compared
- **Then**: Reset token expires before or at same time as access token

#### ✅ Happy Case: Generate multiple reset tokens are different
**Test**: `testGenerateResetToken_MultipleTokensAreDifferent()`
- **Scenario**: Each reset token is unique
- **Given**: Two reset token generations
- **When**: Tokens compared
- **Then**: Tokens are different (different JWT IDs)

### Extract Claims Tests

#### ✅ Happy Case: Extract claims from valid token
**Test**: `testExtractClaims_ValidToken()`
- **Scenario**: Parse JWT claims
- **Given**: Valid access token
- **When**: `extractClaims()` is called
- **Then**: Returns claims with:
  - Subject (userUUID)
  - Issuer
  - Issue time
  - Expiration time
  - JWT ID

#### ❌ Bad Case: Extract claims from invalid token
**Test**: `testExtractClaims_InvalidToken()`
- **Scenario**: Parse invalid JWT
- **Given**: String "invalid.token.format"
- **When**: `extractClaims()` is called
- **Then**: `ApplicationException` with `INVALID_TOKEN` error

#### ❌ Bad Case: Extract claims from malformed token
**Test**: `testExtractClaims_MalformedToken()`
- **Scenario**: Parse non-JWT string
- **Given**: String "not-a-jwt-at-all"
- **When**: `extractClaims()` is called
- **Then**: `ApplicationException` with `INVALID_TOKEN` error

#### ✅ Happy Case: Extract claims shows scope for user with roles
**Test**: `testExtractClaims_ShowsScopeWithRoles()`
- **Scenario**: Token contains role information
- **Given**: User with STAFF role
- **When**: Claims extracted from token
- **Then**: Scope claim contains "STAFF"

#### ✅ Happy Case: Extract claims shows permissions
**Test**: `testExtractClaims_ShowsPermissions()`
- **Scenario**: Token contains permission information
- **Given**: User with permissions
- **When**: Claims extracted
- **Then**: Permissions claim is not null

#### ✅ Happy Case: Extract claims shows subscription permissions
**Test**: `testExtractClaims_ShowsSubscriptionPermissions()`
- **Scenario**: Token contains subscription data
- **Given**: User with subscriptions
- **When**: Claims extracted
- **Then**: Subscriptions claim is not null

#### ✅ Happy Case: Refresh token does not contain permissions
**Test**: `testExtractClaims_RefreshTokenNoPermissions()`
- **Scenario**: Refresh tokens omit detailed claims
- **Given**: Generated refresh token
- **When**: Claims extracted
- **Then**: 
  - Permissions claim is null
  - Subscriptions claim is null

### Edge Case Tests

#### ✅ Edge Case: User with null roles
**Test**: `testGenerateTokenPair_NullRoles()`
- **Scenario**: Handle null roles gracefully
- **Given**: User with roles set to null
- **When**: `generateTokenPair()` is called
- **Then**: Token successfully generated

## Summary
- **Total Test Cases**: 29
- **Happy Cases**: 18
- **Bad Cases**: 11
- **Coverage Areas**:
  - Token generation (access, refresh, reset)
  - Token verification and validation
  - Token introspection
  - Claims extraction
  - Token type checking
  - Expiration handling
  - Signature validation

## Token Types
1. **Access Token**:
   - Short-lived (1 hour)
   - Contains full user information
   - Includes roles, permissions, and subscriptions
   - Type: "access"

2. **Refresh Token**:
   - Long-lived (24 hours)
   - Minimal claims (subject, type)
   - Type: "refresh"
   - Used to obtain new access tokens

3. **Reset Token**:
   - Medium-lived (30 minutes)
   - Used for password reset
   - Type: "access" (special purpose)
   - Single-use scenario

## Key Testing Patterns
1. **Token Lifecycle**: Generation → Verification → Extraction
2. **Type Safety**: Ensuring correct token type for operations
3. **Expiration Handling**: Proper rejection of expired tokens
4. **Signature Validation**: Invalid signatures are rejected
5. **Claim Validation**: All required claims present and correct
6. **Edge Cases**: Null/empty values handled gracefully

