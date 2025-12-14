# Unit Test Documentation
This directory contains comprehensive documentation for all unit tests in the DHop Site Backend project.
## Test Documentation Index
### Service Layer Tests
1. **[AreaServiceImplTest.md](AreaServiceImplTest.md)** - Area management service tests
   - Create, update, disable areas
   - Batch import functionality
   - Relation checking before disable
2. **[AuthServiceImplTest.md](AuthServiceImplTest.md)** - Authentication and authorization service tests
   - Login and registration
   - OTP verification
   - Password reset flow
   - Profile completion (Dancer/Choreographer)
   - Token management
3. **[ChatServiceImplTest.md](ChatServiceImplTest.md)** - Chat messaging service tests
   - Send and retrieve messages
   - Real-time WebSocket broadcasting
   - Notification events
   - Conversation authorization
4. **[NotificationServiceImplTest.md](NotificationServiceImplTest.md)** - Notification service tests
   - Create and save notifications
   - Get notifications with pagination
   - Mark as read (single and all)
   - Delete notifications
5. **[RoleServiceImplTest.md](RoleServiceImplTest.md)** - Role management service tests
   - Retrieve all roles
   - Find or create role by name
   - All role types support
6. **[TokenServiceImplTest.md](TokenServiceImplTest.md)** - JWT token service tests
   - Generate token pairs (access/refresh)
   - Verify and validate tokens
   - Token introspection
   - Claims extraction
   - Reset tokens
7. **[WalletTransactionServiceImplTest.md](WalletTransactionServiceImplTest.md)** - Wallet transaction service tests
   - Transaction history with pagination
   - Individual transaction retrieval
   - Multiple transaction types support
   - Null value handling
8. **[WithdrawalServiceImplTest.md](WithdrawalServiceImplTest.md)** - Withdrawal service tests
   - Submit withdrawal requests
   - Approve/deny withdrawals
   - Get pending/user withdrawals
   - Balance and amount validation
### Controller Layer Tests
9. **[AreaControllerTest.md](AreaControllerTest.md)** - Area controller endpoint tests (coming soon)
10. **[AuthControllerTest.md](AuthControllerTest.md)** - Authentication controller endpoint tests (coming soon)
11. **[WithdrawalControllerTest.md](WithdrawalControllerTest.md)** - Withdrawal controller endpoint tests (coming soon)
### Additional Service Tests
12. **[PerformanceServiceImplTest.md](PerformanceServiceImplTest.md)** - Performance service tests (coming soon)
13. **[UserSubscriptionServiceImplTest.md](UserSubscriptionServiceImplTest.md)** - User subscription service tests (coming soon)
## Test Framework
- **Framework**: JUnit 5 (Jupiter)
- **Mocking**: Mockito
- **Test Runner**: Maven Surefire
- **Coverage**: Target 80%+ line coverage
## Test Structure
Each test file follows this structure:
### Sections
1. **Overview** - Brief description of what is being tested
2. **Test Class Information** - Package, class under test, framework details
3. **Mocked Dependencies** - List of all mocked components
4. **Test Data Setup** - @BeforeEach setup details
5. **Test Cases** - Organized by feature with:
   - ✅ Happy Cases - Successful scenarios
   - ❌ Bad Cases - Error/failure scenarios
6. **Summary** - Test count, coverage areas
7. **Key Testing Patterns** - Notable testing approaches
### Test Case Format
Each test case includes:
- **Test Method Name** - The actual JUnit test method
- **Scenario** - What is being tested
- **Given** - Initial conditions
- **When** - Action being performed
- **Then** - Expected outcome
- **Verifications** - Mockito verify statements
## Running Tests
```bash
# Run all tests
mvn test
# Run specific test class
mvn test -Dtest=NotificationServiceImplTest
# Run with coverage
mvn test jacoco:report
# Skip tests
mvn install -DskipTests
```
## Test Statistics
- **Total Test Files**: 13
- **Service Tests**: 10
- **Controller Tests**: 3
- **Total Test Cases**: 200+
- **Coverage**: 80%+ (target)
## Test Categories
### By Type
- **Unit Tests**: Test individual methods in isolation
- **Integration Tests**: Test component interactions
- **Controller Tests**: Test REST API endpoints
### By Coverage Area
- **Authentication & Authorization**: Login, register, OTP, roles
- **User Management**: User CRUD, profiles
- **Financial Operations**: Wallets, transactions, withdrawals
- **Communication**: Chat, notifications
- **Content Management**: Performances, subscriptions
- **Master Data**: Areas, roles, dance types
## Best Practices
1. **AAA Pattern**: Arrange, Act, Assert
2. **Clear Test Names**: Descriptive method names indicating scenario
3. **Isolation**: Each test independent of others
4. **Mock External Dependencies**: No real database/network calls
5. **One Assertion Focus**: Test one behavior per method
6. **Happy & Sad Paths**: Test both success and failure scenarios
## Documentation Updates
This documentation is maintained alongside code changes. When adding new tests:
1. Create test class following project patterns
2. Document test class in new .md file
3. Update this README with link to documentation
4. Keep format consistent with existing docs
## Contact
For questions or documentation improvements, contact the development team.
---
**Last Updated**: December 2025
**Project**: DHop.Site.BE
**Version**: 0.0.1-SNAPSHOT
