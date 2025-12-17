# WalletTransactionServiceImplTest

## Overview
Unit tests for `WalletTransactionServiceImpl` covering wallet transaction history retrieval with pagination.

## Test Class Information
- **Package**: `capstone.dhop.site.service.implement`
- **Testing**: `WalletTransactionServiceImpl`
- **Framework**: JUnit 5 with Mockito
- **Extension**: `MockitoExtension`

## Mocked Dependencies
- `WalletTransactionRepository` - Wallet transaction data persistence
- `SecurityContext` - Authentication context
- `Authentication` - User authentication

## Test Data Setup
```java
@BeforeEach
void setUp() {
    testUserUUID = "test-uuid-123";
    testUser = new User();
    testUser.setUserUUID(testUserUUID);
    
    testWallet = new Wallet();
    testWallet.setBalance(BigDecimal.valueOf(1000.00));
    
    testTransaction = WalletTransaction.builder()
            .type(WalletTransactionType.DEPOSIT)
            .amount(BigDecimal.valueOf(500.00))
            .description("Test deposit")
            .wallet(testWallet)
            .status(testStatus)
            .payment(testPayment)
            .build();
}
```

## Transaction Types
- **DEPOSIT**: Money added to wallet
- **WITHDRAW**: Money withdrawn from wallet
- **REFUND**: Money refunded to wallet
- **PAYMENT**: Payment made from wallet

## Test Cases

### Get Wallet Transaction History Tests

#### ✅ Happy Case: Get wallet transaction history with valid pagination
**Test**: `testGetWalletTransactionHistory_Success()`
- **Scenario**: Retrieve paginated transaction history
- **Given**: 
  - Page number 1, page size 10
  - User has 1 transaction
- **When**: `getWalletTransactionHistory(1, 10)` is called
- **Then**: 
  - Returns PageResponse with 1 transaction
  - Contains correct transaction details
  - Page metadata correct (pageNo, pageSize, totalElements)
- **Verifications**: Repository queried with correct user UUID

#### ✅ Happy Case: Get wallet transaction history with multiple transactions
**Test**: `testGetWalletTransactionHistory_MultipleTransactions()`
- **Scenario**: User has multiple transactions
- **Given**: 
  - 2 transactions (DEPOSIT and WITHDRAW)
  - Page size 10
- **When**: `getWalletTransactionHistory()` is called
- **Then**: 
  - Returns 2 transactions
  - Total elements is 2
- **Verifications**: All transactions returned

#### ✅ Happy Case: Get wallet transaction history with page number 0 (auto-corrected to 1)
**Test**: `testGetWalletTransactionHistory_PageNumberZero()`
- **Scenario**: Invalid page number 0 provided
- **Given**: Page number 0
- **When**: `getWalletTransactionHistory(0, 10)` is called
- **Then**: 
  - Page number corrected to 1
  - Returns valid response
- **Verifications**: Auto-correction applied

#### ✅ Happy Case: Get wallet transaction history with negative page number (auto-corrected to 1)
**Test**: `testGetWalletTransactionHistory_NegativePageNumber()`
- **Scenario**: Negative page number provided
- **Given**: Page number -5
- **When**: `getWalletTransactionHistory(-5, 10)` is called
- **Then**: Page number corrected to 1
- **Verifications**: Graceful handling of invalid input

#### ✅ Happy Case: Get wallet transaction history with page size 0 (auto-corrected to 1)
**Test**: `testGetWalletTransactionHistory_PageSizeZero()`
- **Scenario**: Invalid page size 0
- **Given**: Page size 0
- **When**: `getWalletTransactionHistory(1, 0)` is called
- **Then**: Page size corrected to 1
- **Verifications**: Minimum page size enforced

#### ✅ Happy Case: Get wallet transaction history with negative page size (auto-corrected to 1)
**Test**: `testGetWalletTransactionHistory_NegativePageSize()`
- **Scenario**: Negative page size provided
- **Given**: Page size -10
- **When**: `getWalletTransactionHistory(1, -10)` is called
- **Then**: Page size corrected to 1
- **Verifications**: Auto-correction for negative values

#### ✅ Happy Case: Get wallet transaction history with empty result
**Test**: `testGetWalletTransactionHistory_EmptyResult()`
- **Scenario**: User has no transactions
- **Given**: Empty transaction list
- **When**: `getWalletTransactionHistory()` is called
- **Then**: 
  - Returns empty list (not null)
  - Total elements is 0
- **Verifications**: Handles empty data gracefully

#### ✅ Happy Case: Get wallet transaction history without payment (null orderCode)
**Test**: `testGetWalletTransactionHistory_WithoutPayment()`
- **Scenario**: Transaction has no associated payment
- **Given**: Transaction with null payment
- **When**: `getWalletTransactionHistory()` is called
- **Then**: 
  - Returns transaction
  - OrderCode is null
- **Verifications**: Nullable payment handled

#### ✅ Happy Case: Get wallet transaction history with different transaction types
**Test**: `testGetWalletTransactionHistory_DifferentTransactionTypes()`
- **Scenario**: Multiple transaction types
- **Given**: 3 transactions (DEPOSIT, WITHDRAW, REFUND)
- **When**: `getWalletTransactionHistory()` is called
- **Then**: 
  - Returns all 3 transactions
  - Each has correct type
- **Verifications**: All transaction types supported

### Get Wallet Transaction History By ID Tests

#### ✅ Happy Case: Get wallet transaction by ID successfully
**Test**: `testGetWalletTransactionHistoryById_Success()`
- **Scenario**: Retrieve specific transaction
- **Given**: Valid transaction ID
- **When**: `getWalletTransactionHistoryById(1L)` is called
- **Then**: 
  - Returns transaction response
  - All fields populated correctly
- **Verifications**: Repository findByIdWithAllRelations called

#### ❌ Bad Case: Get wallet transaction by ID when transaction not found
**Test**: `testGetWalletTransactionHistoryById_NotFound()`
- **Scenario**: Transaction doesn't exist
- **Given**: Transaction ID 999 doesn't exist
- **When**: `getWalletTransactionHistoryById(999L)` is called
- **Then**: `ApplicationException` with `WALLET_TRANSACTION_NOT_FOUND` error
- **Verifications**: Repository queried

#### ✅ Happy Case: Get wallet transaction by ID with null payment
**Test**: `testGetWalletTransactionHistoryById_WithNullPayment()`
- **Scenario**: Transaction without payment
- **Given**: Transaction has null payment
- **When**: `getWalletTransactionHistoryById()` is called
- **Then**: 
  - Returns transaction
  - OrderCode is null
- **Verifications**: Null payment handled

#### ✅ Happy Case: Get wallet transaction by ID with null status
**Test**: `testGetWalletTransactionHistoryById_WithNullStatus()`
- **Scenario**: Transaction without status
- **Given**: Transaction has null status
- **When**: `getWalletTransactionHistoryById()` is called
- **Then**: 
  - Returns transaction
  - Status is null
- **Verifications**: Null status handled

#### ✅ Happy Case: Get wallet transaction by ID with booking
**Test**: `testGetWalletTransactionHistoryById_WithBooking()`
- **Scenario**: Transaction linked to booking
- **Given**: Transaction with booking ID 100
- **When**: `getWalletTransactionHistoryById()` is called
- **Then**: Returns transaction with booking data
- **Verifications**: Booking relationship loaded

#### ❌ Bad Case: Get wallet transaction by ID with null ID
**Test**: `testGetWalletTransactionHistoryById_NullId()`
- **Scenario**: Null transaction ID provided
- **Given**: Transaction ID is null
- **When**: `getWalletTransactionHistoryById(null)` is called
- **Then**: `ApplicationException` with `WALLET_TRANSACTION_NOT_FOUND` error
- **Verifications**: Null ID rejected

#### ✅ Happy Case: Get wallet transaction by ID with large amount
**Test**: `testGetWalletTransactionHistoryById_LargeAmount()`
- **Scenario**: Transaction with large monetary value
- **Given**: Transaction amount is 999,999.99
- **When**: `getWalletTransactionHistoryById()` is called
- **Then**: Returns transaction with correct amount
- **Verifications**: Large numbers handled correctly

## Summary
- **Total Test Cases**: 17
- **Happy Cases**: 14
- **Bad Cases**: 3
- **Coverage Areas**:
  - Paginated transaction history
  - Individual transaction retrieval
  - Pagination parameter validation
  - Transaction type handling
  - Null value handling
  - Empty result handling

## Business Rules Tested
1. **Pagination**:
   - Page number must be ≥ 1 (auto-corrected)
   - Page size must be ≥ 1 (auto-corrected)
   - Returns empty list when no data

2. **Transaction Ordering**:
   - Transactions ordered by createdAt DESC
   - Most recent transactions first

3. **Transaction Types**:
   - DEPOSIT: Positive amount
   - WITHDRAW: Negative amount
   - REFUND: Money returned
   - PAYMENT: Payment for services

4. **Optional Fields**:
   - Payment can be null
   - Status can be null
   - Booking optional

## Key Testing Patterns
1. **Input Validation**: Auto-correction for invalid pagination parameters
2. **Null Safety**: Handles null payment, status gracefully
3. **Pagination**: Proper page response structure
4. **Ordering**: Transactions ordered chronologically
5. **Type Safety**: All transaction types supported
6. **Error Handling**: Clear exceptions for not found scenarios

## Response Structure
```java
PageResponse<List<WalletTransactionResponse>> {
    items: List<WalletTransactionResponse>,
    pageNo: int,
    pageSize: int,
    totalElements: long,
    totalPages: int
}

WalletTransactionResponse {
    walletTransactionId: Long,
    amount: BigDecimal,
    description: String,
    type: WalletTransactionType,
    orderCode: String (nullable),
    status: String (nullable),
    createdAt: Instant
}
```

