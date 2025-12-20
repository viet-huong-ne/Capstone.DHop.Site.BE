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
    @Operation(
            summary = "Nhóm nhảy chấp nhận booking (DANCER)",
            description =
                    """
            **Roles:** DANCER (Nhóm nhảy - Owner của booking)
            
            Nhóm nhảy chấp nhận booking đang ở trạng thái PENDING.
            
            **Request Body:**
            Gửi `DancerSetStatusBookingRequest` với:
            - `bookingId`: ID của booking cần accept (bắt buộc)
            - `statusName`: Phải là "BOOKING_ACCEPTED" (bắt buộc)
            
            **Điều kiện:**
            - ✅ Chỉ owner (nhóm nhảy của booking) mới có quyền accept
            - ✅ Booking phải ở trạng thái `BOOKING_PENDING`
            - ✅ Hệ thống sẽ kiểm tra booking limit trước khi accept
            
            **Response:**
            Trả về `ResponseData` với message "Thành công".
            
            **Luồng sau khi accept:**
            1. ✅ Booking chuyển sang status = ACCEPTED
            2. ✅ Customer nhận notification "Booking đã được chấp nhận"
            3. ✅ Customer có thể thanh toán để activate booking
            4. ✅ Sau khi thanh toán → Booking ACTIVATE
            
            **Lưu ý:** Nếu vượt quá booking limit, sẽ báo lỗi và không thể accept.
            """)
    ResponseEntity<ResponseData> applyBookingForDancer(@RequestBody DancerSetStatusBookingRequest request) {
        dancerService.applyBookingForDancer(request);
        return ResponseEntity.ok(
                ResponseData.builder().code(null).message("Thành công").build());
    }

    @PatchMapping("/reject-booking")
    @Operation(
            summary = "Nhóm nhảy từ chối booking (DANCER)",
            description =
                    """
            **Roles:** DANCER (Nhóm nhảy - Owner của booking)
            
            Nhóm nhảy từ chối booking đang ở trạng thái PENDING.
            
            **Request Body:**
            Gửi `DancerSetStatusBookingRequest` với:
            - `bookingId`: ID của booking cần reject (bắt buộc)
            - `statusName`: Phải là "BOOKING_REJECTED" (bắt buộc)
            
            **Điều kiện:**
            - ✅ Chỉ owner (nhóm nhảy của booking) mới có quyền reject
            - ✅ Booking phải ở trạng thái `BOOKING_PENDING`
            
            **Response:**
            Trả về `ResponseData` với message "Thành công".
            
            **Luồng sau khi reject:**
            1. ✅ Booking chuyển sang status = REJECTED
            2. ✅ Customer nhận notification "Booking đã bị từ chối"
            3. ✅ Booking không thể được activate nữa
            
            **Lưu ý:** Sau khi reject, customer cần tạo booking mới nếu muốn đặt lại.
            """)
    ResponseEntity<ResponseData> rejectBookingForDancer(@RequestBody DancerSetStatusBookingRequest request) {
        dancerService.rejectBookingForDancer(request);
        return ResponseEntity.ok(
                ResponseData.builder().code(null).message("Thành công").build());
    }

    @PatchMapping("/start-work-booking")
    @Operation(
            summary = "Nhóm nhảy bắt đầu công việc (DANCER)",
            description =
                    """
            **Roles:** DANCER (Nhóm nhảy - Owner của booking)
            
            Nhóm nhảy xác nhận đã bắt đầu thực hiện công việc (show).
            
            **Request Body:**
            Gửi `DancerSetStatusBookingRequest` với:
            - `bookingId`: ID của booking (bắt buộc)
            - `statusName`: Phải là "BOOKING_WORK_STARTED" hoặc status tương ứng (bắt buộc)
            
            **Điều kiện:**
            - ✅ Chỉ owner (nhóm nhảy của booking) mới có quyền start work
            - ✅ Booking phải ở trạng thái `BOOKING_ACTIVATE` (đã thanh toán)
            
            **Response:**
            Trả về `ResponseData` với message "Thành công".
            
            **Luồng sau khi start work:**
            1. ✅ Booking chuyển sang status = WORK_STARTED (hoặc tương ứng)
            2. ✅ Customer có thể được thông báo "Nhóm nhảy đã bắt đầu"
            
            **Mục đích:** Track tiến độ thực hiện công việc.
            """)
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
    @Operation(
            summary = "Nhóm nhảy hoàn thành công việc (DANCER)",
            description =
                    """
            **Roles:** DANCER (Nhóm nhảy - Owner của booking)
            
            Nhóm nhảy xác nhận đã hoàn thành công việc (show đã diễn ra xong).
            
            **Request Body:**
            Gửi `DancerCompleteWorkRequest` với:
            - `bookingId`: ID của booking đã hoàn thành (bắt buộc)
            - Các thông tin khác (nếu có)
            
            **Điều kiện:**
            - ✅ Chỉ owner (nhóm nhảy của booking) mới có quyền complete
            - ✅ Booking phải ở trạng thái `BOOKING_ACTIVATE` hoặc `BOOKING_WORK_STARTED`
            
            **Response:**
            Trả về `DancerCompleteWorkResponse` với:
            - Booking đã được cập nhật status = `BOOKING_COMPLETED` (hoặc tương ứng)
            - Thông tin booking đã hoàn thành
            
            **Luồng sau khi complete:**
            1. ✅ Booking chuyển sang status = COMPLETED
            2. ✅ Customer nhận notification "Công việc đã hoàn thành"
            3. ✅ Customer có thể xác nhận và đánh giá qua POST /booking/confirm-completion
            4. ✅ Nhóm nhảy có thể nhận payout (nếu có logic payout)
            
            **Mục đích:** Đánh dấu công việc đã hoàn thành, chờ customer xác nhận và đánh giá.
            """)
    ResponseEntity<ResponseData> completeWork(@RequestBody DancerCompleteWorkRequest request) {
        DancerCompleteWorkResponse response = dancerService.completeWork(request);
        return ResponseEntity.ok(ResponseData.builder()
                .code(null)
                .message("Thành công")
                .result(response)
                .build());
    }

    @PutMapping("/bookings/{bookingId}/assign-members")
    @Operation(
            summary = "Phân công thành viên cho booking (DANCER)",
            description =
                    """
            **Roles:** DANCER (Nhóm nhảy - Owner của booking)
            
            Nhóm nhảy phân công các thành viên (crew members) cho booking cụ thể.
            
            **Path Parameters:**
            - `bookingId`: ID của booking cần phân công (bắt buộc)
            
            **Request Body:**
            Gửi `AssignMembersRequest` với:
            - `crewIds`: Danh sách ID các thành viên muốn phân công (bắt buộc)
            
            **Điều kiện:**
            - ✅ Chỉ owner (nhóm nhảy của booking) mới có quyền phân công
            - ✅ Booking phải ở trạng thái `BOOKING_ACTIVATE` (đã thanh toán)
            - ✅ Các crew members phải thuộc về nhóm nhảy này
            - ✅ Số lượng members phải khớp với `numberOfPeople` của booking
            
            **Response:**
            Trả về `DancerSetStatusBookingResponse` với:
            - Booking đã được cập nhật danh sách thành viên
            - Thông tin các thành viên đã được phân công
            
            **Mục đích:** 
            - Xác định ai sẽ tham gia show
            - Quản lý lịch trình của từng thành viên
            - Tính toán phân chia công việc
            
            **Lưu ý:** Có thể cập nhật lại danh sách thành viên nếu cần (trước khi show diễn ra).
            """)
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
    @Operation(
            summary = "Lấy danh sách booking DANCER của nhóm nhảy",
            description =
                    """
            **Roles:** DANCER (Nhóm nhảy)
            
            Nhóm nhảy xem danh sách tất cả các booking DANCER của mình với phân trang và filter.
            
            **Query Parameters:**
            - `status`: Filter theo trạng thái booking (optional)
              - `BOOKING_PENDING`: Booking đang chờ accept/reject
              - `BOOKING_ACCEPTED`: Đã accept, chờ customer thanh toán
              - `BOOKING_ACTIVATE`: Đã thanh toán, đang thực hiện
              - `BOOKING_COMPLETED`: Đã hoàn thành
              - `BOOKING_CANCELLED`: Đã bị hủy
            - `pageNo`: Số trang (mặc định: 1)
            - `pageSize`: Số items mỗi trang (mặc định: 10)
            - `sortBy`: Sort field và direction (ví dụ: "createdAt,DESC", "performanceDate,ASC")
            
            **Response:**
            Trả về `DancerBookingPageResponse` với:
            - Danh sách booking DANCER của nhóm nhảy hiện tại
            - Thông tin pagination (pageNo, pageSize, totalPage, totalElements)
            - Mỗi booking bao gồm: thông tin customer, ngày giờ diễn (performanceDate, startTime, endTime), giá, trạng thái, etc.
            
            **Mục đích:** Giúp nhóm nhảy quản lý tất cả booking, filter theo trạng thái, và xem lịch trình.
            """)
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
    @Operation(
            summary = "Lấy chi tiết booking DANCER theo ID",
            description =
                    """
            **Roles:** DANCER (Nhóm nhảy - Owner của booking)
            
            Nhóm nhảy xem thông tin chi tiết đầy đủ của một booking DANCER.
            
            **Path Parameters:**
            - `bookingId`: ID của booking cần xem (bắt buộc)
            
            **Quyền truy cập:**
            - ✅ Chỉ owner (nhóm nhảy của booking) mới có quyền xem
            - ❌ Không thể xem booking của nhóm nhảy khác
            
            **Response:**
            Trả về `DancerBookingResponse` với đầy đủ thông tin:
            - **Thông tin cơ bản:** ID, address, detail
            - **Thời gian:** bookingDate (ngày đặt), performanceDate (ngày diễn), startTime, endTime
            - **Giá:** price
            - **Trạng thái:** bookingStatus, statusCode, statusName
            - **Thông tin customer:** customer info
            - **Thành viên:** crewDanceGroups (danh sách members đã phân công)
            - **Dịch vụ:** bookingExtraServices
            - **Flags:** canAcceptNewBooking, canAcceptBooking (dựa trên booking limit)
            
            **Mục đích:** Xem chi tiết booking để quản lý, theo dõi tiến độ, hoặc xác nhận thông tin.
            """)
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
