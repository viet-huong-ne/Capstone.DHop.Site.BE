package capstone.dhop.site.controller;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.dancer.DancerSetStatusBookingRequest;
import capstone.dhop.site.dto.request.dancer.DancerUpdateRequest;
import capstone.dhop.site.dto.request.user.UserUpdateProfile;
import capstone.dhop.site.service.interfaces.DancerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/dancers")
@Tag(name = "Dancer Controller")
class DancerController {

    private final DancerService dancerService;

    @PatchMapping("/profile")
    @Operation(summary = "Update dancer profile")
    ResponseEntity<ResponseData> updateProfile(@RequestBody UserUpdateProfile request) {
        dancerService.dancerUpdateProfile(request);
        return ResponseEntity.ok(
                ResponseData.builder().code(null).message("Thành công").build());
    }

    @PatchMapping("/information")
    @Operation(summary = "Update dancer personal information")
    ResponseEntity<ResponseData> updatePersonalInformation(@RequestBody DancerUpdateRequest request) {
        dancerService.dancerUpdateInformation(request);
        return ResponseEntity.ok(
                ResponseData.builder().code(null).message("Thành công").build());
    }

    @PatchMapping("/apply-booking")
    @Operation(summary = "Dancer apply for booking")
    ResponseEntity<ResponseData> applyBookingForDancer(@RequestBody DancerSetStatusBookingRequest request) {
        dancerService.applyBookingForDancer(request);
        return ResponseEntity.ok(
                ResponseData.builder().code(null).message("Thành công").build());
    }

    @PatchMapping("/reject-booking")
    @Operation(summary = "Dancer apply for booking, nhớ viết đúng status name")
    ResponseEntity<ResponseData> rejectBookingForDancer(@RequestBody DancerSetStatusBookingRequest request) {
        dancerService.rejectBookingForDancer(request);
        return ResponseEntity.ok(
                ResponseData.builder().code(null).message("Thành công").build());
    }

    @PatchMapping("/start-work-booking")
    @Operation(summary = "Dancer apply for booking, nhớ viết đúng status name")
    ResponseEntity<ResponseData> startWorkBookingForDancer(@RequestBody DancerSetStatusBookingRequest request) {
        dancerService.startWorkForDancer(request);
        return ResponseEntity.ok(
                ResponseData.builder().code(null).message("Thành công").build());
    }

}
