package capstone.dhop.site.controller;

import static org.springframework.data.domain.PageRequest.of;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.dancer.*;
import capstone.dhop.site.dto.request.user.UserUpdateProfile;
import capstone.dhop.site.dto.response.booking.DancerBookingPageResponse;
import capstone.dhop.site.dto.response.booking.DancerBookingResponse;
import capstone.dhop.site.dto.response.dancer.*;
import capstone.dhop.site.model.Booking;
import capstone.dhop.site.model.User;
import capstone.dhop.site.service.interfaces.BookingLimitService;
import capstone.dhop.site.service.interfaces.BookingService;
import capstone.dhop.site.service.interfaces.DancerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/dancers")
@Tag(name = "Dancer Controller")
class DancerController {

    private final DancerService dancerService;
    private final BookingService bookingService;
    private final BookingLimitService bookingLimitService;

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

    // Crew CRUD
    @PostMapping("/crew-members")
    @Operation(summary = "Tạo crew member mới")
    ResponseEntity<ResponseData> createCrewMember(@RequestBody CrewMemberCreateRequest request) {
        dancerService.createCrewMember(request);
        return ResponseEntity.status(201)
                .body(ResponseData.builder()
                        .code(null)
                        .message("Tạo thành viên thành công")
                        .build());
    }

    @GetMapping("/crew-members")
    @Operation(summary = "Lấy danh sách tất cả crew members của dancer với pagination và filter status")
    ResponseEntity<?> getAllCrewMembers(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Integer pageNo,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) String sortBy) {
        
        // Nếu có pagination params thì trả về paginated response
        if (pageNo != null || pageSize != null) {
            int page = pageNo != null ? pageNo : 1;
            int size = pageSize != null ? pageSize : 10;
            Pageable pageable = createPageable(page, size, sortBy);
            CrewDanceGroupPageResponse response = dancerService.getAllCrewMembers(status, pageable);
            return ResponseEntity.ok(response);
        }
        
        // Nếu không có pagination params thì trả về list như cũ (backward compatible)
        List<CrewDanceGroupResponse> responses = dancerService.getAllCrewMembers();
        return ResponseEntity.ok(ResponseData.builder()
                .code(null)
                .message("Thành công")
                .result(responses)
                .build());
    }

    @GetMapping("/crew-members/{crewId}")
    @Operation(summary = "Lấy thông tin crew member theo ID")
    ResponseEntity<ResponseData> getCrewMemberById(@PathVariable Long crewId) {
        CrewDanceGroupResponse response = dancerService.getCrewMemberById(crewId);
        return ResponseEntity.ok(ResponseData.builder()
                .code(null)
                .message("Thành công")
                .result(response)
                .build());
    }

    @PutMapping("/crew-members")
    @Operation(summary = "Cập nhật thông tin crew member")
    ResponseEntity<ResponseData> updateCrewMember(@RequestBody CrewMemberUpdateRequest request) {
        CrewDanceGroupResponse response = dancerService.updateCrewMember(request);
        return ResponseEntity.ok(ResponseData.builder()
                .code(null)
                .message("Cập nhật thành công")
                .result(response)
                .build());
    }

    @DeleteMapping("/crew-members")
    @Operation(summary = "Xóa crew member")
    ResponseEntity<ResponseData> deleteCrewMember(@RequestBody CrewMemberDeleteRequest request) {
        dancerService.deleteCrewMember(request);
        return ResponseEntity.ok(
                ResponseData.builder().code(null).message("Xóa thành công").build());
    }

    @GetMapping("/schedule")
    @Operation(summary = "Lấy lịch diễn của dancer trong khoảng thời gian")
    ResponseEntity<ResponseData> getDancerSchedule(
            @RequestParam Long dancerId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endTime) {
        List<DancerScheduleResponse> responses = dancerService.getDancerSchedule(dancerId, startTime, endTime);
        return ResponseEntity.ok(ResponseData.builder()
                .code(null)
                .message("Thành công")
                .result(responses)
                .build());
    }

    @PostMapping("/complete-work")
    @Operation(summary = "Dancer hoàn thành công việc")
    ResponseEntity<ResponseData> completeWork(@RequestBody DancerCompleteWorkRequest request) {
        DancerCompleteWorkResponse response = dancerService.completeWork(request);
        return ResponseEntity.ok(ResponseData.builder()
                .code(null)
                .message("Thành công")
                .result(response)
                .build());
    }

    @PutMapping("/bookings/{bookingId}/assign-members")
    @Operation(summary = "Phân công member cho booking (chỉ khi booking status = ACTIVATE)")
    ResponseEntity<ResponseData> assignMembersToBooking(
            @PathVariable Long bookingId, @RequestBody AssignMembersRequest request) {
        AssignMembersRequest requestWithBookingId = AssignMembersRequest.builder()
                .bookingId(bookingId)
                .crewIds(request.getCrewIds())
                .build();
        DancerSetStatusBookingResponse response = dancerService.assignMembersToBooking(requestWithBookingId);
        return ResponseEntity.ok(ResponseData.builder()
                .code(null)
                .message("Phân công member thành công")
                .result(response)
                .build());
    }

    @GetMapping("/bookings")
    @Operation(summary = "Lấy tất cả booking của dancer hiện tại với pagination")
    ResponseEntity<DancerBookingPageResponse> getAllBookingsOfDancer(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String sortBy) {
        Pageable pageable = createPageable(pageNo, pageSize, sortBy);
        DancerBookingPageResponse response = bookingService.getDancerBooking(status, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/bookings/{bookingId}")
    @Operation(summary = "Lấy chi tiết booking của dancer theo bookingId")
    ResponseEntity<ResponseData> getBookingDancerByBookingId(@PathVariable Long bookingId) {
        Booking booking = bookingService.getBookingById(bookingId);
        DancerBookingResponse response = DancerBookingResponse.fromBooking(booking);

        User providerUser = null;
        if (booking.getDancer() != null && booking.getDancer().getUser() != null) {
            providerUser = booking.getDancer().getUser();
        }
        if (providerUser != null) {
            boolean canAccept = bookingLimitService.canAcceptNewBooking(providerUser);
            response.setCanAcceptNewBooking(canAccept);
            response.setCanAcceptBooking(canAccept);
        }

        return ResponseEntity.ok(ResponseData.builder()
                .code(null)
                .message("Thành công")
                .result(response)
                .build());
    }

    @GetMapping("/{dancerId}")
    @Operation(summary = "Lấy thông tin chi tiết dancer theo ID")
    ResponseEntity<ResponseData> getDancerById(@PathVariable Long dancerId) {
        DancerDetailResponse response = dancerService.getDancerById(dancerId);
        return ResponseEntity.ok(ResponseData.builder()
                .code(null)
                .message("Thành công")
                .result(response)
                .build());
    }

    @GetMapping("/{dancerId}/feedbacks")
    @Operation(summary = "Get dancer feedbacks with pagination by dancerId")
    public ResponseEntity<DancerFeedbackPageResponse> getDancerFeedbacks(
            @PathVariable Long dancerId,
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String sortBy) {
        Pageable pageable = createPageable(pageNo, pageSize, sortBy);
        DancerFeedbackPageResponse response = dancerService.getDancerById(dancerId, pageable);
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
                    sort = Sort.by(Sort.Direction.ASC, matcher.group(1));
                } else if ("DESC".equalsIgnoreCase(direction)) {
                    sort = Sort.by(Sort.Direction.DESC, matcher.group(1));
                }
            }
        }

        return of(pageIndex, pageSize, sort);
    }

    @PostMapping("/resubmit")
    ResponseEntity<ResponseData> resubmitApplication() {
        return ResponseEntity.ok(dancerService.resubmitDancerApplication());
    }
}
