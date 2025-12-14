# RoleServiceImplTest

## Overview
Unit tests for `RoleServiceImpl` covering role retrieval and creation functionality.

## Test Class Information
- **Package**: `capstone.dhop.site.service.implement`
- **Testing**: `RoleServiceImpl`
- **Framework**: JUnit 5 with Mockito
- **Extension**: `MockitoExtension`
- **Display Name**: "Role Service Unit Tests"

## Mocked Dependencies
- `RoleRepository` - Role data persistence

## Test Data Setup
```java
@BeforeEach
void setUp() {
    adminRole = Role.builder().name(RoleEnum.ADMIN).build();
    adminRole.setId(1L);
    
    userRole = Role.builder().name(RoleEnum.USER).build();
    userRole.setId(2L);
    
    staffRole = Role.builder().name(RoleEnum.STAFF).build();
    staffRole.setId(3L);
    
    dancerRole = Role.builder().name(RoleEnum.DANCER).build();
    dancerRole.setId(4L);
    
    choreographyRole = Role.builder().name(RoleEnum.CHOREOGRAPHY).build();
    choreographyRole.setId(5L);
}
```

## Available Role Types
- **ADMIN**: Administrator role
- **USER**: Regular user role
- **STAFF**: Staff member role
- **DANCER**: Dancer/dance group role
- **CHOREOGRAPHY**: Choreographer role

## Test Cases

### getAllRole() Tests

#### ✅ Happy Case: Return list of all RoleEnum values
**Test**: `testGetAllRole_Success()`
- **Scenario**: Retrieve all available roles
- **Given**: Repository contains all 5 role types
- **When**: `getAllRole()` is called
- **Then**: 
  - Returns list of 5 RoleEnum values
  - Contains ADMIN, USER, STAFF, DANCER, CHOREOGRAPHY in order
- **Verifications**: `roleRepository.findAll()` called once

#### ✅ Happy Case: Return empty list when no roles exist
**Test**: `testGetAllRole_Empty()`
- **Scenario**: No roles in database
- **Given**: Repository returns empty list
- **When**: `getAllRole()` is called
- **Then**: 
  - Returns empty list (not null)
  - Size is 0
- **Verifications**: `roleRepository.findAll()` called once

#### ✅ Happy Case: Return single role when only one exists
**Test**: `testGetAllRole_SingleRole()`
- **Scenario**: Only one role in database
- **Given**: Repository contains only ADMIN role
- **When**: `getAllRole()` is called
- **Then**: 
  - Returns list with 1 element
  - Element is RoleEnum.ADMIN
- **Verifications**: `roleRepository.findAll()` called once

### findRoleByName() Tests

#### ✅ Happy Case: Return role when it exists
**Test**: `testFindRoleByName_RoleExists()`
- **Scenario**: Find existing role by name
- **Given**: ADMIN role exists in repository
- **When**: `findRoleByName(RoleEnum.ADMIN)` is called
- **Then**: 
  - Returns the ADMIN role
  - Role ID and name match expected values
- **Verifications**: 
  - `roleRepository.findByName()` called once
  - `roleRepository.save()` never called

#### ✅ Happy Case: Create and return new role when it does not exist
**Test**: `testFindRoleByName_RoleNotExists_CreateNew()`
- **Scenario**: Role doesn't exist, so create it
- **Given**: STAFF role doesn't exist in repository
- **When**: `findRoleByName(RoleEnum.STAFF)` is called
- **Then**: 
  - New STAFF role created
  - Created role saved to repository
  - Returns the newly created role
- **Verifications**: 
  - `roleRepository.findByName()` called once
  - `roleRepository.save()` called once

#### ✅ Happy Case: Create role with correct name when not found
**Test**: `testFindRoleByName_VerifySavedRole()`
- **Scenario**: Verify created role has correct attributes
- **Given**: CHOREOGRAPHY role doesn't exist
- **When**: `findRoleByName(RoleEnum.CHOREOGRAPHY)` is called
- **Then**: 
  - Role saved with correct name (CHOREOGRAPHY)
  - Returns saved role
- **Verifications**: Save called with role having matching name

#### ✅ Happy Case: Return existing role for USER
**Test**: `testFindRoleByName_UserRole()`
- **Scenario**: Find USER role
- **Given**: USER role exists
- **When**: `findRoleByName(RoleEnum.USER)` is called
- **Then**: 
  - Returns existing USER role
  - No new role created
- **Verifications**: Save never called

#### ✅ Happy Case: Return existing role for DANCER
**Test**: `testFindRoleByName_DancerRole()`
- **Scenario**: Find DANCER role
- **Given**: DANCER role exists
- **When**: `findRoleByName(RoleEnum.DANCER)` is called
- **Then**: 
  - Returns existing DANCER role
  - Role name matches RoleEnum.DANCER
- **Verifications**: Save never called

#### ✅ Happy Case: Handle all RoleEnum types
**Test**: `testFindRoleByName_AllRoleTypes()`
- **Scenario**: Test all role types can be found
- **Given**: All 5 role types exist in repository
- **When**: `findRoleByName()` called for each RoleEnum value
- **Then**: 
  - Each call returns correct role
  - Role names match requested enums
- **Verifications**: 
  - `findByName()` called 5 times
  - `save()` never called (all exist)

#### ✅ Happy Case: No save when role exists
**Test**: `testFindRoleByName_NoSaveWhenExists()`
- **Scenario**: Verify save not called for existing role
- **Given**: STAFF role exists
- **When**: `findRoleByName(RoleEnum.STAFF)` is called
- **Then**: Save operation not performed
- **Verifications**: 
  - `findByName()` called once
  - `save()` never called

#### ✅ Happy Case: Save called exactly once when role does not exist
**Test**: `testFindRoleByName_SaveCalledOnce()`
- **Scenario**: Verify single save operation for new role
- **Given**: ADMIN role doesn't exist
- **When**: `findRoleByName(RoleEnum.ADMIN)` is called
- **Then**: Save called exactly once
- **Verifications**: `save()` called once

### Integration Tests

#### ✅ Integration: findRoleByName followed by getAllRole should include created role
**Test**: `testFindRoleByName_ThenGetAllRole()`
- **Scenario**: Create role and verify it appears in list
- **Given**: 
  - CHOREOGRAPHY role initially doesn't exist
  - After creation, repository has all 5 roles
- **When**: 
  1. `findRoleByName(RoleEnum.CHOREOGRAPHY)` creates role
  2. `getAllRole()` retrieves all roles
- **Then**: 
  - Created role is returned from findRoleByName
  - getAllRole list includes CHOREOGRAPHY
  - Total count is 5
- **Verifications**: Integration between create and list operations

## Summary
- **Total Test Cases**: 11
- **Happy Cases**: 11
- **Bad Cases**: 0 (service handles missing roles by creating them)
- **Coverage Areas**:
  - Retrieve all roles
  - Find role by name
  - Create role if not exists
  - Handle all role types
  - Integration scenarios

## Business Logic
1. **Find or Create Pattern**: 
   - `findRoleByName()` implements find-or-create pattern
   - Never throws exception for missing role
   - Automatically creates role if not found

2. **Role Initialization**:
   - Application ensures all required roles exist
   - Lazy initialization on first access
   - No manual role creation needed

3. **Role Types**:
   - Fixed set of roles defined by RoleEnum
   - Cannot create roles outside enum
   - Type-safe role management

## Key Testing Patterns
1. **Existence Checking**: Verify findByName called before save
2. **Lazy Creation**: Roles created only when needed
3. **Idempotency**: Multiple calls with same enum return same role
4. **Completeness**: All enum values supported
5. **No Failures**: Service never fails, creates missing data

## Usage Patterns
```java
// Get existing or create new role
Role userRole = roleService.findRoleByName(RoleEnum.USER);

// List all available roles
List<RoleEnum> allRoles = roleService.getAllRole();
```

## Design Decisions
- **No Explicit Creation**: Users don't create roles directly
- **Enum-Driven**: Roles tied to RoleEnum for type safety
- **Auto-Initialize**: Missing roles created automatically
- **Repository Pattern**: Clean separation of concerns

