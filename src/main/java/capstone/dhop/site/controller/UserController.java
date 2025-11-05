package capstone.dhop.site.controller;

import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.chat.SearchUserRequest;
import capstone.dhop.site.dto.request.user.CreateStaffRequest;
import capstone.dhop.site.dto.request.user.UserFilterRequest;
import capstone.dhop.site.dto.request.user.UserUpdateRequest;
import capstone.dhop.site.dto.response.statistics.UserStatisticResponse;
import capstone.dhop.site.dto.response.user.UserResponse;
import capstone.dhop.site.model.enums.RoleEnum;
import capstone.dhop.site.service.interfaces.PaginationService;
import capstone.dhop.site.service.interfaces.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "User Controller")
@RequestMapping("/users")
class UserController {

    private final UserService userService;
    private final PaginationService paginationService;

    @GetMapping
    @Operation(summary = "Get all users")
    ResponseEntity<List<UserResponse>> getAllUser() {
        return ResponseEntity.ok(userService.getAllUser());
    }

    @PostMapping("/search")
    @Operation(summary = "Search user by name")
    ResponseEntity<List<UserResponse>> searchUser(@RequestBody SearchUserRequest request) {
        return ResponseEntity.ok(userService.searchUser(request));
    }

    @GetMapping("/info")
    @Operation(summary = "Get current user info")
    ResponseEntity<UserResponse> getCurrentUserInfo() {
        return ResponseEntity.ok(userService.getCurrentUserInfo());
    }

    @GetMapping("/{roleEnum}")
    @Operation(summary = "Get all choreographer or dancer with optional filters and pagination")
    public ResponseEntity<PageResponse<List<UserResponse>>> getAllChoreographerOrDancer(
            @PathVariable RoleEnum roleEnum,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) List<Long> danceTypes,
            @RequestParam(required = false) List<Long> areas,
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String sortBy) {
        UserFilterRequest filter = UserFilterRequest.builder()
                .name(name)
                .danceTypes(danceTypes)
                .areas(areas)
                .build();

        PageResponse<List<UserResponse>> response = paginationService.getPaginatedResponse(
                pageNo,
                pageSize,
                sortBy,
                pageable -> userService.getAllChoreographerOrDancer(roleEnum, filter, pageable));

        return ResponseEntity.ok(response);
    }

    @PostMapping("/staff")
    @Operation(summary = "API to create new staff")
    ResponseEntity<ResponseData> createStaff(@RequestBody CreateStaffRequest request) {
        return ResponseEntity.ok(userService.createStaff(request));
    }

    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "get thống kê cho hệ thống")
    ResponseEntity<UserStatisticResponse> getStatistics() {
        return ResponseEntity.ok(userService.getStatistics());
    }

    @PatchMapping("/profile")
    @Operation(summary = "API update profile for USER")
    ResponseEntity<Void> updateProfile(@RequestBody UserUpdateRequest request) {
        userService.userUpdateProfile(request);
        return ResponseEntity.ok().build();
    }
}
