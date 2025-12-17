# AreaServiceImplTest

## Overview
Unit tests for `AreaServiceImpl` covering area CRUD operations, status management, and batch import functionality.

## Test Class Information
- **Package**: `capstone.dhop.site.service.implement`
- **Testing**: `AreaServiceImpl`
- **Framework**: JUnit 5 with Mockito
- **Extension**: `MockitoExtension`
- **Display Name**: "Area Service Unit Test"

## Mocked Dependencies
- `AreaRepository` - Area data persistence
- `StatusHelperService` - Status management helper

## Test Cases

### Create Area Tests

#### ✅ Happy Case: Create area with ACTIVE status
**Test**: `createArea_Success()`
- **Scenario**: Successfully create a new area
- **Given**: Valid area request with city "HCM" and ward "District 1"
- **When**: `createArea()` is called
- **Then**: 
  - Area is saved with ACTIVE status
  - Response contains correct city name
- **Verifications**: 
  - `statusHelperService.get(StatusEnum.AREA_ACTIVE)` called once
  - `areaRepository.save()` called once

### Update Area Tests

#### ✅ Happy Case: Update fields when ID exists
**Test**: `updateArea_Success()`
- **Scenario**: Update existing area information
- **Given**: 
  - Existing area with ID 1
  - Update request with new city "HCM" and ward "District 1"
- **When**: `updateArea()` is called
- **Then**: 
  - Area fields updated
  - Area saved to repository
- **Verifications**: Area city changed from "Old City" to "HCM"

#### ❌ Bad Case: Update area when ID not found
**Test**: `updateArea_NotFound_ShouldThrowException()`
- **Scenario**: Attempt to update non-existent area
- **Given**: Area ID 999 doesn't exist
- **When**: `updateArea()` is called
- **Then**: `ApplicationException` with `AREA_NOT_FOUND` error
- **Verifications**: Repository save never called

### Disable Area Tests

#### ✅ Happy Case: Disable area when no relations exist
**Test**: `disableArea_NoRelations_Success()`
- **Scenario**: Disable area that has no dependencies
- **Given**: 
  - Area with empty choreographers, dancers, and bookings sets
  - Area ID 1 exists
- **When**: `disableArea()` is called
- **Then**: 
  - Area status changed to INACTIVE
  - Area saved to repository
- **Verifications**: 
  - Status set to INACTIVE
  - Repository save called once

#### ❌ Bad Case: Disable area when area is in use
**Test**: `disableArea_HasRelations_ShouldThrowException()`
- **Scenario**: Attempt to disable area with active bookings
- **Given**: Area has at least one booking
- **When**: `disableArea()` is called
- **Then**: `ApplicationException` with `AREA_IN_USE` error
- **Verifications**: Repository save never called

### Import Areas Tests

#### ✅ Happy Case: Skip import if city exists
**Test**: `importAreas_CityExists_ShouldSkip()`
- **Scenario**: City already exists in database
- **Given**: 
  - City "Hanoi" already exists
  - Wards list: ["Ba Dinh", "Tay Ho"]
- **When**: `importAreas()` is called
- **Then**: Import skipped, no data saved
- **Verifications**: 
  - `areaRepository.existsByCity()` returns true
  - `areaRepository.saveAll()` never called

#### ✅ Happy Case: Save all areas if city is new
**Test**: `importAreas_NewCity_ShouldSave()`
- **Scenario**: Import areas for new city
- **Given**: 
  - City "Hanoi" doesn't exist
  - Wards list: ["Ba Dinh", "Tay Ho"]
- **When**: `importAreas()` is called
- **Then**: 
  - All areas created with ACTIVE status
  - Areas saved to repository
- **Verifications**: 
  - `areaRepository.existsByCity()` returns false
  - `statusHelperService.get(StatusEnum.AREA_ACTIVE)` called
  - `areaRepository.saveAll()` called once with list of areas

## Summary
- **Total Test Cases**: 6
- **Happy Cases**: 4
- **Bad Cases**: 2
- **Coverage Areas**:
  - Create area with status
  - Update area information
  - Disable area with relation checking
  - Batch import areas
  - Validation and error handling

## Business Rules Tested
1. **Area Creation**: New areas are created with ACTIVE status by default
2. **Area Update**: Only existing areas can be updated
3. **Area Disable**: Areas can only be disabled if not in use (no choreographers, dancers, or bookings)
4. **Batch Import**: 
   - Prevents duplicate imports (checks if city exists)
   - Creates multiple ward areas for a city in one operation
   - All imported areas are ACTIVE by default

## Key Testing Patterns
1. **Existence Validation**: Checks for area existence before operations
2. **Relationship Validation**: Ensures area can be disabled only when no relations exist
3. **Status Management**: Proper status transitions (ACTIVE ↔ INACTIVE)
4. **Batch Operations**: Efficient bulk import with duplicate prevention
5. **Error Handling**: Appropriate exceptions for not found and in-use scenarios

