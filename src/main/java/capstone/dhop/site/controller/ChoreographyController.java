package capstone.dhop.site.controller;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.choreographer.ChoreographerUpdateRequest;
import capstone.dhop.site.dto.request.user.UserUpdateProfile;
import capstone.dhop.site.dto.response.choreographer.ChoreographerDetailResponse;
import capstone.dhop.site.dto.response.choreographer.ChoreographerFeedbackPageResponse;
import capstone.dhop.site.dto.response.training.TrainingSessionResponse;
import capstone.dhop.site.service.interfaces.ChoreographyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.springframework.data.domain.PageRequest.of;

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

    @GetMapping("/{choreographerId}/feedbacks")
    @Operation(summary = "Get choreographer feedbacks with pagination by choreographerId")
    public ResponseEntity<ChoreographerFeedbackPageResponse> getChoreographerById(
            @PathVariable Long choreographerId,
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String sortBy) {
        Pageable pageable = createPageable(pageNo, pageSize, sortBy);
        ChoreographerFeedbackPageResponse response =
                choreographyService.getChoreographerById(choreographerId, pageable);
        return ResponseEntity.ok(response);
    }

    private Pageable createPageable(int pageNo, int pageSize, String sortBy) {
        int pageIndex = Math.max(0, pageNo - 1);
        Sort sort = Sort.unsorted();

        if (sortBy != null && !sortBy.isEmpty()) {
            Pattern pattern = Pattern.compile("^([a-zA-Z0-9_.]+)(,)?(ASC|DESC)?$");
            Matcher matcher = pattern.matcher(sortBy);

            if (matcher.find()) {
                String direction = matcher.group(3);
                if ("ASC".equalsIgnoreCase(direction)) {
                    sort = Sort.by(
                            Sort.Direction.ASC, matcher.group(1));
                } else if ("DESC".equalsIgnoreCase(direction)) {
                    sort = Sort.by(
                            Sort.Direction.DESC, matcher.group(1));
                }
            }
        }

        return of(pageIndex, pageSize, sort);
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

    @PostMapping("/resubmit")
    ResponseEntity<ResponseData> resubmitApplication() {
        return ResponseEntity.ok(choreographyService.resubmitChoreographerApplication());
    }
}
