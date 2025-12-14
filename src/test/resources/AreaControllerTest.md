# AreaControllerTest

## Overview
Unit tests for `AreaController` REST API endpoints covering area retrieval operations.

## Test Class Information
- **Package**: `capstone.dhop.site.controller`
- **Testing**: `AreaController`
- **Framework**: JUnit 5 with Spring MockMvc
- **Annotation**: `@WebMvcTest(AreaController.class)`
- **Display Name**: "Area Controller Unit Test"

## Mocked Dependencies
- `AreaService` - Area management business logic

## Test Data Setup
```java
@BeforeEach (inline in tests)
AreaResponse area1 = new AreaResponse();
area1.setId(1L);
area1.setCity("Ho Chi Minh");
area1.setWard("Quan 1");

AreaResponse area2 = new AreaResponse();
area2.setId(2L);
area2.setCity("Ha Noi");
area2.setWard("Ba Dinh");
```

## API Endpoints Tested

### GET /areas
- **Purpose**: Retrieve all areas
- **Required Authentication**: Yes
- **Response**: 200 OK with List<AreaResponse>

### GET /areas/{id}
- **Purpose**: Retrieve specific area by ID
- **Required Authentication**: Yes
- **Path Variable**: id (Long)
- **Response**: 200 OK with AreaResponse

## Test Cases

### Get All Areas Tests

#### ✅ Happy Case: GET /areas - Should return list of areas with status 200
**Test**: `getAllAreas_Success()`
- **Scenario**: Retrieve all available areas
- **Given**: 
  - Authenticated user: testUser
  - Service returns 2 areas:
    - Area 1: Ho Chi Minh - Quan 1
    - Area 2: Ha Noi - Ba Dinh
- **When**: GET /areas
- **Then**: 
  - Status: 200 OK
  - Content-Type: application/json
  - Response array size: 2
  - First area ID: 1
  - First area city: "Ho Chi Minh"
  - Second area city: "Ha Noi"
- **Verifications**: AreaService getAreas called

**Response Example**:
```json
[
  {
    "id": 1,
    "city": "Ho Chi Minh",
    "ward": "Quan 1"
  },
  {
    "id": 2,
    "city": "Ha Noi",
    "ward": "Ba Dinh"
  }
]
```

### Get Area By ID Tests

#### ✅ Happy Case: GET /areas/{id} - Should return area detail with status 200
**Test**: `getAreaById_Success()`
- **Scenario**: Retrieve specific area by ID
- **Given**: 
  - Authenticated user: testUser
  - Area ID: 99
  - Service returns area:
    - ID: 99
    - City: "Da Nang"
    - Ward: "Hai Chau"
- **When**: GET /areas/99
- **Then**: 
  - Status: 200 OK
  - Response ID: 99
  - Response city: "Da Nang"
  - Response ward: "Hai Chau"
- **Verifications**: AreaService getAreaById called with 99

**Response Example**:
```json
{
  "id": 99,
  "city": "Da Nang",
  "ward": "Hai Chau"
}
```

#### ❌ Bad Case: GET /areas/{id} - Should return 404 when not found
**Test**: `getAreaById_NotFound()`
- **Scenario**: Area doesn't exist
- **Given**: 
  - Authenticated user: testUser
  - Area ID: 999 (doesn't exist)
  - Service throws ApplicationException(AREA_NOT_FOUND)
- **When**: GET /areas/999
- **Then**: 
  - Status: 404 NOT FOUND
  - Response message: "Không tìm thấy khu vực"
  - Response code: 404
- **Verifications**: AreaService getAreaById throws exception

**Error Response Example**:
```json
{
  "code": 404,
  "message": "Không tìm thấy khu vực"
}
```

## Summary
- **Total Test Cases**: 3
- **Happy Cases**: 2
- **Bad Cases**: 1
- **Coverage Areas**:
  - Get all areas
  - Get area by ID
  - Not found error handling
  - Authentication requirement

## API Endpoints Summary

| Method | Endpoint | Purpose | Auth Required | Success Status |
|--------|----------|---------|---------------|----------------|
| GET | /areas | List all areas | ✅ | 200 OK |
| GET | /areas/{id} | Get area details | ✅ | 200 OK |

## HTTP Status Codes

| Status | When Used |
|--------|-----------|
| 200 OK | Successful area retrieval |
| 404 NOT FOUND | Area ID doesn't exist |
| 401 UNAUTHORIZED | Not authenticated |

## Response Structure

### AreaResponse
```java
{
  "id": Long,
  "city": String,
  "ward": String
}
```

## Error Handling

### AREA_NOT_FOUND
- **HTTP Status**: 404 NOT FOUND
- **Error Code**: 404
- **Message**: "Không tìm thấy khu vực" (Area not found)
- **When**: Area with given ID doesn't exist

## Authentication

All endpoints require authentication:
- **Method**: @WithMockUser annotation in tests
- **Username**: "testUser" (mock)
- **Real Implementation**: JWT token required

## Vietnamese Messages

| English | Vietnamese |
|---------|------------|
| Area not found | Không tìm thấy khu vực |

## Area Data Structure

Areas represent geographical locations in Vietnam:
- **City** (Thành phố): Major city or province
  - Examples: Ho Chi Minh, Ha Noi, Da Nang
- **Ward** (Quận/Huyện): District or ward within city
  - Examples: Quan 1, Ba Dinh, Hai Chau

## Business Context

Areas are used for:
1. **User Location**: Dancers and choreographers specify service areas
2. **Search Filtering**: Users can filter by area
3. **Service Coverage**: Defines where services are available
4. **Booking Management**: Links bookings to locations

## Key Testing Patterns
1. **MockMvc Integration**: Test full HTTP request/response
2. **Authentication Testing**: All endpoints require auth
3. **JSON Response Validation**: Verify response structure
4. **Error Handling**: Test 404 scenarios
5. **Service Mocking**: Isolate controller from business logic
6. **@WithMockUser**: Mock authenticated user

## Test Utilities
- **@WebMvcTest**: Load only web layer (AreaController)
- **MockMvc**: Perform HTTP requests
- **@WithMockUser**: Mock authenticated user
- **@MockitoBean**: Mock AreaService
- **JSONPath**: Assert JSON response values

## Example Test Flow

```java
// 1. Setup mock data
AreaResponse area = new AreaResponse();
area.setId(1L);
area.setCity("Ho Chi Minh");

// 2. Mock service behavior
when(areaService.getAreaById(1L)).thenReturn(area);

// 3. Perform request with authentication
mockMvc.perform(get("/areas/1")
        .contentType(MediaType.APPLICATION_JSON))
        
// 4. Verify response
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.city").value("Ho Chi Minh"));
```

## Best Practices Applied
1. ✅ Test successful retrieval (list and detail)
2. ✅ Test error scenarios (404 not found)
3. ✅ Verify authentication requirement
4. ✅ Test JSON response structure
5. ✅ Use descriptive test names
6. ✅ Mock service properly
7. ✅ Verify HTTP status codes
8. ✅ Test with Vietnamese error messages

## Additional Notes

### Read-Only Operations
- All area endpoints are read-only (GET only)
- No POST, PUT, DELETE operations exposed to regular users
- Area management likely done by administrators through different endpoints or system initialization

### Service Areas in Vietnam
Common cities tested:
- **Ho Chi Minh** (Thành phố Hồ Chí Minh): Largest city in southern Vietnam
- **Ha Noi** (Hà Nội): Capital city in northern Vietnam
- **Da Nang** (Đà Nẵng): Major city in central Vietnam

### Integration with Other Features
Areas integrate with:
- **Dancer Profiles**: Dancers specify service areas
- **Choreographer Profiles**: Choreographers specify service areas
- **Booking System**: Bookings linked to areas
- **Search/Filter**: Users filter by area

## Coverage Gaps

Potential additional tests (not currently implemented):
- GET /areas with empty database
- GET /areas/{id} with invalid ID format (string instead of number)
- Performance testing with large number of areas
- Pagination testing (if implemented)

The current tests focus on core functionality with emphasis on successful retrieval and not-found error handling.

