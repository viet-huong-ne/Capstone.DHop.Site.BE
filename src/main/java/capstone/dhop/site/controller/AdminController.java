package capstone.dhop.site.controller;

import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.area.AreaRequest;
import capstone.dhop.site.dto.request.user.CreateStaffRequest;
import capstone.dhop.site.dto.response.area.AreaResponse;
import capstone.dhop.site.dto.response.user.UserDetailResponse;
import capstone.dhop.site.service.interfaces.AreaService;
import capstone.dhop.site.service.interfaces.PaginationService;
import capstone.dhop.site.service.interfaces.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.http.ResponseEntity.noContent;
import static org.springframework.http.ResponseEntity.ok;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@Tag(name = "Admin Controller", description = "Administration endpoints for areas and users")
class AdminController {

    private final AreaService areaService;
    private final UserService userService;
    private final PaginationService paginationService;

    @GetMapping("/areas")
    @Operation(summary = "Get all areas")
    ResponseEntity<List<AreaResponse>> getAllAreas() {
        return ok(areaService.getAreas());
    }

    @GetMapping("/areas/{areaId}")
    @Operation(summary = "Get area by id")
    ResponseEntity<AreaResponse> getAreaById(@PathVariable Long areaId) {
        return ok(areaService.getAreaById(areaId));
    }

    @PostMapping("/areas")
    @Operation(summary = "Create a new area")
    ResponseEntity<AreaResponse> createArea(@RequestBody AreaRequest request) {
        return ok(areaService.createArea(request));
    }

    @PutMapping("/areas/{areaId}")
    @Operation(summary = "Update an existing area")
    ResponseEntity<Void> updateArea(@PathVariable Long areaId, @RequestBody AreaRequest request) {
        areaService.updateArea(areaId, request);
        return ok().build();
    }

    @PutMapping("/areas/{areaId}/disable")
    @Operation(summary = "Disable an area")
    ResponseEntity<Void> disableArea(@PathVariable Long areaId) {
        areaService.disableArea(areaId);
        return ok().build();
    }

    @GetMapping("/areas/cities")
    @Operation(summary = "Get all cities (areas with city type)")
    ResponseEntity<List<AreaResponse>> getAllCities() {
        return ok(areaService.getAllAreaCity());
    }

    @PostMapping("/users/create")
    @Operation(summary = "Create a staff account")
    ResponseEntity<ResponseData> createStaffAccount(@RequestBody CreateStaffRequest request) {
        return ok(userService.createStaff(request));
    }

    @GetMapping("/users")
    @Operation(summary = "Get paginated list of users")
    ResponseEntity<PageResponse<List<UserDetailResponse>>> getAllUsers(
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String sortBy) {
        return ok(paginationService.getPaginatedResponse(pageNo, pageSize, sortBy, pageable -> userService.getAllUser()));
    }

    @PatchMapping("/users/{userId}/ban")
    ResponseEntity<Void> banUser(@PathVariable Long userId) {
        userService.banUser(userId);
        return noContent().build();
    }
}