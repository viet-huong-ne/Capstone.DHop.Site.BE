package capstone.dhop.site.controller;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.choreographer.ChoreographerUpdateRequest;
import capstone.dhop.site.dto.request.user.UserUpdateProfile;
import capstone.dhop.site.dto.response.choreographer.ChoreographerDetailResponse;
import capstone.dhop.site.dto.response.training.TrainingSessionResponse;
import capstone.dhop.site.service.interfaces.ChoreographyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/choreography")
@Tag(name = "Choreography Controller")
class ChoreographyController {
    private final ChoreographyService choreographyService;

    @GetMapping("/schedule")
    @Operation(summary = "lấy các booking của biên đạo trong khoảng thời gian")
    public ResponseEntity<List<TrainingSessionResponse>> getChoreographyBookingSchedule(
            @RequestParam @NotNull Long id,
            @RequestParam @NotNull @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startTime,
            @RequestParam @NotNull @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endTime) {
        List<TrainingSessionResponse> responses =
                choreographyService.getChoreographyBookingSchedule(id, startTime, endTime);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{choreographerId}")
    @Operation(summary = "Get choreographer profile by choreographerId")
    public ResponseEntity<ChoreographerDetailResponse> getChoreographerProfile(@PathVariable Long choreographerId) {
        return ResponseEntity.ok(choreographyService.getChoreography(choreographerId));
    }

    @PatchMapping("/profile")
    @Operation(summary = "Create or update choreographer profile")
    ResponseEntity<ResponseData> updateChoreographyProfile(@RequestBody UserUpdateProfile request) {
        choreographyService.choreographerUpdateProfile(request);
        return ResponseEntity.ok(
                ResponseData.builder().code(null).message("Thành công").build());
    }

    @PatchMapping("/information")
    ResponseEntity<ResponseData> updateChoreographyInformation(@RequestBody ChoreographerUpdateRequest request) {
        choreographyService.choreographerUpdateInformation(request);
        return ResponseEntity.ok(
                ResponseData.builder().code(null).message("Thành công").build());
    }
}
