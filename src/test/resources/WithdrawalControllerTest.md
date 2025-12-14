# WithdrawalControllerTest
8. ✅ Organize tests by endpoint
7. ✅ Use descriptive test names
6. ✅ Verify service method calls
5. ✅ Test error scenarios (404, 400, 403, 401)
4. ✅ Test input validation
3. ✅ Test authorization (role-based access)
2. ✅ Test authentication requirements
1. ✅ Test each endpoint with valid data
## Best Practices Applied

- **@MockitoBean**: Mock service layer
- **ObjectMapper**: JSON serialization/deserialization
- **MockMvc**: Perform HTTP requests
- **@WithMockUser**: Mock authenticated user with roles
- **@WebMvcTest**: Loads only web layer
## Test Utilities

8. **CSRF Protection**: Disabled in test configuration
7. **Error Handling**: Verify exception translation to HTTP responses
6. **Authorization**: Test role-based endpoint access
5. **Authentication**: Test both authenticated and unauthenticated requests
4. **HTTP Status Codes**: Verify correct status for each scenario
3. **Input Validation**: Test request body validation
2. **Security Testing**: Verify role-based access control
1. **MockMvc Integration**: Test full HTTP request/response cycle
## Key Testing Patterns

```
}
  "processedBy": "admin@example.com"
  "note": "Withdrawal request denied due to insufficient funds",
  "status": "FAIL",
  "withdrawalId": 1,
{
// Response: 200 OK

}
  "note": "Withdrawal request denied due to insufficient funds"
{
// Request: PATCH /withdrawals/deny/1
```json
### Deny Withdrawal

```
}
  }
    "status": "PENDING"
    "amount": 500000,
    "withdrawalId": 1,
  "result": {
  "message": "Success",
  "code": 200,
{
// Response: 201 CREATED

}
  "description": "My Request"
  "bankAccount": "1234567890",
  "amount": 500000,
{
// Request: POST /withdrawals
```json
### Submit Withdrawal Request

## Request/Response Examples

| 404 NOT FOUND | Withdrawal not found |
| 403 FORBIDDEN | Insufficient permissions |
| 401 UNAUTHORIZED | Not authenticated |
| 400 BAD REQUEST | Invalid input data |
| 201 CREATED | Successful POST withdrawal request |
| 200 OK | Successful GET, PATCH operations |
|--------|-----------|
| Status | When Used |

## HTTP Status Codes

| GET /withdrawals/list | Authenticated | View own withdrawals |
| PATCH /withdrawals/deny/{id} | STAFF | Deny request |
| PATCH /withdrawals/approve/{id} | STAFF | Approve request |
| GET /withdrawals | STAFF | View all pending |
| POST /withdrawals | DANCER, CHOREOGRAPHY | Submit withdrawal |
|----------|--------------|---------|
| Endpoint | Required Role | Purpose |

## Role-Based Access Control

  - Input validation
  - Authentication validation
  - Role-based access control
  - Get user withdrawals
  - Deny withdrawals (staff)
  - Approve withdrawals (staff)
  - Get all pending withdrawals (staff)
  - Submit withdrawal requests
- **Coverage Areas**:
- **Bad Cases**: 8
- **Happy Cases**: 5
- **Total Test Cases**: 13
## Summary

- **Verifications**: Service never called
- **Then**: Status: 401 UNAUTHORIZED
- **When**: GET /withdrawals/list
- **Given**: No authentication
- **Scenario**: Unauthenticated request
**Test**: `testGetCurrentWithdrawals_Unauthorized()`
#### ❌ Bad Case: Get current withdrawals - 401 UNAUTHORIZED

- **Verifications**: Service getCurrentUserWithdrawal called
  - Returns list with 1 withdrawal
  - Status: 200 OK
- **Then**: 
- **When**: GET /withdrawals/list
  - User has 1 withdrawal
  - Authenticated user with DANCER role
- **Given**: 
- **Scenario**: User views their withdrawal history
**Test**: `testGetCurrentWithdrawals_Success()`
#### ✅ Happy Case: Get current withdrawals - 200 OK (Authenticated User)

### Get Current Withdrawals Tests

- **Verifications**: Service throws WITHDRAWAL_NOT_FOUND exception
- **Then**: Status: 404 NOT FOUND
- **When**: PATCH /withdrawals/deny/999
  - Withdrawal ID 999 doesn't exist
  - User with STAFF role
- **Given**: 
- **Scenario**: Withdrawal doesn't exist
**Test**: `testDenyWithdrawal_NotFound()`
#### ❌ Bad Case: Deny withdrawal - 404 NOT FOUND

- **Verifications**: Service never called
- **Then**: Status: 400 BAD REQUEST
- **When**: PATCH /withdrawals/deny/1 with null note
  - Note is null
  - User with STAFF role
- **Given**: 
- **Scenario**: Deny request without note
**Test**: `testDenyWithdrawal_InvalidInput()`
#### ❌ Bad Case: Deny withdrawal - 400 BAD REQUEST (Null Note)

- **Verifications**: Service denyWithdrawal called with ID and note
- **Then**: Status: 200 OK
- **When**: PATCH /withdrawals/deny/1 with note
  - Withdrawal ID 1 exists
  - Valid note request
  - User with STAFF role
- **Given**: 
- **Scenario**: Staff denies withdrawal with note
**Test**: `testDenyWithdrawal_Success()`
#### ✅ Happy Case: Deny withdrawal - 200 OK (STAFF)

### Deny Withdrawal Tests

- **Verifications**: Service never called
- **Then**: Status: 403 FORBIDDEN
- **When**: PATCH /withdrawals/approve/1
- **Given**: User with DANCER role (not STAFF)
- **Scenario**: DANCER tries to approve withdrawal
**Test**: `testApproveWithdrawal_Forbidden()`
#### ❌ Bad Case: Approve withdrawal - 403 FORBIDDEN (DANCER)

- **Verifications**: Service throws WITHDRAWAL_NOT_FOUND exception
- **Then**: Status: 404 NOT FOUND
- **When**: PATCH /withdrawals/approve/999
  - Withdrawal ID 999 doesn't exist
  - User with STAFF role
- **Given**: 
- **Scenario**: Withdrawal doesn't exist
**Test**: `testApproveWithdrawal_NotFound()`
#### ❌ Bad Case: Approve withdrawal - 404 NOT FOUND (Service throws Exception)

- **Verifications**: Service approveWithdrawal called with ID 1
  - Returns approved withdrawal with ID 1
  - Status: 200 OK
- **Then**: 
- **When**: PATCH /withdrawals/approve/1
  - Withdrawal ID 1 exists
  - User with STAFF role
- **Given**: 
- **Scenario**: Staff approves withdrawal request
**Test**: `testApproveWithdrawal_Success()`
#### ✅ Happy Case: Approve withdrawal - 200 OK (STAFF)

### Approve Withdrawal Tests

- **Verifications**: Service getAllPendingWithdrawals called
  - Response contains withdrawal ID 1
  - Returns list with 1 withdrawal
  - Status: 200 OK
- **Then**: 
- **When**: GET /withdrawals
- **Given**: User with STAFF role
- **Scenario**: Staff retrieves all pending withdrawals
**Test**: `testGetAllWithdrawals_Success()`
#### ✅ Happy Case: Get all withdrawals - 200 OK

### Get All Withdrawals Tests

- **Verifications**: Service never called
- **Then**: Status: 400 BAD REQUEST
- **When**: POST /withdrawals with invalid data
  - Empty bank account
  - Invalid amount (100 VND, below minimum)
  - User with DANCER role
- **Given**: 
- **Scenario**: Invalid request data
**Test**: `testSubmitWithdrawalRequest_InvalidInput_BadRequest()`
#### ❌ Bad Case: Submit withdrawal request - 400 BAD REQUEST (Invalid Input)

- **Verifications**: Service never called
- **Then**: Status: 401 UNAUTHORIZED
- **When**: POST /withdrawals
- **Given**: No authentication
- **Scenario**: Unauthenticated request
**Test**: `testSubmitWithdrawalRequest_Unauthenticated_Unauthorized()`
#### ❌ Bad Case: Submit withdrawal request - 401 UNAUTHORIZED (No User)

- **Verifications**: Service never called
- **Then**: Status: 403 FORBIDDEN
- **When**: POST /withdrawals
- **Given**: User with USER role (not DANCER/CHOREOGRAPHY)
- **Scenario**: Regular USER tries to submit withdrawal
**Test**: `testSubmitWithdrawalRequest_UnauthorizedRole_Forbidden()`
#### ❌ Bad Case: Submit withdrawal request - 403 FORBIDDEN (USER role)

- **Verifications**: Service submitWithdrawalRequest called once
  - Response contains success message
  - Status: 201 CREATED
- **Then**: 
- **When**: POST /withdrawals with valid request
  - Valid bank account
  - Valid withdrawal request (500,000 VND)
  - User with DANCER role
- **Given**: 
- **Scenario**: Dancer submits withdrawal request successfully
**Test**: `testSubmitWithdrawalRequest_DancerRole_Success()`
#### ✅ Happy Case: Submit withdrawal request - 201 CREATED (DANCER)

### Submit Withdrawal Request Tests

## Test Cases

- **Response**: 200 OK with List<WithdrawalResponse>
- **Required Role**: Authenticated user
- **Purpose**: Get current user's withdrawal history
### GET /withdrawals/list

- **Response**: 200 OK with WithdrawalResponse
- **Request Body**: WithdrawalNoteRequest
- **Required Role**: STAFF
- **Purpose**: Deny withdrawal request
### PATCH /withdrawals/deny/{id}

- **Response**: 200 OK with WithdrawalResponse
- **Required Role**: STAFF
- **Purpose**: Approve withdrawal request
### PATCH /withdrawals/approve/{id}

- **Response**: 200 OK with List<WithdrawalResponse>
- **Required Role**: STAFF
- **Purpose**: Get all pending withdrawals
### GET /withdrawals

- **Response**: 201 CREATED with ResponseData
- **Request Body**: WithdrawalRequest
- **Required Role**: DANCER or CHOREOGRAPHY
- **Purpose**: Submit new withdrawal request
### POST /withdrawals

## API Endpoints Tested

```
}
            .build();
            .bankAccount("1234567890")
            .status("PENDING")
            .description("Withdrawal request")
            .amount(new BigDecimal("500000"))
            .email("dancer@example.com")
            .name("Dancer User")
            .avatar("avatar.jpg")
            .withdrawalId(1L)
    withdrawalResponse = WithdrawalResponse.builder()

            .build();
            .note("Withdrawal request denied due to insufficient funds")
    validNoteRequest = WithdrawalNoteRequest.builder()

            .build();
            .description("My Request")
            .bankAccount("1234567890")
            .amount(new BigDecimal("500000"))
    validWithdrawalRequest = WithdrawalRequest.builder()
void setUp() {
@BeforeEach
```java
## Test Data Setup

- `WithdrawalService` - Withdrawal business logic service
## Mocked Dependencies

```
}
    }
        return http.build();
            );
                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
            .exceptionHandling(e -> e
            .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
            .csrf(AbstractHttpConfigurer::disable)
        http
    public SecurityFilterChain filterChain(HttpSecurity http) {
    @Bean
static class TestSecurityConfig {
@EnableMethodSecurity
@TestConfiguration
```java
### Security Setup

## Test Configuration

- **Display Name**: "WithdrawalController Unit Tests"
- **Extension**: `@WebMvcTest` with custom security configuration
- **Framework**: JUnit 5 with Spring MockMvc
- **Testing**: `WithdrawalController`
- **Package**: `capstone.dhop.site.controller`
## Test Class Information

Unit tests for `WithdrawalController` REST API endpoints covering withdrawal request submission, approval, denial, and retrieval operations with role-based access control.
## Overview


