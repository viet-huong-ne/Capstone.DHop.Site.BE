package capstone.dhop.site.controller;

import static org.springframework.data.domain.PageRequest.of;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.booking.BookingConfirmCompletionRequest;
import capstone.dhop.site.dto.request.booking.ChoreographyBookingRequest;
import capstone.dhop.site.dto.request.booking.DancerBookingCreateRequest;
import capstone.dhop.site.dto.request.booking.DancerBookingPriceRequest;
import capstone.dhop.site.dto.response.booking.BookingCancelResponse;
import capstone.dhop.site.dto.response.booking.BookingConfirmCompletionResponse;
import capstone.dhop.site.dto.response.booking.BookingPageResponse;
import capstone.dhop.site.dto.response.booking.BookingQrCodeResponse;
import capstone.dhop.site.dto.response.booking.BookingResponse;
import capstone.dhop.site.dto.response.booking.DancerBookingCreateResponse;
import capstone.dhop.site.dto.response.booking.DancerBookingPageResponse;
import capstone.dhop.site.dto.response.booking.DancerBookingScheduleResponse;
import capstone.dhop.site.dto.response.booking.TotalPriceResponse;
import capstone.dhop.site.model.Booking;
import capstone.dhop.site.model.User;
import capstone.dhop.site.service.interfaces.BookingLimitService;
import capstone.dhop.site.service.interfaces.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Controller quản lý Booking (đặt dịch vụ trực tiếp).
 *
 * <h3>Luồng hoạt động:</h3>
 * <ol>
 *   <li>Customer tạo Booking trực tiếp với provider (không qua Job Post)</li>
 *   <li>Provider nhận notification và có thể accept/reject</li>
 *   <li>Customer thanh toán → Booking ACTIVATE</li>
 *   <li>Provider thực hiện công việc</li>
 *   <li>Customer xác nhận hoàn thành → Booking COMPLETED</li>
 * </ol>
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/booking")
@Tag(name = "Booking Controller", description = "API quản lý đặt dịch vụ trực tiếp (không qua Job Post)")
class BookingController {
    private final BookingService bookingService;
    private final BookingLimitService bookingLimitService;

    @PatchMapping("/choreographer/status")
    @PreAuthorize("hasRole('CHOREOGRAPHER')")
    @Operation(
            summary = "Cập nhật trạng thái booking (CHOREOGRAPHER)",
            description =
                    """
            **Roles:** CHOREOGRAPHER (Biên đạo viên)
            
            Biên đạo viên cập nhật trạng thái booking của mình (ví dụ: accept, reject, complete).
            
            **Lưu ý:** Chỉ biên đạo viên mới có quyền cập nhật trạng thái booking CHOREOGRAPHER.
            """)
    public ResponseEntity<BookingResponse> bookingStatus(Long bookingId, String statusName) {
        BookingResponse response = bookingService.updateStatus(bookingId, statusName);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/choreographer")
    @PreAuthorize("hasRole('CHOREOGRAPHER')")
    @Operation(
            summary = "Lấy danh sách booking của biên đạo viên",
            description =
                    """
            **Roles:** CHOREOGRAPHER (Biên đạo viên)
            
            Biên đạo viên xem danh sách tất cả các booking của mình với phân trang.
            
            **Query Parameters:**
            - `status`: Filter theo trạng thái booking (PENDING, ACCEPTED, ACTIVATED, COMPLETED, CANCELLED, etc.)
            - `pageNo`: Số trang (mặc định: 1)
            - `pageSize`: Số items mỗi trang (mặc định: 10)
            - `sortBy`: Sort field (ví dụ: "createdAt,DESC")
            
            **Response:**
            Trả về `BookingPageResponse` với danh sách booking CHOREOGRAPHER của biên đạo viên hiện tại.
            """)
    public ResponseEntity<BookingPageResponse> getChoreographyBookings(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String sortBy) {
        Pageable pageable = createPageable(pageNo, pageSize, sortBy);
        BookingPageResponse response = bookingService.getChoreographyBooking(status, pageable);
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

    @GetMapping("/{bookingId}")
    @Operation(
            summary = "Lấy chi tiết booking theo ID",
            description =
                    """
            **Roles:** USER, CHOREOGRAPHER, DANCER (tùy vào booking)
            
            Lấy thông tin chi tiết của một booking.
            
            **Quyền truy cập:**
            - Customer: Có thể xem booking của mình
            - Provider (CHOREOGRAPHER/DANCER): Có thể xem booking của mình
            
            **Response:**
            Trả về `BookingResponse` với đầy đủ thông tin booking, bao gồm:
            - Thông tin customer và provider
            - Chi tiết booking (schedule, location, price, etc.)
            - Trạng thái booking
            - `canAcceptNewBooking`: Provider có thể nhận booking mới không (dựa trên booking limit)
            """)
    public ResponseEntity<BookingResponse> getBookingById(@PathVariable Long bookingId) {
        Booking booking = bookingService.getBookingById(bookingId);
        BookingResponse response = BookingResponse.convert(booking);

        // Xác định provider (dancer/choreographer) để set cờ canAccept*
        User providerUser = null;
        if (booking.getDancer() != null && booking.getDancer().getUser() != null) {
            providerUser = booking.getDancer().getUser();
        } else if (booking.getChoreography() != null
                && booking.getChoreography().getUser() != null) {
            providerUser = booking.getChoreography().getUser();
        }

        if (providerUser != null) {
            boolean canAccept = bookingLimitService.canAcceptNewBooking(providerUser);
            response.setCanAcceptNewBooking(canAccept);
            response.setCanAcceptBooking(canAccept);
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/dancers")
    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Lấy danh sách booking DANCER của khách hàng",
            description =
                    """
            **Roles:** USER (Customer)
            
            Khách hàng xem danh sách tất cả các booking DANCER (nhóm nhảy) mà mình đã đặt với phân trang.
            
            **Query Parameters:**
            - `status`: Filter theo trạng thái booking (PENDING, ACCEPTED, ACTIVATED, COMPLETED, CANCELLED, etc.)
            - `pageNo`: Số trang (mặc định: 1)
            - `pageSize`: Số items mỗi trang (mặc định: 10)
            - `sortBy`: Sort field (ví dụ: "createdAt,DESC")
            
            **Response:**
            Trả về `DancerBookingPageResponse` với danh sách booking DANCER của khách hàng hiện tại.
            """)
    public ResponseEntity<DancerBookingPageResponse> getDancerBookingsForCustomer(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String sortBy) {
        Pageable pageable = createPageable(pageNo, pageSize, sortBy);
        DancerBookingPageResponse response = bookingService.getDancerBookingsForCustomer(status, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/dancers/schedules")
    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Lấy lịch trình của các booking nhóm nhảy (Customer)",
            description =
                    """
            **Roles:** USER (Customer)
            
            Khách hàng xem lịch trình (schedule) của tất cả các booking DANCER mà mình đã đặt.
            
            **Response:**
            Trả về danh sách `DancerBookingScheduleResponse` với thông tin:
            - Booking ID
            - Event date và time
            - Location
            - Status
            - Provider info
            
            **Mục đích:** Giúp customer quản lý lịch trình và tránh conflict khi đặt booking mới.
            """)
    public ResponseEntity<List<DancerBookingScheduleResponse>> getDancerBookingSchedules() {
        return ResponseEntity.ok(bookingService.getDancerBookingSchedulesForCustomer());
    }

    @GetMapping()
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Lấy danh sách tất cả booking (Admin)",
            description =
                    """
            **Roles:** ADMIN (Chỉ dành cho admin)
            
            Admin xem danh sách tất cả các booking trong hệ thống.
            
            **Query Parameters:**
            - `bookingId`: Filter theo booking ID cụ thể (optional)
            
            **Lưu ý:** Chỉ admin mới có quyền truy cập API này.
            """)
    public ResponseEntity<List<BookingResponse>> getAllBookings(@RequestParam(required = false) Long bookingId) {
        return ResponseEntity.ok(bookingService.getAllBooking(bookingId));
    }

    @PostMapping("/choreographer/total-price")
    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Tính tổng giá booking CHOREOGRAPHER trước khi tạo",
            description =
                    """
            **Roles:** USER (Customer)
            
            Khách hàng tính tổng giá booking CHOREOGRAPHER trước khi tạo booking thực tế.
            
            **Request Body:**
            Gửi `ChoreographyBookingRequest` với đầy đủ thông tin booking (training sessions, extra services, etc.)
            
            **Response:**
            Trả về `TotalPriceResponse` với:
            - `totalPrice`: Tổng giá booking (VND)
            - Chi tiết breakdown (nếu có)
            
            **Mục đích:** Giúp customer biết giá trước khi quyết định tạo booking.
            """)
    public ResponseEntity<TotalPriceResponse> getChoreographerBookingTotalPrice(
            @Valid @RequestBody ChoreographyBookingRequest request) {
        return ResponseEntity.ok(bookingService.getChoreographerBookingTotalPrice(request));
    }

    @PostMapping("/dancers/total-price")
    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Tính tổng giá booking DANCER trước khi tạo",
            description =
                    """
            **Roles:** USER (Customer)
            
            Khách hàng tính tổng giá booking DANCER trước khi tạo booking thực tế.
            
            **Request Body:**
            Gửi `DancerBookingPriceRequest` với đầy đủ thông tin booking (event date, duration, extra services, etc.)
            
            **Response:**
            Trả về `TotalPriceResponse` với:
            - `totalPrice`: Tổng giá booking (VND)
            - Chi tiết breakdown (nếu có)
            
            **Mục đích:** Giúp customer biết giá trước khi quyết định tạo booking.
            """)
    public ResponseEntity<TotalPriceResponse> getDancerBookingTotalPrice(
            @Valid @RequestBody DancerBookingPriceRequest request) {
        return ResponseEntity.ok(bookingService.getDancerBookingTotalPrice(request));
    }

    @PostMapping("/choreographer")
    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Tạo booking CHOREOGRAPHER trực tiếp (Customer)",
            description =
                    """
            **Roles:** USER (Customer)
            
            Khách hàng tạo booking trực tiếp với biên đạo viên (không qua Job Post).
            
            **Request Body:**
            Gửi `ChoreographyBookingRequest` với đầy đủ thông tin:
            - `choreographyId`: ID biên đạo viên muốn thuê
            - `areaId`: ID khu vực
            - `trainingSessionRequests`: Danh sách các buổi tập với ngày giờ cụ thể
            - `goalId`: ID mục tiêu booking
            - `numberOfStudents`, `studentLevelId`, `studentGender`: Thông tin học viên
            - `extraServiceIds`: Danh sách dịch vụ thêm (nếu có)
            
            **Response:**
            Trả về `BookingResponse` với booking vừa tạo, status = PENDING.
            
            **Luồng sau khi tạo:**
            1. Booking được tạo với status = PENDING
            2. Biên đạo viên nhận notification
            3. Biên đạo viên có thể accept/reject
            4. Customer thanh toán → Booking ACTIVATE
            """)
    public ResponseEntity<BookingResponse> addChoreographyBooking(
            @Valid @RequestBody ChoreographyBookingRequest request) {
        BookingResponse bookingResponse = bookingService.createChoreographyBooking(request);
        return ResponseEntity.status(201).body(bookingResponse);
    }

    @PostMapping("/dancers")
    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Tạo booking DANCER trực tiếp (Customer)",
            description =
                    """
            **Roles:** USER (Customer)
            
            Khách hàng tạo booking trực tiếp với nhóm nhảy (không qua Job Post).
            
            **Request Body:**
            Gửi `DancerBookingCreateRequest` với đầy đủ thông tin:
            - `dancerId`: ID nhóm nhảy muốn thuê
            - `areaId`: ID khu vực
            - `eventDate`, `startTime`, `endTime`: Ngày giờ biểu diễn
            - `goalId`: ID mục tiêu booking
            - `danceTypeIds`: Danh sách thể loại nhảy
            - `extraServiceIds`: Danh sách dịch vụ thêm (nếu có)
            
            **Response:**
            Trả về `DancerBookingCreateResponse` với booking vừa tạo, status = PENDING.
            
            **Luồng sau khi tạo:**
            1. Booking được tạo với status = PENDING
            2. Nhóm nhảy nhận notification
            3. Nhóm nhảy có thể accept/reject
            4. Customer thanh toán → Booking ACTIVATE
            """)
    public ResponseEntity<DancerBookingCreateResponse> createBookingRequestForDancers(
            @Valid @RequestBody DancerBookingCreateRequest request) {
        DancerBookingCreateResponse response = bookingService.createBookingForDancer(request);
        return ResponseEntity.status(201).body(response);
    }

    @PatchMapping("/cancel")
    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Hủy booking khi đang PENDING (Customer)",
            description =
                    """
            **Roles:** USER (Customer - Owner booking)
            
            Khách hàng hủy booking khi booking đang ở trạng thái PENDING (chưa được provider accept).
            
            **Query Parameters:**
            - `bookingId`: ID của booking cần hủy
            
            **Điều kiện:**
            - Chỉ owner (customer) mới có quyền hủy
            - Chỉ hủy được khi status = PENDING
            
            **Response:**
            Trả về `BookingCancelResponse` với booking đã được hủy, status = CANCELLED.
            
            **Lưu ý:** Sau khi hủy, provider sẽ được thông báo.
            """)
    public ResponseEntity<BookingCancelResponse> cancelBooking(@RequestParam Long bookingId) {
        return ResponseEntity.ok(bookingService.cancelWhenPending(bookingId));
    }

    @GetMapping("/{bookingId}/qr-code")
    @PreAuthorize("hasAnyRole('USER', 'CHOREOGRAPHER', 'DANCER')")
    @Operation(
            summary = "Tạo QR code để xác nhận hoàn thành công việc",
            description =
                    """
            **Roles:** USER (Customer), CHOREOGRAPHER, DANCER
            
            Tạo QR code để xác nhận hoàn thành công việc. QR code này sẽ được quét để xác nhận booking đã hoàn thành.
            
            **Path Parameters:**
            - `bookingId`: ID của booking cần tạo QR code
            
            **Response:**
            Trả về `BookingQrCodeResponse` với:
            - `qrCode`: Mã QR code (base64 hoặc URL)
            - `bookingId`: ID của booking
            - `expiresAt`: Thời gian hết hạn của QR code
            
            **Mục đích:** 
            - Provider quét QR code để xác nhận đã hoàn thành công việc
            - Customer có thể quét để verify
            """)
    public ResponseEntity<ResponseData> generateQrCodeForWorkCompletion(@PathVariable Long bookingId) {
        BookingQrCodeResponse response = bookingService.generateQrCodeForWorkCompletion(bookingId);
        return ResponseEntity.ok(ResponseData.builder()
                .code(null)
                .message("Thành công")
                .result(response)
                .build());
    }

    @PostMapping("/confirm-completion")
    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Xác nhận hoàn thành booking và đánh giá (Customer)",
            description =
                    """
            **Roles:** USER (Customer - Owner booking)
            
            Khách hàng xác nhận booking đã hoàn thành và đánh giá provider (rating + comment).
            
            **Request Body:**
            Gửi `BookingConfirmCompletionRequest` với:
            - `bookingId`: ID của booking
            - `rating`: Điểm đánh giá (1-5 sao)
            - `comment`: Nhận xét về provider (optional)
            
            **Điều kiện:**
            - Chỉ owner (customer) mới có quyền xác nhận
            - Booking phải ở trạng thái ACTIVATED hoặc COMPLETED
            
            **Response:**
            Trả về `BookingConfirmCompletionResponse` với:
            - Booking đã được cập nhật status = COMPLETED
            - Rating và comment đã được lưu
            - Provider được thông báo
            
            **Lưu ý:** Sau khi xác nhận, booking sẽ chuyển sang COMPLETED và provider sẽ nhận được feedback.
            """)
    public ResponseEntity<ResponseData> confirmBookingCompletion(
            @Valid @RequestBody BookingConfirmCompletionRequest request) {
        BookingConfirmCompletionResponse response = bookingService.confirmBookingCompletion(request);
        return ResponseEntity.ok(ResponseData.builder()
                .code(null)
                .message("Thành công")
                .result(response)
                .build());
    }
}
