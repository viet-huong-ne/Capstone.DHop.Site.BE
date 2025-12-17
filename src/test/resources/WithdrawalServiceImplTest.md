# WithdrawalServiceImplTest
## Overview
Unit tests for `WithdrawalServiceImpl` covering withdrawal request submission, approval, denial, and retrieval.
## Test Class Information
- **Package**: `capstone.dhop.site.service.implement`
- **Testing**: `WithdrawalServiceImpl`
- **Framework**: JUnit 5 with Mockito
- **Extension**: `MockitoExtension`
- **Display Name**: "Withdrawal Service Unit Test"
## Mocked Dependencies
- `AuthService` - Authentication and current user
- `StatusHelperService` - Status management
- `WithdrawalRepository` - Withdrawal data persistence
- `ApplicationEventPublisher` - Notification event publishing
## Business Rules
- **Minimum Withdrawal**: 300,000 VND
- **Balance Check**: Withdrawal amount cannot exceed wallet balance
- **Status Flow**: REQUEST → SUCCESS or FAIL
## Test Cases
### Submit Withdrawal Request Tests
#### ✅ Happy Case: Submit withdrawal request successfully when balance enough and amount > 300k
**Test**: `submitWithdrawalRequest_Success()`
- **Scenario**: Valid withdrawal request
- **Given**:
  - Withdrawal amount: 500,000 VND
  - Wallet balance: 1,000,000 VND
  - Valid bank account
- **When**: `submitWithdrawalRequest()` is called
- **Then**:
  - Returns success response (code 200)
  - Message: "Yêu cầu rút tiền đã được gửi thành công."
  - Withdrawal saved with REQUEST status
- **Verifications**: Repository save called with correct data
#### ❌ Bad Case: Submit withdrawal request fails when amount < 300k
**Test**: `submitWithdrawalRequest_AmountTooLow_ThrowsException()`
- **Scenario**: Amount below minimum
- **Given**: Withdrawal amount: 299,999 VND (< 300,000)
- **When**: `submitWithdrawalRequest()` is called
- **Then**: `ApplicationException` with `MIN_WITHDRAW_AMOUNT` error
- **Verifications**: Repository save never called
#### ❌ Bad Case: Submit withdrawal request fails when amount > balance
**Test**: `submitWithdrawalRequest_ExceedBalance_ThrowsException()`
- **Scenario**: Insufficient balance
- **Given**:
  - Withdrawal amount: 500,000 VND
  - Wallet balance: 400,000 VND
- **When**: `submitWithdrawalRequest()` is called
- **Then**: `ApplicationException` with `WITHDRAW_EXCEED_BALANCE` error
- **Verifications**: Repository save never called
### Approve Withdrawal Tests
#### ✅ Happy Case: Approve withdrawal - subtract balance, create transaction, update status, publish event
**Test**: `approveWithdrawal_Success()`
- **Scenario**: Staff approves withdrawal request
- **Given**:
  - Withdrawal ID: 1
  - Withdrawal amount: 300,000 VND
  - Wallet balance: 1,000,000 VND
  - Admin user
- **When**: `approveWithdrawal(1L)` is called
- **Then**:
  - Wallet balance reduced to 700,000 VND
  - WalletTransaction created with -300,000 VND
  - Withdrawal status → SUCCESS
  - Withdrawal processedBy set to admin
  - Withdrawal processedAt set
  - Notification event published
- **Verifications**:
  - Wallet transaction created
  - Status updated
  - Event published
#### ❌ Bad Case: Approve withdrawal not found throws exception
**Test**: `approveWithdrawal_NotFound_ThrowsException()`
- **Scenario**: Withdrawal ID doesn't exist
- **Given**: Withdrawal ID 1 doesn't exist
- **When**: `approveWithdrawal(1L)` is called
- **Then**: `ApplicationException` with `WITHDRAWAL_NOT_FOUND` error
- **Verifications**: No data modified
### Deny Withdrawal Tests
#### ✅ Happy Case: Deny withdrawal - update status FAIL, add note, publish event
**Test**: `denyWithdrawal_Success()`
- **Scenario**: Staff denies withdrawal request
- **Given**:
  - Withdrawal ID: 1
  - Note: "Sai stk"
  - Admin user
- **When**: `denyWithdrawal(1L, request)` is called
- **Then**:
  - Withdrawal status → FAIL
  - Note added: "Sai stk"
  - ProcessedBy set to admin
  - ProcessedAt set
  - Notification event published
- **Verifications**:
  - Withdrawal saved
  - Event published
### Get Pending Withdrawals Tests
#### ✅ Happy Case: Get all pending withdrawals returns list
**Test**: `getAllPendingWithdrawals_Success()`
- **Scenario**: Retrieve all withdrawal requests
- **Given**: 1 withdrawal with REQUEST status
- **When**: `getAllPendingWithdrawals()` is called
- **Then**:
  - Returns list with 1 withdrawal
  - Amount: 500,000 VND
- **Verifications**: Repository findAllByStatus called
### Get Current User Withdrawal Tests
#### ✅ Happy Case: Get my withdrawal returns list
**Test**: `getCurrentUserWithdrawal_Success()`
- **Scenario**: User views their withdrawal history
- **Given**: User has 2 withdrawals
- **When**: `getCurrentUserWithdrawal()` is called
- **Then**: Returns list with 2 withdrawals
- **Verifications**: 
  - AuthService getCurrentUser called
  - Repository findAllByUser called
## Summary
- **Total Test Cases**: 8
- **Happy Cases**: 5
- **Bad Cases**: 3
- **Coverage Areas**:
  - Submit withdrawal requests
  - Approve withdrawal requests
  - Deny withdrawal requests
  - Get pending withdrawals (staff)
  - Get user withdrawals (user)
  - Balance validation
  - Amount validation
  - Notification events
## Status Flow
```
REQUEST (Initial) 
    ↓
    ├─→ SUCCESS (Approved)
    └─→ FAIL (Denied)
```
## Key Business Logic
1. **Minimum Amount**: Must be ≥ 300,000 VND
2. **Balance Check**: Amount ≤ wallet balance
3. **Transaction Creation**: On approval, create negative wallet transaction
4. **Notification**: Events published on approve/deny
5. **Audit Trail**: processedBy and processedAt tracked
## Withdrawal Response Fields
```java
WithdrawalResponse {
    withdrawalId: Long
    amount: BigDecimal
    bankAccount: String
    description: String
    status: String
    processedBy: User
    processedAt: Instant
    note: String (for denial)
}
```
## Key Testing Patterns
1. **Validation First**: Amount and balance checked before processing
2. **Transaction Safety**: Wallet balance modified atomically
3. **Audit Trail**: Admin actions tracked
4. **Event Notification**: Users notified of approval/denial
5. **Error Handling**: Clear error messages for invalid requests
