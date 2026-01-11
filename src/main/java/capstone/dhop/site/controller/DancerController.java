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
import capstone.dhop.site.service.interfaces.CrewAvailabilityService;
import capstone.dhop.site.service.interfaces.DancerService;
import capstone.dhop.site.util.DateTimeUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/dancers")
@Tag(name = "Dancer Controller")
class DancerController {

    private final DancerService dancerService;
    private final BookingService bookingService;
    private final BookingLimitService bookingLimitService;
    private final CrewAvailabilityService crewAvailabilityService;

    @PatchMapping("/profile")
    @Operation(
            summary = "Cập nhật profile nhóm nhảy (DANCER)",
            description =
                    """
            **Roles:** DANCER (Nhóm nhảy)

            Nhóm nhảy cập nhật thông tin profile công khai (bio, performances, achievements, experiences).

            **Request Body:**
            Gửi `UserUpdateProfile` với:
            - `bio`: Tiểu sử/giới thiệu về nhóm nhảy (optional)
            - `performances`: Thông tin các buổi biểu diễn (optional)
            - `achievements`: Danh sách thành tích (optional)
            - `experiences`: Danh sách kinh nghiệm (optional)

            **Response:**
            Trả về `ResponseData` với message "Thành công".

            **Mục đích:** Cập nhật thông tin profile để hiển thị cho khách hàng xem khi tìm kiếm.
            """)
    ResponseEntity<ResponseData> updateProfile(@RequestBody UserUpdateProfile request) {
        dancerService.dancerUpdateProfile(request);
        return ResponseEntity.ok(
                ResponseData.builder().code(null).message("Thành công").build());
    }

    @PatchMapping("/information")
    @Operation(
            summary = "Cập nhật thông tin cá nhân nhóm nhảy (DANCER)",
            description =
                    """
            **Roles:** DANCER (Nhóm nhảy)

            Nhóm nhảy cập nhật thông tin cá nhân và dịch vụ (tên, giá, kinh nghiệm, ngân hàng, etc.).

            **Request Body:**
            Gửi `DancerUpdateRequest` với:
            - `danceGroupName`: Tên nhóm nhảy (optional)
            - `name`: Tên người đại diện (optional)
            - `avatar`: Link ảnh đại diện (optional)
            - `phone`: Số điện thoại (optional)
            - `price`: Giá dịch vụ (VND) (optional)
            - `yearExperience`: Số năm kinh nghiệm (optional)
            - `bankAccount`: Số tài khoản ngân hàng (optional)
            - `teamSize`: Số lượng thành viên (optional)
            - `danceType`: Danh sách ID thể loại nhảy (optional)
            - `area`: Danh sách ID khu vực phục vụ (optional)

            **Response:**
            Trả về `ResponseData` với message "Thành công".

            **Mục đích:** Cập nhật thông tin dịch vụ và liên hệ để khách hàng có thể tìm và đặt booking.
            """)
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
    @Operation(
            summary = "Tạo thành viên mới cho nhóm nhảy (DANCER)",
            description =
                    """
            **Roles:** DANCER (Nhóm nhảy)

            Nhóm nhảy thêm thành viên mới vào danh sách crew members.

            **Request Body:**
            Gửi `CrewMemberCreateRequest` với:
            - `dancerName`: Tên thành viên (bắt buộc)
            - `sex`: Giới tính - true = Nam, false = Nữ (bắt buộc)
            - `description`: Mô tả chi tiết về thành viên (optional)

            **Response:**
            Trả về `ResponseData` với message "Tạo thành viên thành công" (status 201).

            **Mục đích:**
            - Quản lý danh sách thành viên trong nhóm
            - Phân công thành viên cho các booking
            - Hiển thị thông tin thành viên cho khách hàng

            **Validation:**
            - ✅ Số lượng crew members không được vượt quá `teamSize` của dancer
            - ✅ Phải có subscription để tạo crew member (giới hạn dựa trên subscription tier)

            **Response Fields:**
            - Thành viên mới sẽ có:
              - `activationStatus`: "DANCE_CREW_ACTIVATED" (đã kích hoạt)
              - `workStatus`: "DANCE_CREW_AVAILABLE" (đang rảnh, 0 booking)
              - `activeBookingCount`: 0
              - `canAcceptNewBooking`: true
            """)
    ResponseEntity<ResponseData> createCrewMember(@RequestBody CrewMemberCreateRequest request) {
        dancerService.createCrewMember(request);
        return ResponseEntity.status(201)
                .body(ResponseData.builder()
                        .code(null)
                        .message("Tạo thành viên thành công")
                        .build());
    }

    @GetMapping("/crew-members")
    @Operation(
            summary = "Lấy danh sách thành viên nhóm nhảy (DANCER)",
            description =
                    """
            **Roles:** DANCER (Nhóm nhảy)

            Nhóm nhảy xem danh sách tất cả thành viên của mình với pagination và filter.

            **Query Parameters:**
            - `status`: Filter theo trạng thái (optional)
              - `DANCE_CREW_ACTIVE`: Thành viên đang hoạt động (< 3 booking)
              - `DANCE_CREW_INACTIVE`: Thành viên không hoạt động (set thủ công)
              - `DANCE_CREW_WORK`: Thành viên đang làm việc (>= 3 booking)
            - `pageNo`: Số trang (optional, mặc định: 1 nếu có pagination)
            - `pageSize`: Số items mỗi trang (optional, mặc định: 10 nếu có pagination)
            - `sortBy`: Sort field và direction (optional, ví dụ: "createdAt,DESC")

            **Response:**
            - **Nếu có pagination params:** Trả về `CrewDanceGroupPageResponse` với pagination
            - **Nếu không có pagination params:** Trả về `ResponseData` với danh sách `CrewDanceGroupResponse` (backward compatible)

            **Response Fields cho mỗi thành viên:**
            - **Activation Status (Field 1):**
              - `activationStatus`: "DANCE_CREW_ACTIVATED" hoặc "DANCE_CREW_DEACTIVATED"
              - `activationStatusDisplay`: "Đã kích hoạt" hoặc "Chưa kích hoạt"
              - `isActivated`: true/false
            - **Work Status (Field 2):**
              - `workStatus`: "DANCE_CREW_AVAILABLE", "DANCE_CREW_BUSY", hoặc "DANCE_CREW_FULL"
              - `workStatusDisplay`: "Đang rảnh", "Đang bận", hoặc "Đầy tải"
            - **Booking Info:**
              - `activeBookingCount`: Số booking đang active (0-3)
              - `canAcceptNewBooking`: Có thể nhận thêm booking không (= isActivated && workStatus != FULL)
              - `maxActiveBookings`: Giới hạn tối đa (mặc định 3)
            - **Legacy Fields (backward compatibility):**
              - `dancerStatus`: Mô tả status cũ
              - `statusEnumName`: Status name cũ

            **Logic Status:**
            - **Activation Status:** Chỉ thay đổi khi user toggle (không tự động)
              - `ACTIVATED`: Đã kích hoạt → có thể tham gia booking
              - `DEACTIVATED`: Chưa kích hoạt → không tham gia booking
            - **Work Status:** Tự động cập nhật dựa trên số booking active
              - 0 booking → `AVAILABLE` (Đang rảnh)
              - 1-2 booking → `BUSY` (Đang bận)
              - >= 3 booking → `FULL` (Đầy tải)
            - **canAcceptNewBooking = isActivated && workStatus != FULL**

            **Mục đích:** Quản lý danh sách thành viên, xem thông tin, trạng thái và số booking của từng thành viên.
            """)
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
    @Operation(
            summary = "Lấy thông tin chi tiết thành viên theo ID (DANCER)",
            description =
                    """
            **Roles:** DANCER (Nhóm nhảy - Owner của crew member)

            Nhóm nhảy xem thông tin chi tiết của một thành viên cụ thể.

            **Path Parameters:**
            - `crewId`: ID của thành viên cần xem (bắt buộc)

            **Quyền truy cập:**
            - ✅ Chỉ owner (nhóm nhảy của thành viên) mới có quyền xem
            - ❌ Không thể xem thành viên của nhóm nhảy khác

            **Response:**
            Trả về `CrewDanceGroupResponse` với:
            - `crewId`: ID thành viên
            - `dancerName`: Tên thành viên
            - `sex`: Giới tính
            - `description`: Mô tả
            - **Activation Status:**
              - `activationStatus`: "DANCE_CREW_ACTIVATED" hoặc "DANCE_CREW_DEACTIVATED"
              - `activationStatusDisplay`: "Đã kích hoạt" hoặc "Chưa kích hoạt"
              - `isActivated`: true/false
            - **Work Status:**
              - `workStatus`: "DANCE_CREW_AVAILABLE", "DANCE_CREW_BUSY", hoặc "DANCE_CREW_FULL"
              - `workStatusDisplay`: "Đang rảnh", "Đang bận", hoặc "Đầy tải"
            - **Booking Info:**
              - `activeBookingCount`: Số booking đang active (0-3)
              - `canAcceptNewBooking`: Có thể nhận thêm booking không
              - `maxActiveBookings`: Giới hạn tối đa (3)

            **Mục đích:** Xem chi tiết thông tin thành viên để quản lý hoặc cập nhật, bao gồm số booking đang active.
            """)
    ResponseEntity<ResponseData> getCrewMemberById(@PathVariable Long crewId) {
        CrewDanceGroupResponse response = dancerService.getCrewMemberById(crewId);
        return ResponseEntity.ok(ResponseData.builder()
                .code(null)
                .message("Thành công")
                .result(response)
                .build());
    }

    @PutMapping("/crew-members")
    @Operation(
            summary = "Cập nhật thông tin thành viên (DANCER)",
            description =
                    """
            **Roles:** DANCER (Nhóm nhảy - Owner của crew member)

            Nhóm nhảy cập nhật thông tin của một thành viên.

            **Request Body:**
            Gửi `CrewMemberUpdateRequest` với:
            - `crewId`: ID của thành viên cần cập nhật (bắt buộc)
            - `dancerName`: Tên thành viên (optional)
            - `sex`: Giới tính - true = Nam, false = Nữ (optional)
            - `description`: Mô tả chi tiết (optional)
            - `status`: Trạng thái legacy (optional, backward compatibility)
              - `DANCE_CREW_ACTIVE`: Đang hoạt động → chuyển sang ACTIVATED
              - `DANCE_CREW_INACTIVE`: Không hoạt động → chuyển sang DEACTIVATED
              - `DANCE_CREW_WORK`: Đang làm việc → chuyển sang ACTIVATED

            **Validation:**
            - ❌ Không thể deactivate (INACTIVE) khi work status = FULL hoặc có active bookings
            - ✅ Có thể cập nhật thông tin cơ bản (name, description, sex) **ngay cả khi đang có booking active**
            - ✅ Work status tự động cập nhật dựa trên số booking active sau khi update

            **Lưu ý:**
            - Update thông tin cơ bản (tên, mô tả, giới tính) không bị chặn khi crew đang tham gia booking
            - Chỉ hành động **deactivate** (tắt kích hoạt) bị chặn khi có booking active

            **Quyền truy cập:**
            - ✅ Chỉ owner (nhóm nhảy của thành viên) mới có quyền cập nhật

            **Response:**
            Trả về `CrewDanceGroupResponse` với:
            - Thông tin thành viên đã được cập nhật
            - **Activation Status:** `activationStatus`, `activationStatusDisplay`, `isActivated`
            - **Work Status:** `workStatus`, `workStatusDisplay` (tự động cập nhật)
            - **Booking Info:** `activeBookingCount`, `canAcceptNewBooking`, `maxActiveBookings`

            **Mục đích:** Cập nhật thông tin hoặc thay đổi trạng thái thành viên.
            """)
    ResponseEntity<ResponseData> updateCrewMember(@RequestBody CrewMemberUpdateRequest request) {
        CrewDanceGroupResponse response = dancerService.updateCrewMember(request);
        return ResponseEntity.ok(ResponseData.builder()
                .code(null)
                .message("Cập nhật thành công")
                .result(response)
                .build());
    }

    @DeleteMapping("/crew-members")
    @Operation(
            summary = "Xóa thành viên khỏi nhóm nhảy (DANCER)",
            description =
                    """
            **Roles:** DANCER (Nhóm nhảy - Owner của crew member)

            Nhóm nhảy xóa một thành viên khỏi danh sách.

            **Request Body:**
            Gửi `CrewMemberDeleteRequest` với:
            - `crewId`: ID của thành viên cần xóa (bắt buộc)

            **Quyền truy cập:**
            - ✅ Chỉ owner (nhóm nhảy của thành viên) mới có quyền xóa

            **Response:**
            Trả về `ResponseData` với message "Xóa thành công".

            **Lưu ý:**
            - Thành viên sẽ bị xóa khỏi danh sách
            - Nếu thành viên đang được phân công cho booking, cần kiểm tra trước khi xóa
            - Hành động này không thể hoàn tác
            """)
    ResponseEntity<ResponseData> deleteCrewMember(@RequestBody CrewMemberDeleteRequest request) {
        dancerService.deleteCrewMember(request);
        return ResponseEntity.ok(
                ResponseData.builder().code(null).message("Xóa thành công").build());
    }

    @PatchMapping("/crew-members/{crewId}/toggle-activation")
    @Operation(
            summary = "Toggle kích hoạt/tắt kích hoạt thành viên (DANCER)",
            description =
                    """
            **Roles:** DANCER (Nhóm nhảy - Owner của crew member)

            Toggle activation status của thành viên:
            - ACTIVATED → DEACTIVATED: Tắt kích hoạt (không tham gia booking)
            - DEACTIVATED → ACTIVATED: Kích hoạt (tham gia booking, work status tự động cập nhật)

            **Path Parameters:**
            - `crewId`: ID của thành viên cần toggle (bắt buộc)

            **Validation:**
            - ❌ Không thể deactivate khi work status = FULL
            - ❌ Không thể deactivate khi có active bookings (> 0)
            - ✅ Có thể activate bất cứ lúc nào (work status sẽ tự động cập nhật)

            **Response:**
            Trả về `CrewDanceGroupResponse` với:
            - `activationStatus`: "DANCE_CREW_ACTIVATED" hoặc "DANCE_CREW_DEACTIVATED"
            - `activationStatusDisplay`: "Đã kích hoạt" hoặc "Chưa kích hoạt"
            - `isActivated`: true/false
            - `workStatus`: "DANCE_CREW_AVAILABLE", "DANCE_CREW_BUSY", hoặc "DANCE_CREW_FULL"
            - `workStatusDisplay`: "Đang rảnh", "Đang bận", hoặc "Đầy tải"
            - `activeBookingCount`: Số booking đang active (0-3)
            - `canAcceptNewBooking`: Có thể nhận thêm booking không

            **Mục đích:**
            - Tắt kích hoạt khi thành viên tạm nghỉ (chỉ khi không có active bookings)
            - Kích hoạt lại khi thành viên quay lại (work status tự động cập nhật)
            """)
    ResponseEntity<ResponseData> toggleCrewActivation(@PathVariable Long crewId) {
        CrewDanceGroupResponse response = dancerService.toggleCrewActivation(crewId);
        return ResponseEntity.ok(ResponseData.builder()
                .code(null)
                .message("Cập nhật trạng thái kích hoạt thành công")
                .result(response)
                .build());
    }

    @GetMapping("/crew-members/{crewId}/schedule")
    @Operation(
            summary = "Xem lịch trình của một thành viên (DANCER)",
            description =
                    """
            **Roles:** DANCER (Nhóm nhảy - Owner của crew member)

            Xem lịch trình chi tiết của một thành viên trong khoảng thời gian cụ thể.

            **Path Parameters:**
            - `crewId`: ID của thành viên cần xem lịch (bắt buộc)

            **Query Parameters:**
            - `startTime`: Thời gian bắt đầu (format: yyyy-MM-dd HH:mm:ss, bắt buộc)
            - `endTime`: Thời gian kết thúc (format: yyyy-MM-dd HH:mm:ss, bắt buộc)

            **Response:**
            Trả về `CrewScheduleResponse` với:
            - **Thông tin crew:**
              - `crewId`, `crewName`
              - `activationStatus`: "DANCE_CREW_ACTIVATED" hoặc "DANCE_CREW_DEACTIVATED"
              - `activationStatusDisplay`: "Đã kích hoạt" hoặc "Chưa kích hoạt"
              - `isActivated`: true/false
              - `workStatus`: "DANCE_CREW_AVAILABLE", "DANCE_CREW_BUSY", hoặc "DANCE_CREW_FULL"
              - `workStatusDisplay`: "Đang rảnh", "Đang bận", hoặc "Đầy tải"
            - **Thông tin booking:**
              - `activeBookingCount`: Số booking đang active (0-3)
              - `maxActiveBookings`: Giới hạn tối đa (3)
              - `canAcceptNewBooking`: Có thể nhận thêm booking không
            - **Lịch trình:**
              - `startTime`, `endTime`: Khoảng thời gian query
              - `bookings`: Danh sách booking trong khoảng thời gian (bookingId, startTime, endTime, address, status, customerName, etc.)
            - **Availability:**
              - `hasScheduleConflict`: Có trùng lịch trong khoảng thời gian query không
              - `availabilityMessage`: Message về availability

            **Mục đích:**
            - Xem lịch trình của thành viên để quản lý
            - Kiểm tra availability trước khi assign vào booking mới
            - Xem các booking đang active của thành viên
            """)
    ResponseEntity<ResponseData> getCrewSchedule(
            @PathVariable Long crewId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {

        Instant startInstant = startTime.atZone(DateTimeUtils.VN_ZONE).toInstant();
        Instant endInstant = endTime.atZone(DateTimeUtils.VN_ZONE).toInstant();

        CrewScheduleResponse response = dancerService.getCrewSchedule(crewId, startInstant, endInstant);
        return ResponseEntity.ok(ResponseData.builder()
                .code(null)
                .message("Thành công")
                .result(response)
                .build());
    }

    @PutMapping("/bookings/{bookingId}/replace-crew")
    @Operation(
            summary = "Thay thế thành viên trong booking (DANCER)",
            description =
                    """
            **Roles:** DANCER (Nhóm nhảy - Owner của booking)

            Thay thế một hoặc nhiều thành viên trong booking bằng các thành viên khác.

            **Path Parameters:**
            - `bookingId`: ID của booking cần thay thế crew (bắt buộc)

            **Request Body:**
            Gửi `ReplaceCrewRequest` với:
            - `oldCrewIds`: Danh sách ID các thành viên cần thay thế (bắt buộc)
            - `newCrewIds`: Danh sách ID các thành viên mới để thay thế (bắt buộc)
            - `reason`: Lý do thay thế (optional)

            **Lưu ý:** `bookingId` được truyền qua path parameter, không cần trong request body.

            **Điều kiện:**
            - ✅ Chỉ owner (nhóm nhảy của booking) mới có quyền thay thế
            - ✅ Booking phải ở trạng thái `BOOKING_ACTIVATE` (đã thanh toán)
            - ✅ Số lượng `oldCrewIds` và `newCrewIds` phải bằng nhau
            - ✅ Tất cả `oldCrewIds` phải có trong booking hiện tại
            - ✅ Tất cả `newCrewIds` phải thuộc về nhóm nhảy này
            - ✅ Tất cả `newCrewIds` phải:
              - Đã được kích hoạt (`activationStatus = ACTIVATED`)
              - Chưa đầy tải (`workStatus != FULL`)
              - Chưa vượt quá 3 booking active
              - Không có lịch trùng (exclude booking hiện tại)

            **Response:**
            Trả về `DancerSetStatusBookingResponse` với booking đã được cập nhật danh sách thành viên.

            **Luồng sau khi thay thế:**
            1. ✅ Xóa assignments của các crew cũ (status = CANCELLED)
            2. ✅ Flush để đảm bảo changes được persist
            3. ✅ Validate conflict và availability cho crew mới (exclude booking hiện tại)
            4. ✅ Tạo assignments mới cho các crew mới
            5. ✅ Flush để đảm bảo assignments mới được persist
            6. ✅ Cập nhật work status của cả crew cũ và crew mới (dựa trên số booking active thực tế)
            7. ✅ Log lý do thay thế (nếu có)

            **Mục đích:**
            - Thay thế thành viên khi có thay đổi (bận, ốm, etc.)
            - Đảm bảo booking vẫn có đủ số lượng thành viên
            - Quản lý linh hoạt danh sách thành viên

            **Lưu ý:**
            - Chỉ có thể thay thế khi booking đã activate, không thể thay thế khi booking đã completed hoặc cancelled
            - Work status sẽ tự động cập nhật sau khi thay thế
            - Có thể thay thế một phần (ví dụ: thay 1 trong 3 thành viên)
            - Booking hiện tại sẽ được exclude khi check conflict để tránh false positive
            """)
    ResponseEntity<ResponseData> replaceCrewInBooking(
            @PathVariable Long bookingId, @RequestBody ReplaceCrewRequest request) {
        DancerSetStatusBookingResponse response = dancerService.replaceCrewInBooking(bookingId, request);
        return ResponseEntity.ok(ResponseData.builder()
                .code(null)
                .message("Thay thế thành viên thành công")
                .result(response)
                .build());
    }

    @GetMapping("/bookings/{bookingId}/crew-replacement-options")
    @PreAuthorize("hasRole('DANCER')")
    @Operation(
            summary = "Lấy danh sách crew có thể thay thế cho các crew hiện tại trong booking (DANCER)",
            description =
                    """
            **Roles:** DANCER (Nhóm nhảy - Owner của booking)

            Lấy danh sách các crew members có thể thay thế cho từng crew hiện tại đang được assign vào booking.

            **Path Parameters:**
            - `bookingId`: ID của booking (bắt buộc)

            **Điều kiện:**
            - ✅ Chỉ owner (nhóm nhảy của booking) mới có quyền xem
            - ✅ Booking phải ở trạng thái `BOOKING_ACTIVATE`

            **Response:**
            Trả về `CrewReplacementOptionsResponse` với:
            - `bookingId`: ID của booking
            - `bookingStatus`: Trạng thái booking hiện tại
            - `replacementOptions`: Map<currentCrewId, List<CrewReplacementOption>>
              - Mỗi crew hiện tại có danh sách crew có thể thay thế
              - Mỗi option bao gồm:
                - `replacementCrew`: Thông tin đầy đủ về crew có thể thay thế (activationStatus, workStatus, activeBookingCount, etc.)
                - `reason`: Lý do có thể thay thế ("Có thể thay thế")
                - `hasScheduleConflict`: Có conflict lịch không (false nếu có thể thay thế)
                - `canAcceptBooking`: Có thể accept booking không (true nếu có thể thay thế)
            - `currentCrewCount`: Số lượng crew hiện tại trong booking
            - `totalReplacementOptions`: Tổng số crew có thể thay thế (tổng tất cả options)

            **Logic tìm crew có thể thay thế:**
            - ✅ Phải cùng dancer (owner)
            - ✅ Phải ACTIVATED
            - ✅ Work status != FULL
            - ✅ Không conflict lịch với booking (exclude booking hiện tại)
            - ✅ Có thể accept new booking (canAcceptNewBooking = true)
            - ❌ Không phải chính crew hiện tại

            **Mục đích:**
            - Hiển thị danh sách crew có thể thay thế khi một crew có vấn đề
            - Giúp dancer quyết định nhanh chóng khi cần thay thế crew
            - FE có thể hiển thị: "Có thể thay thế Crew A bằng: [Crew B, Crew C, Crew D]"

            **Ví dụ Response:**
            ```json
            {
              "bookingId": 123,
              "bookingStatus": "BOOKING_ACTIVATE",
              "currentCrewCount": 3,
              "totalReplacementOptions": 5,
              "replacementOptions": {
                "10": [
                  {
                    "replacementCrew": {
                      "crewId": 15,
                      "dancerName": "Nguyễn Văn B",
                      "activationStatus": "DANCE_CREW_ACTIVATED",
                      "workStatus": "DANCE_CREW_AVAILABLE",
                      "activeBookingCount": 0,
                      "canAcceptNewBooking": true
                    },
                    "reason": "Có thể thay thế",
                    "hasScheduleConflict": false,
                    "canAcceptBooking": true
                  }
                ],
                "11": [...],
                "12": [...]
              }
            }
            ```
            """)
    ResponseEntity<ResponseData> getCrewReplacementOptions(@PathVariable Long bookingId) {
        CrewReplacementOptionsResponse response = dancerService.getCrewReplacementOptions(bookingId);
        return ResponseEntity.ok(ResponseData.builder()
                .code(null)
                .message("Thành công")
                .result(response)
                .build());
    }

    @PostMapping("/crew-members/sync-status")
    @Operation(
            summary = "Đồng bộ status tất cả thành viên dựa trên số booking active (DANCER)",
            description =
                    """
            **Roles:** DANCER (Nhóm nhảy)

            Đồng bộ lại status của tất cả thành viên dựa trên số booking đang active.

            **Logic Status:**
            - **Work Status tự động cập nhật:**
              - 0 booking → DANCE_CREW_AVAILABLE (Đang rảnh)
              - 1-2 booking → DANCE_CREW_BUSY (Đang bận)
              - >= 3 booking → DANCE_CREW_FULL (Đầy tải)
            - **Activation Status:** Chỉ cập nhật khi user toggle (không tự động)
              - DANCE_CREW_DEACTIVATED → Giữ nguyên (không tự động đổi)

            **Response:**
            Trả về `ResponseData` với:
            - `message`: Thông báo số lượng thành viên đã được cập nhật
            - `result`: Số lượng thành viên đã được cập nhật status

            **Mục đích:**
            - Chuẩn hóa status sau khi có thay đổi booking
            - Đảm bảo status luôn chính xác với số booking thực tế
            - Hữu ích khi cần sync lại sau khi có thay đổi booking bên ngoài
            """)
    ResponseEntity<ResponseData> syncCrewMembersStatus() {
        int updatedCount = dancerService.syncAllCrewMembersStatus();
        return ResponseEntity.ok(ResponseData.builder()
                .code(null)
                .message(String.format("Đã đồng bộ status cho %d thành viên", updatedCount))
                .result(updatedCount)
                .build());
    }

    @GetMapping("/schedule")
    @Operation(
            summary = "Lấy lịch diễn của nhóm nhảy trong khoảng thời gian",
            description =
                    """
            **Roles:** PUBLIC (Ai cũng có thể xem)

            Xem lịch diễn của một nhóm nhảy trong khoảng thời gian cụ thể.

            **Query Parameters:**
            - `dancerId`: ID của nhóm nhảy (bắt buộc)
            - `startTime`: Ngày bắt đầu (format: yyyy-MM-dd) (bắt buộc)
            - `endTime`: Ngày kết thúc (format: yyyy-MM-dd) (bắt buộc)

            **Response:**
            Trả về danh sách `DancerScheduleResponse` với:
            - Thông tin các booking trong khoảng thời gian
            - Ngày giờ diễn (performanceDate, startTime, endTime)
            - Trạng thái booking
            - Thông tin customer
            - **Crew Members (crewMembers):** Danh sách thành viên được phân công cho mỗi booking
              - `crewId`, `dancerName`, `sex`, `description`, `dancerId`
              - **Activation Status:** `activationStatus`, `activationStatusDisplay`, `isActivated`
              - **Work Status:** `workStatus`, `workStatusDisplay`
              - **Booking Info:** `activeBookingCount`, `canAcceptNewBooking`, `maxActiveBookings`

            **Mục đích:**
            - Khách hàng xem lịch trình của nhóm nhảy để tránh conflict khi đặt booking
            - Nhóm nhảy xem lịch trình của mình
            - Hiển thị lịch trình trên profile/public page

            **Lưu ý:**
            - Chỉ hiển thị các booking đã được accept/activate, không hiển thị booking pending hoặc rejected.
            - Work status của crew members được cập nhật tự động dựa trên số booking active trước khi trả về response.
            """)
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

            **Lưu ý:** `bookingId` được truyền qua path parameter, không cần trong request body.

            **Điều kiện:**
            - ✅ Chỉ owner (nhóm nhảy của booking) mới có quyền phân công
            - ✅ Booking phải ở trạng thái `BOOKING_ACTIVATE` (đã thanh toán)
            - ✅ Các crew members phải thuộc về nhóm nhảy này
            - ✅ Số lượng members phải khớp với `numberOfTeamMember` của booking
            - ✅ Tất cả crew members phải:
              - Đã được kích hoạt (`activationStatus = ACTIVATED`)
              - Chưa đầy tải (`workStatus != FULL`)
              - Chưa vượt quá 3 booking active
              - Không có lịch trùng (exclude booking hiện tại nếu đang reassign)

            **Response:**
            Trả về `DancerSetStatusBookingResponse` với:
            - Booking đã được cập nhật danh sách thành viên
            - Thông tin các thành viên đã được phân công

            **Luồng phân công:**
            1. ✅ Xóa assignments cũ (nếu có) - set status = CANCELLED
            2. ✅ Flush để đảm bảo changes được persist
            3. ✅ Validate conflict và availability cho crew mới (exclude booking hiện tại)
            4. ✅ Cập nhật work status của crew cũ (nếu có)
            5. ✅ Tạo assignments mới cho crew được chọn
            6. ✅ Flush để đảm bảo assignments mới được persist
            7. ✅ Validate lại để tránh race condition (kiểm tra không vượt quá 3 booking)
            8. ✅ Cập nhật work status của crew mới dựa trên số booking active thực tế

            **Mục đích:**
            - Xác định ai sẽ tham gia show
            - Quản lý lịch trình của từng thành viên
            - Tính toán phân chia công việc

            **Lưu ý:**
            - Có thể cập nhật lại danh sách thành viên nếu cần (trước khi show diễn ra)
            - Work status sẽ tự động cập nhật sau khi phân công
            - Nếu reassign (thay đổi danh sách), booking hiện tại sẽ được exclude khi check conflict
            """)
    ResponseEntity<ResponseData> assignMembersToBooking(
            @PathVariable Long bookingId, @RequestBody AssignMembersRequest request) {
        DancerSetStatusBookingResponse response = dancerService.assignMembersToBooking(bookingId, request);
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
    @Transactional(readOnly = true)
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

            **Thông tin chi tiết về crew members (crewDanceGroups):**
            - `crewId`, `dancerName`, `sex`, `description`, `dancerId`
            - **Activation Status:** `activationStatus`, `activationStatusDisplay`, `isActivated`
            - **Work Status:** `workStatus`, `workStatusDisplay`
            - **Booking Info:** `activeBookingCount`, `canAcceptNewBooking`, `maxActiveBookings`

            **Mục đích:** Xem chi tiết booking để quản lý, theo dõi tiến độ, hoặc xác nhận thông tin.
            """)
    ResponseEntity<ResponseData> getBookingDancerByBookingId(@PathVariable Long bookingId) {
        Booking booking = bookingService.getBookingById(bookingId);

        // Initialize lazy collections within transaction to avoid LazyInitializationException
        if (booking.getDancer() != null) {
            Hibernate.initialize(booking.getDancer().getProfiles());
            Hibernate.initialize(booking.getDancer().getPerformances());
            if (booking.getDancer().getProfiles() != null) {
                booking.getDancer().getProfiles().forEach(profile -> {
                    profile.getVideos().size(); // Force load videos collection
                    profile.getImages().size(); // Force load images collection
                    profile.getAchievements().size(); // Force load achievements collection
                    profile.getExperiences().size(); // Force load experiences collection
                });
            }
            if (booking.getDancer().getPerformances() != null) {
                booking.getDancer().getPerformances().forEach(performance -> {
                    performance.getVideos().size(); // Force load videos collection
                    performance.getImages().size(); // Force load images collection
                });
            }
        }

        // Detail view - cần đầy đủ thông tin, dùng includeDetails = true (default)
        // ✅ Truyền crewAvailabilityService để có đầy đủ thông tin về crew (activationStatus, workStatus,
        // activeBookingCount)
        DancerBookingResponse response = DancerBookingResponse.fromBooking(booking, true, crewAvailabilityService);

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
    @Operation(
            summary = "Lấy thông tin chi tiết nhóm nhảy theo ID",
            description =
                    """
            **Roles:** PUBLIC (Ai cũng có thể xem)

            Xem thông tin chi tiết công khai của một nhóm nhảy.

            **Path Parameters:**
            - `dancerId`: ID của nhóm nhảy cần xem (bắt buộc)

            **Response:**
            Trả về `DancerDetailResponse` với:
            - **Thông tin cơ bản:** ID, tên nhóm, avatar, bio
            - **Dịch vụ:** Giá, số năm kinh nghiệm, teamSize
            - **Thể loại:** Danh sách dance types
            - **Khu vực:** Danh sách areas phục vụ
            - **Thành viên:** Danh sách crew members
            - **Đánh giá:** Rating trung bình, số lượng feedbacks
            - **Liên hệ:** Phone, bankAccount

            **Mục đích:**
            - Khách hàng xem thông tin nhóm nhảy trước khi đặt booking
            - Hiển thị trên trang tìm kiếm/profile
            - Xem đánh giá và thành tích
            """)
    ResponseEntity<ResponseData> getDancerById(@PathVariable Long dancerId) {
        DancerDetailResponse response = dancerService.getDancerById(dancerId);
        return ResponseEntity.ok(ResponseData.builder()
                .code(null)
                .message("Thành công")
                .result(response)
                .build());
    }

    @GetMapping("/{dancerId}/feedbacks")
    @Operation(
            summary = "Lấy danh sách đánh giá của nhóm nhảy (DANCER)",
            description =
                    """
            **Roles:** PUBLIC (Ai cũng có thể xem)

            Xem danh sách đánh giá (feedbacks) của một nhóm nhảy với pagination.

            **Path Parameters:**
            - `dancerId`: ID của nhóm nhảy (bắt buộc)

            **Query Parameters:**
            - `pageNo`: Số trang (mặc định: 1)
            - `pageSize`: Số items mỗi trang (mặc định: 10)
            - `sortBy`: Sort field và direction (optional, ví dụ: "createdAt,DESC")

            **Response:**
            Trả về `DancerFeedbackPageResponse` với:
            - Danh sách feedbacks (rating, comment, customer info, createdAt)
            - Thông tin pagination (pageNo, pageSize, totalPage, totalElements)

            **Mục đích:**
            - Khách hàng xem đánh giá của nhóm nhảy trước khi đặt booking
            - Hiển thị trên profile/public page
            - Xem feedbacks để đánh giá chất lượng dịch vụ
            """)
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
    @Operation(
            summary = "Gửi lại đơn đăng ký nhóm nhảy (DANCER)",
            description =
                    """
            **Roles:** DANCER (Nhóm nhảy có đơn bị từ chối hoặc không hoạt động)

            Nhóm nhảy gửi lại đơn đăng ký sau khi bị từ chối để xét duyệt lại.

            **Request Body:**
            Không cần request body.

            **Validation (Mới):**
            - ✅ **DANCER_DENY_APPROVAL**: Đơn đã bị từ chối → Có thể resubmit
            - ✅ **DANCER_INACTIVE**: Tài khoản không hoạt động → Có thể resubmit
            - ❌ **DANCER_ACTIVE**: Đang hoạt động bình thường → KHÔNG cho phép resubmit
            - ❌ **DANCER_PENDING_APPROVAL**: Đang chờ duyệt → KHÔNG cho phép resubmit

            **Response:**
            Trả về `ResponseData` với:
            - `code`: 200 (OK)
            - `message`: "Nộp lại đơn thành công"
            - `result`: null

            **Luồng sau khi resubmit:**
            1. ✅ Status chuyển sang PENDING_APPROVAL
            2. ✅ Staff/Admin sẽ được thông báo để duyệt đơn
            3. ✅ Sau khi được duyệt → Status = ACTIVE
            4. ✅ Sau khi bị từ chối → Status = DENY_APPROVAL

            **Mục đích:** 
            - Cho phép nhóm nhảy gửi lại đơn sau khi bị từ chối
            - Tránh việc gửi lại đơn nhầm khi đang ACTIVE

            **Error Responses:**
            - `400 CANNOT_RESUBMIT`: Chỉ có thể gửi lại đơn khi bị từ chối hoặc không hoạt động
            - `404 DANCER_NOT_FOUND`: Không tìm thấy thông tin dancer

            **⚠️ Lưu ý quan trọng:**
            - **KHÔNG** gọi API này khi đang ACTIVE (sẽ bị lỗi)
            - Chỉ dùng khi muốn xét duyệt lại sau khi bị từ chối
            """)
    ResponseEntity<ResponseData> resubmitApplication() {
        return ResponseEntity.ok(dancerService.resubmitDancerApplication());
    }
}
