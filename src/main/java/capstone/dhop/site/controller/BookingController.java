package capstone.dhop.site.controller;

import static org.springframework.data.domain.PageRequest.of;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.booking.BookingConfirmCompletionRequest;
import capstone.dhop.site.dto.request.booking.ChoreographyBookingRequest;
import capstone.dhop.site.dto.request.booking.ChoreographyBookingUpdateRequest;
import capstone.dhop.site.dto.request.booking.DancerBookingAcceptRequest;
import capstone.dhop.site.dto.request.booking.DancerBookingCreateRequest;
import capstone.dhop.site.dto.request.booking.DancerBookingPriceRequest;
import capstone.dhop.site.dto.request.booking.DancerBookingRejectRequest;
import capstone.dhop.site.dto.request.booking.DancerBookingUpdateRequest;
import capstone.dhop.site.dto.response.booking.BookingCancelResponse;
import capstone.dhop.site.dto.response.booking.BookingConfirmCompletionResponse;
import capstone.dhop.site.dto.response.booking.BookingPageResponse;
import capstone.dhop.site.dto.response.booking.BookingQrCodeResponse;
import capstone.dhop.site.dto.response.booking.BookingResponse;
import capstone.dhop.site.dto.response.booking.DancerBookingCreateResponse;
import capstone.dhop.site.dto.response.booking.DancerBookingPageResponse;
import capstone.dhop.site.dto.response.booking.DancerBookingScheduleResponse;
import capstone.dhop.site.dto.response.booking.TotalPriceResponse;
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
    @PreAuthorize("hasRole('CHOREOGRAPHY')")
    @Operation(
            summary = "Cập nhật trạng thái booking CHOREOGRAPHER",
            description =
                    """
            **Roles:** CHOREOGRAPHER (Biên đạo viên - Owner của booking)

            Biên đạo viên cập nhật trạng thái booking CHOREOGRAPHER của mình.

            **Query Parameters:**
            - `bookingId`: ID của booking cần cập nhật (bắt buộc)
            - `statusName`: Tên trạng thái mới (bắt buộc)

            **Các trạng thái có thể set:**
            - `BOOKING_REJECTED`: Từ chối booking (từ PENDING → REJECTED)
            - `BOOKING_ACTIVATE`: Kích hoạt booking (từ PENDING → ACTIVATE) - **QUAN TRỌNG: Chỉ accept được khi booking đã thanh toán**
            - `BOOKING_COMPLETED`: Hoàn thành công việc (từ ACTIVATE → COMPLETED)

            **Điều kiện khi accept (PENDING → ACTIVATE):**
            - ✅ Chỉ owner (biên đạo viên của booking) mới có quyền cập nhật
            - ✅ Booking phải ở trạng thái `PENDING`
            - ✅ **Booking phải đã thanh toán (`isPaid = true`)** - **QUAN TRỌNG**
            - ✅ Hệ thống sẽ kiểm tra booking limit
            - ✅ Training session đầu tiên phải hợp lệ theo bookingNature:
              - URGENT: sau 16-48 giờ
              - STANDARD: sau ít nhất 1 tuần

            **Luồng đầy đủ:**
            1. Customer tạo booking → Status = `PENDING`, `isPaid = false`
            2. Customer thanh toán → `isPaid = true`
            3. Biên đạo viên accept → Status = `ACTIVATE` (chỉ được khi `isPaid = true`)
            4. Biên đạo thực hiện các buổi tập
            5. Customer xác nhận hoàn thành → Status = `COMPLETED`

            **Response:**
            Trả về `BookingResponse` với booking đã được cập nhật trạng thái.

            **Lưu ý:**
            - Customer sẽ nhận được notification khi trạng thái thay đổi
            - **Nếu booking chưa thanh toán, sẽ trả về lỗi `BOOKING_NOT_PAID`**
            """)
    public ResponseEntity<BookingResponse> bookingStatus(
            @RequestParam Long bookingId, @RequestParam String statusName) {
        BookingResponse response = bookingService.updateStatus(bookingId, statusName);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/dancer/accept")
    @PreAuthorize("hasRole('DANCER')")
    @Operation(
            summary = "Accept booking DANCER và assign crew members",
            description =
                    """
            **Roles:** DANCER (Chủ nhóm nhảy - Owner của booking)

            Dancer accept booking (PENDING → ACTIVATE) và assign crew members vào booking.

            **Request Body:**
            ```json
            {
              "bookingId": 123,
              "crewIds": [1, 2, 3, 4, 5]
            }
            ```

            **Điều kiện:**
            - ✅ Booking phải ở trạng thái `PENDING`
            - ✅ Booking phải đã được thanh toán (`isPaid = true`) - **QUAN TRỌNG**
            - ✅ Chỉ owner (dancer của booking) mới có quyền accept
            - ✅ Số lượng crew phải bằng với `numberOfTeamMember` trong booking
            - ✅ Mỗi crew member tối đa 3 booking đang hoạt động cùng lúc (ACTIVATE, IN_PROGRESS, WORK_DONE)
            - ✅ Crew members không được trùng lịch với booking khác
            - ✅ Dancer chưa vượt quá booking limit

            **Response Example:**
            ```json
            {
              "id": 123,
              "status": "BOOKING_ACTIVATE",
              "price": 5000000,
              "suggestedPrice": 4800000,
              "customerPrice": 5000000,
              "isPaid": true,
              "paidAt": "2025-12-15T10:30:00Z",
              "platformFee": 833333.33,
              "providerAmount": 4000000,
              "crewDanceGroups": [
                {
                  "crewId": 1,
                  "dancerName": "Nguyễn Văn A",
                  "sex": true,
                  "dancerId": 16
                }
              ],
              "actItems": [...]
            }
            ```

            **Lưu ý:**
            - Customer sẽ nhận được notification khi booking được accept
            - Crew members được assign thông qua bảng trung gian BookingCrewAssignment
            - Nếu crew đã full 3 booking hoặc trùng lịch, hệ thống sẽ báo lỗi
            - **Nếu booking chưa thanh toán, sẽ trả về lỗi `BOOKING_NOT_PAID`**
            """)
    public ResponseEntity<BookingResponse> acceptDancerBooking(@Valid @RequestBody DancerBookingAcceptRequest request) {
        BookingResponse response = bookingService.acceptDancerBooking(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/choreographer")
    @PreAuthorize("hasRole('CHOREOGRAPHY') || hasRole('USER')")
    @Operation(
            summary = "Lấy danh sách booking CHOREOGRAPHER của biên đạo viên",
            description =
                    """
            **Roles:** CHOREOGRAPHER (Biên đạo viên)

            Biên đạo viên xem danh sách tất cả các booking CHOREOGRAPHER của mình với phân trang và filter.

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
            Trả về `BookingPageResponse` với:
            - Danh sách booking CHOREOGRAPHER của biên đạo viên hiện tại
            - Thông tin pagination (pageNo, pageSize, totalPage, totalElements)
            - Mỗi booking bao gồm:
              - **Thông tin cơ bản:** id, status, jobPostId (nếu từ job post)
              - **Thông tin customer:** customer info
              - **Lịch tập:** trainingSessions (danh sách buổi tập)
              - **Thời gian:** performanceDate, bookingDate
              - **💰 Pricing Fields (ĐẦY ĐỦ):**
                - `price`: Tổng tiền (100%)
                - `platformFee`: Phí nền tảng (20%)
                - `providerAmount`: Tiền provider nhận (80%)
                - `suggestedPrice`: Giá gợi ý
                - `customerPrice`: Giá customer chọn
                - `isPaid`: Đã thanh toán? (true/false)
                - `paidAt`: Thời gian thanh toán
              - **Học viên:** numberOfStudents, studentLevel, studentGender
            
            **📝 Lưu ý cho FE:**
            - Response list cũng có **đầy đủ pricing fields**
            - Job Post bookings: `isPaid = true` ngay, `jobPostId != null`
            - Direct bookings: kiểm tra `isPaid` để biết đã thanh toán chưa
            - Provider dùng `providerAmount` để biết sẽ nhận bao nhiêu

            **Mục đích:** Giúp biên đạo viên quản lý tất cả booking của mình, filter theo trạng thái, và xem lịch trình.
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
            **Roles:** USER (Customer), CHOREOGRAPHER, DANCER

            Lấy thông tin chi tiết đầy đủ của một booking.

            **Path Parameters:**
            - `bookingId`: ID của booking cần xem (bắt buộc)

            **Quyền truy cập:**
            - **Customer (USER):** Có thể xem booking mà mình là customer
            - **Provider (CHOREOGRAPHER/DANCER):** Có thể xem booking mà mình là provider
            - **Admin:** Có thể xem tất cả booking

            **Response:**
            Trả về `BookingResponse` với đầy đủ thông tin:
            - **Thông tin cơ bản:** ID, jobPostId (nếu từ job post), address, detail
            - **Thời gian:** bookingDate (ngày đặt), performanceDate (ngày diễn), startTime, endTime
            - **💰 Giá (Pricing Fields):**
              - `price`: Tổng tiền customer trả (100%)
              - `platformFee`: Phí nền tảng (20%)
              - `providerAmount` / `basePrice`: Tiền provider nhận (80%)
              - `suggestedPrice`: Giá gợi ý hệ thống
              - `customerPrice`: Giá customer đã chọn
              - `pricePerPersonPerHour`: Giá/người/giờ (DANCER only)
              - `durationHours`: Thời lượng thuê (DANCER only)
            - **💳 Payment Status:**
              - `isPaid`: Đã thanh toán hay chưa (true/false)
              - `paidAt`: Thời gian thanh toán (ISO-8601, null nếu chưa thanh toán)
            - **Trạng thái:** bookingStatus, statusCode, statusName
            - **Thông tin người dùng:** customer, dancer/choreography
            - **Lịch trình:** trainingSessions (cho CHOREOGRAPHER), eventDate (cho DANCER)
            - **Dịch vụ:** bookingExtraServices, crewDanceGroups
            - **Đánh giá:** bookingFeedbacks
            - **Flags:** canAcceptNewBooking, canAcceptBooking (dựa trên booking limit)

            **Thông tin chi tiết về crew members (crewDanceGroups):**
            - `crewId`, `dancerName`, `sex`, `description`, `dancerId`
            - **Activation Status:** `activationStatus`, `activationStatusDisplay`, `isActivated`
            - **Work Status:** `workStatus`, `workStatusDisplay`
            - **Booking Info:** `activeBookingCount`, `canAcceptNewBooking`, `maxActiveBookings`

            **📝 Response Example (Job Post → Booking):**
            ```json
            {
              "id": 123,
              "jobPostId": 45,
              "status": "BOOKING_PENDING",
              
              "price": 900000,
              "platformFee": 180000,
              "providerAmount": 720000,
              "basePrice": 720000,
              "suggestedPrice": 900000,
              "customerPrice": 900000,
              
              "isPaid": true,
              "paidAt": "2025-01-10T10:30:00Z",
              
              "customer": { "id": 1, "name": "Nguyễn Văn A" },
              "dancer": { "id": 16, "danceCrewName": "Nhóm ABC" },
              "area": { "id": 37, "city": "Hồ Chí Minh" },
              "performanceDate": "2025-02-15",
              "startTime": "2025-02-15T14:00:00Z",
              "endTime": "2025-02-15T16:00:00Z",
              
              "bookingExtraServices": [...],
              "crewDanceGroups": [...],
              "actItems": [...]
            }
            ```
            
            **📊 Pricing Fields Explanation:**
            - Tất cả booking (bao gồm từ job post) đều có đầy đủ 7 field giá
            - Job Post → Booking: `isPaid = true` ngay từ đầu (tiền đã hold)
            - Booking trực tiếp: `isPaid = false` → gọi /pay → `isPaid = true`
            - FE dùng `isPaid` để show/hide button "Thanh toán"
            - Split 20/80: platformFee (20%) + providerAmount (80%) = price (100%)

            **Mục đích:** Xem chi tiết booking để quản lý, theo dõi tiến độ, hoặc xác nhận thông tin.
            """)
    public ResponseEntity<BookingResponse> getBookingById(@PathVariable Long bookingId) {
        // Lấy chi tiết booking và map sang DTO trong transactional context
        BookingResponse bookingResponse = bookingService.getBookingDetailById(bookingId);
        return ResponseEntity.ok(bookingResponse);
    }

    @GetMapping("/dancers")
    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Lấy danh sách booking DANCER của khách hàng",
            description =
                    """
            **Roles:** USER (Customer)

            Khách hàng xem danh sách tất cả các booking DANCER (nhóm nhảy) mà mình đã đặt với phân trang và filter.

            **Query Parameters:**
            - `status`: Filter theo trạng thái booking (optional)
              - `BOOKING_PENDING`: Booking đang chờ nhóm nhảy accept/reject
              - `BOOKING_ACCEPTED`: Đã accept, chờ thanh toán
              - `BOOKING_ACTIVATE`: Đã thanh toán, đang thực hiện
              - `BOOKING_COMPLETED`: Đã hoàn thành
              - `BOOKING_CANCELLED`: Đã bị hủy
            - `pageNo`: Số trang (mặc định: 1)
            - `pageSize`: Số items mỗi trang (mặc định: 10)
            - `sortBy`: Sort field và direction (ví dụ: "createdAt,DESC", "performanceDate,ASC")

            **Response:**
            Trả về `DancerBookingPageResponse` với:
            - Danh sách booking DANCER của khách hàng hiện tại
            - Thông tin pagination (pageNo, pageSize, totalPage, totalElements)
            - Mỗi booking bao gồm:
              - **Thông tin cơ bản:** id, status, jobPostId (nếu từ job post)
              - **Thông tin nhóm nhảy:** dancer info, crew members
              - **Thời gian:** performanceDate, startTime, endTime, bookingDate
              - **💰 Pricing Fields (ĐẦY ĐỦ):**
                - `price`: Tổng tiền (100%)
                - `platformFee`: Phí nền tảng (20%)
                - `providerAmount`: Tiền provider nhận (80%)
                - `suggestedPrice`: Giá gợi ý
                - `customerPrice`: Giá customer chọn
                - `isPaid`: Đã thanh toán? (true/false)
                - `paidAt`: Thời gian thanh toán
              - **Dịch vụ:** bookingExtraServices, actItems
            
            **📝 Lưu ý cho FE:**
            - Response list cũng có **đầy đủ pricing fields** như detail API
            - Sử dụng `isPaid` để hiển thị badge "Đã thanh toán" / "Chờ thanh toán"
            - Job Post bookings: `isPaid = true`, `jobPostId != null`
            - Direct bookings: `isPaid` có thể false/true, `jobPostId = null`

            **Mục đích:** Giúp customer quản lý tất cả booking nhóm nhảy, filter theo trạng thái, và xem lịch trình.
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
            summary = "Lấy lịch trình của các booking DANCER (Customer)",
            description =
                    """
            **Roles:** USER (Customer)

            Khách hàng xem lịch trình (schedule) của tất cả các booking DANCER mà mình đã đặt.

            **Response:**
            Trả về danh sách `DancerBookingScheduleResponse` (không phân trang) với thông tin:
            - `bookingId`: ID của booking
            - `dancerName`: Tên nhóm nhảy
            - `address`: Địa điểm diễn
            - `bookingDate`: Ngày đặt đơn (thời gian tạo booking)
            - `performanceDate`: Ngày diễn ra sự kiện/show
            - `startTime`: Giờ bắt đầu diễn
            - `endTime`: Giờ kết thúc diễn
            - `statusCode`, `statusName`: Trạng thái booking
            - `detail`: Mô tả chi tiết

            **Mục đích:**
            - Giúp customer quản lý lịch trình tất cả booking nhóm nhảy
            - Tránh conflict khi đặt booking mới (kiểm tra trùng lịch)
            - Xem nhanh lịch trình sắp tới

            **Lưu ý:** Danh sách được sắp xếp theo startTime (từ sớm nhất đến muộn nhất).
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
            Gửi `ChoreographyBookingRequest` với đầy đủ thông tin booking:
            - `choreographerId`: ID biên đạo viên
            - `trainingSessionRequests`: Danh sách các buổi tập với durationMinutes và scheduledTime
            - `bookingExtraServiceRequests`: Danh sách dịch vụ thêm (nếu có)
            - `goalId`, `numberOfStudents`, `studentLevelId`, etc.

            **Response:**
            Trả về `TotalPriceResponse` với:
            - `totalPrice`: Tổng giá cơ bản khách phải trả (VND) - bao gồm giá training sessions + extra services + phụ phí urgent (nếu có)
            - `suggestedPrice`: Giá gợi ý của hệ thống (VND) ⭐ **DÙNG GIÁ NÀY KHI TẠO BOOKING**
              - Công thức: suggestedPrice = totalPrice (không cộng thêm % nào)
              - Nếu không nhập `customerPrice` khi tạo booking, hệ thống sẽ lấy `suggestedPrice` làm giá áp dụng.
            - `platformFee`: Phí nền tảng = 20% của giá được áp dụng (suggestedPrice nếu khách không nhập)
            - `providerAmount`: Số tiền provider nhận được = giá áp dụng × 80%
            - `trainingSessions`: Chi tiết giá từng buổi tập
            - `extraServices`: Chi tiết giá dịch vụ thêm

            **Luồng sử dụng:**
            1. Customer chọn thông tin booking (choreographerId, trainingSessionRequests, dịch vụ thêm, bookingNature)
            2. Gọi API này để tính giá
            3. Hiển thị `suggestedPrice` cho customer
            4. Customer quyết định giá (dùng `suggestedPrice` hoặc giá khác)
            5. Gọi API POST /booking/choreographer. Nếu không gửi `customerPrice`, hệ thống tự dùng `suggestedPrice`; nếu gửi, hệ thống dùng giá bạn gửi để tính phí (20/80).

            **Mục đích:**
            - Giúp customer biết giá trước khi quyết định tạo booking
            - So sánh giá giữa các biên đạo viên
            - Tính toán ngân sách
            - Hiển thị breakdown chi tiết các thành phần giá

            **Lưu ý:**
            - API này chỉ tính giá, không tạo booking
            - Để tạo booking thực tế, sử dụng POST /booking/choreographer với `customerPrice` = `suggestedPrice` (hoặc giá khác)
            - Các field trong request PHẢI GIỐNG với các field tương ứng khi tạo booking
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

            **Luồng sử dụng:**
            1. Customer chọn thông tin booking (dancerId, bookingDate, startTime, endTime, numberOfPeople, dịch vụ thêm, bookingNature)
            2. Gọi API này để tính giá
            3. Hiển thị `suggestedPrice` cho customer
            4. Customer quyết định giá (dùng `suggestedPrice` hoặc giá khác)
            5. Gọi API POST /booking/dancers. Nếu không gửi `customerPrice`, hệ thống tự dùng `suggestedPrice`; nếu gửi, hệ thống dùng giá bạn gửi để tính phí (20/80).

            **Request Body Example:**
            ```json
            {
              "dancerId": 2,
              "bookingDate": "2025-12-15",
              "startTime": "14:00",
              "endTime": "16:00",
              "numberOfPeople": 5,
              "bookingExtraServiceRequests": [
                {
                  "extraServiceId": 1,
                  "quantity": 2
                },
                {
                  "extraServiceId": 3,
                  "quantity": 1
                }
              ],
              "bookingNature": "STANDARD"
            }
            ```

            **Các trường bắt buộc:**
            - `dancerId`: ID nhóm nhảy muốn thuê
            - `bookingDate`: Ngày diễn (yyyy-MM-dd)
            - `startTime`: Giờ bắt đầu (HH:mm)
            - `endTime`: Giờ kết thúc (HH:mm)
            - `numberOfPeople`: Số lượng thành viên (dùng để tính tiền)

            **Các trường optional:**
            - `bookingExtraServiceRequests`: Danh sách dịch vụ thêm
            - `bookingNature`: "STANDARD" hoặc "URGENT"

            **Lưu ý quan trọng:**
            - Các field này PHẢI GIỐNG với các field tương ứng khi tạo booking (POST /booking/dancers)
            - Nếu thay đổi bất kỳ field nào, phải tính lại giá

            **Response Example:**
            ```json
            {
              "totalPrice": 9000000,
              "pricePerHour": 500000,
              "durationHours": 2.0,
              "extraServicesTotal": 1000000,
              "platformFee": 1800000,
              "suggestedPrice": 9000000,
              "providerAmount": 7200000,
              "extraServices": [
                {
                  "name": "Trang điểm",
                  "price": 500000,
                  "quantity": 2,
                  "description": "Dịch vụ trang điểm chuyên nghiệp"
                }
              ]
            }
            ```

            **Giải thích các field trong response:**
            - `totalPrice`: Tổng bill khách phải trả (9,000,000 VNĐ)
              - Công thức: (giá/người/giờ × số người × số giờ) + dịch vụ thêm + phụ phí urgent (nếu có)
              - Ví dụ: (500,000 × 5 × 2) + 1,000,000 + 3,000,000 (urgent) = 9,000,000

            - `suggestedPrice`: Giá gợi ý của hệ thống (9,000,000 VNĐ) ⭐ **DÙNG GIÁ NÀY KHI TẠO BOOKING**
              - Công thức: suggestedPrice = totalPrice (không markup)
              - Nếu không nhập `customerPrice` khi tạo booking, hệ thống sẽ lấy `suggestedPrice` làm giá áp dụng.

            - `platformFee`: Phí nền tảng = 20% của giá được áp dụng (suggestedPrice nếu khách không nhập)

            - `providerAmount`: Số tiền provider nhận được = giá áp dụng × 80%
              - Đây là số tiền provider sẽ nhận khi booking hoàn thành

            - `pricePerHour`: Giá 1 người/giờ của dancer (500,000 VNĐ)
            - `durationHours`: Số giờ thuê (2.0 giờ)
            - `extraServicesTotal`: Tổng giá dịch vụ thêm (1,000,000 VNĐ)
            - `extraServices`: Chi tiết các dịch vụ thêm

            **Mục đích:**
            - Giúp customer biết giá trước khi quyết định tạo booking
            - So sánh giá giữa các nhóm nhảy
            - Tính toán ngân sách
            - Hiển thị breakdown chi tiết các thành phần giá

            **Lưu ý:**
            - API này chỉ tính giá, không tạo booking
            - Để tạo booking thực tế, sử dụng POST /booking/dancers với `customerPrice` = `suggestedPrice` (hoặc giá khác)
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

            Khách hàng tạo booking trực tiếp với biên đạo viên (không qua Job Post flow).

            **Request Body:**
            Gửi `ChoreographyBookingRequest` với đầy đủ thông tin:
            - `choreographerId`: ID biên đạo viên muốn thuê (bắt buộc)
            - `areaId`: ID khu vực (bắt buộc)
            - `location`: Địa điểm tập luyện (optional)
            - `detail`: Mô tả chi tiết yêu cầu (optional)
            - `trainingSessionRequests`: Danh sách các buổi tập với ngày giờ cụ thể (bắt buộc)
              - Mỗi session cần: `durationMinutes` (tối thiểu 30 phút), `scheduledTime` (format: yyyy-MM-dd HH:mm:ss)
            - `goalId`: ID mục tiêu booking (lấy từ GET /booking-goals/active?providerType=CHOREOGRAPHER)
            - `numberOfStudents`: Số lượng học viên
            - `studentLevelId`: ID trình độ học viên (lấy từ GET /student-levels/active)
            - `studentGender`: Giới tính học viên (MALE, FEMALE, BOTH)
            - `bookingExtraServiceRequests`: Danh sách dịch vụ thêm (optional)
            - `bookingNature`: STANDARD hoặc URGENT (optional)
            - `customerPrice`: Giá customer muốn trả (VND) - **TÙY CHỌN**. Nếu bỏ trống, hệ thống sẽ dùng `suggestedPrice` từ API /total-price làm giá áp dụng và tính fee 20/80 trên giá đó.

            **Response:**
            Trả về `BookingResponse` với booking vừa tạo:
            - Status = `BOOKING_PENDING`, `isPaid = false` (chưa thanh toán)
            - `performanceDate`: Ngày diễn (từ training session đầu tiên)
            - `trainingSessions`: Danh sách các buổi tập đã tạo
            - `price`: Giá áp dụng (customerPrice nếu có, nếu không = suggestedPrice)
            - `suggestedPrice`: Giá gợi ý của hệ thống
            - `customerPrice`: Giá customer muốn trả (hoặc null nếu không gửi)
            - `platformFee`: Phí nền tảng (20% của giá áp dụng)
            - `providerAmount`: Số tiền provider nhận được (80% giá áp dụng)
            - `isPaid`: false (chưa thanh toán)
            - `paidAt`: null

            **Luồng đầy đủ:**

            **Bước 1: Tạo booking**
            1. ✅ Booking được tạo với status = `PENDING`, `isPaid = false`
            2. ✅ Hệ thống tính `suggestedPrice` và lưu `customerPrice`
            3. ✅ Tiền CHƯA được trừ (chưa thanh toán)
            4. ✅ Biên đạo viên nhận notification "Có booking mới"

            **Bước 2: Thanh toán**
            5. ✅ Customer thanh toán booking (POST /booking/{bookingId}/pay)
               - Tiền được trừ từ wallet với `customerPrice`
               - `isPaid = true`, `paidAt = now()`
               - Biên đạo viên nhận notification "Booking đã được thanh toán"

            **Bước 3: Biên đạo accept**
            6. ✅ Biên đạo viên accept booking (PATCH /booking/choreographer/status?bookingId=X&statusName=BOOKING_ACTIVATE)
               - Chỉ accept được khi `isPaid = true`
               - Booking chuyển sang `ACTIVATE`
               - Customer nhận notification "Booking đã được accept"

            **Bước 4: Thực hiện các buổi tập**
            7. ✅ Biên đạo thực hiện các buổi tập theo lịch đã đặt

            **Bước 5: Hoàn thành**
            8. ✅ Customer xác nhận hoàn thành → Booking `COMPLETED`

            **⚠️ Auto-Cancel (Tự động hủy):**
            Hệ thống tự động hủy booking trong các trường hợp sau:

            **Trường hợp 1: Booking chưa thanh toán sau 2 ngày**
            - Booking `PENDING`, `isPaid = false` sau 2 ngày từ `createdAt`
            - → Booking tự động chuyển sang `CANCELLED`
            - → Không có refund (vì chưa thanh toán)

            **Trường hợp 2: Booking đã thanh toán nhưng chưa accept sau 2 ngày**
            - Booking `PENDING`, `isPaid = true` nhưng chưa accept sau 2 ngày từ `createdAt`
            - → Booking tự động chuyển sang `CANCELLED`
            - → Refund 100% `customerPrice` cho customer
            - → Tạo `WalletTransaction` REFUND

            **Lưu ý:** Auto-cancel chạy mỗi giờ, nên có thể có độ trễ tối đa 1 giờ.

            **Validation:**
            - Training sessions không được trùng lịch với booking khác của biên đạo
            - ScheduledTime phải trong tương lai
            - Nếu bookingNature = URGENT: buổi tập đầu tiên phải sau 16-48 giờ
            - Nếu bookingNature = STANDARD: buổi tập đầu tiên phải sau 1 tuần
            - `customerPrice` nếu không gửi, hệ thống sẽ dùng `suggestedPrice`; nếu gửi phải > 0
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

            Khách hàng tạo booking trực tiếp với nhóm nhảy (không qua Job Post flow).

            **Request Body Example:**
            ```json
            {
              "dancerId": 16,
              "areaId": 37,
              "location": "Sân khấu trung tâm thành phố Hồ Chí Minh",
              "detail": "Cần nhóm nhảy cho sự kiện khai trương cửa hàng thời trang",
              "numberOfPeople": 5,
              "bookingDate": "2025-12-15",
              "startTime": "14:00",
              "endTime": "16:00",
              "goalId": 1,
              "bookingNature": "STANDARD",
              "callTime": "2025-12-15T13:00:00",
              "customerPrice": 5000000,
              "actItems": [
                {
                  "songName": "Flower - Jisoo",
                  "danceTypeId": 1,
                  "durationMinutes": 5,
                  "description": "Nhảy cover đúng MV, đội hình 5 người",
                  "referenceLink": "https://youtube.com/watch?v=example",
                  "orderIndex": 1
                },
                {
                  "songName": "Kill This Love - BLACKPINK",
                  "danceTypeId": 1,
                  "durationMinutes": 4,
                  "description": "Nhảy cover đúng MV, đội hình 5 người",
                  "referenceLink": "https://youtube.com/watch?v=example2",
                  "orderIndex": 2
                }
              ],
              "bookingExtraServiceRequests": [
                {
                  "extraServiceId": 1,
                  "quantity": 2
                }
              ]
            }
            ```

            **Các trường quan trọng:**
            - `dancerId` (bắt buộc): ID nhóm nhảy muốn thuê
            - `areaId` (bắt buộc): ID khu vực (phường)
            - `bookingDate` (bắt buộc): Ngày diễn (yyyy-MM-dd)
            - `startTime` (bắt buộc): Giờ bắt đầu show (HH:mm)
            - `endTime` (bắt buộc): Giờ kết thúc show (HH:mm)
            - `numberOfPeople` (bắt buộc): Số lượng thành viên cần thuê
            - `customerPrice` (tùy chọn): Giá customer muốn trả (VND). Nếu bỏ trống, hệ thống dùng `suggestedPrice` từ API `POST /booking/dancers/total-price` làm giá áp dụng
            - `actItems` (bắt buộc): Danh sách các tiết mục (ít nhất 1 item)

            **Tính giá tự động:**
            Hệ thống tự động tính `suggestedPrice` dựa trên:
            - Giá của dancer (pricePerPersonPerHour)
            - Số lượng người (numberOfPeople)
            - Thời lượng (durationHours = endTime - startTime)
            - Dịch vụ thêm (extra services)
            - Phụ phí URGENT 50% (nếu bookingNature = "URGENT")
            - Platform fee 20% của suggestedPrice (hoặc customerPrice)
            - Suggested price = totalPrice × 1.2

            **Lưu ý:**
            - `customerPrice` là giá bạn muốn trả (có thể khác với `suggestedPrice`)
            - Tiền CHƯA được trừ khi tạo booking
            - Bạn cần gọi API `POST /booking/{bookingId}/pay` để thanh toán sau

            **Response Example:**
            ```json
            {
              "id": 123,
              "status": "BOOKING_PENDING",
              "price": 5000000,
              "suggestedPrice": 4800000,
              "customerPrice": 5000000,
              "isPaid": false,
              "paidAt": null,
              "platformFee": 833333.33,
              "providerAmount": 4000000,
              "pricePerPersonPerHour": 500000,
              "durationHours": 2.0,
              "goalId": 1,
              "goalName": "Sự kiện khai trương",
              "goalDescription": "Biểu diễn cho sự kiện khai trương cửa hàng",
              "bookingNature": "STANDARD",
              "callTime": "2025-12-15T13:00:00",
              "performanceDurationMinutes": 120,
              "actItems": [
                {
                  "id": 1,
                  "songName": "Flower - Jisoo",
                  "danceTypeId": 1,
                  "danceTypeName": "K-POP",
                  "durationMinutes": 5,
                  "description": "Nhảy cover đúng MV, đội hình 5 người",
                  "referenceLink": "https://youtube.com/watch?v=example",
                  "orderIndex": 1
                }
              ],
              "totalActDurationMinutes": 9,
              "bookingExtraServices": [
                {
                  "name": "Trang điểm",
                  "price": 500000,
                  "quantity": 2
                }
              ],
              "area": {
                "id": 37,
                "city": "Hồ Chí Minh",
                "ward": "Quận 1"
              },
              "dancer": {
                "id": 16,
                "danceCrewName": "Nhóm nhảy ABC"
              },
              "customer": {
                "id": 1,
                "email": "customer@example.com"
              }
            }
            ```

            **Luồng đầy đủ:**

            **Bước 1: Tạo booking**
            1. ✅ Booking được tạo với status = `PENDING`, `isPaid = false`
            2. ✅ Hệ thống tính `suggestedPrice` và lưu `customerPrice`
            3. ✅ Tiền CHƯA được trừ (chưa thanh toán)
            4. ✅ Nhóm nhảy nhận notification "Có booking mới"

            **Bước 2: Cập nhật booking (Optional)**
            5. ✅ Bạn có thể update booking nếu cần (PATCH /booking/{bookingId})
               - Chỉ update được khi `status = PENDING` và `isPaid = false`
               - Dancer nhận notification "Booking đã được cập nhật"

            **Bước 3: Thanh toán**
            6. ✅ Bạn thanh toán booking (POST /booking/{bookingId}/pay)
               - Tiền được trừ từ wallet với `customerPrice`
               - `isPaid = true`, `paidAt = now()`
               - Dancer nhận notification "Booking đã được thanh toán"

            **Bước 4: Dancer accept**
            7. ✅ Nhóm nhảy accept và assign crew (POST /booking/dancer/accept)
               - Chỉ accept được khi `isPaid = true`
               - Booking chuyển sang `ACTIVATE`
               - Customer nhận notification "Booking đã được accept"

            **Bước 5: Thực hiện show**
            8. ✅ Nhóm nhảy thực hiện show theo lịch đã đặt

            **Bước 6: Hoàn thành**
            9. ✅ Bạn xác nhận hoàn thành → Booking `COMPLETED`

            **⚠️ Auto-Cancel (Tự động hủy):**
            Hệ thống tự động hủy booking trong các trường hợp sau:

            **Trường hợp 1: Booking chưa thanh toán sau 2 ngày**
            - Booking `PENDING`, `isPaid = false` sau 2 ngày từ `createdAt`
            - → Booking tự động chuyển sang `CANCELLED`
            - → Không có refund (vì chưa thanh toán)

            **Trường hợp 2: Booking đã thanh toán nhưng chưa accept sau 2 ngày**
            - Booking `PENDING`, `isPaid = true` nhưng chưa accept sau 2 ngày từ `createdAt`
            - → Booking tự động chuyển sang `CANCELLED`
            - → Refund 100% `customerPrice` cho customer
            - → Tạo `WalletTransaction` REFUND

            **Lưu ý:** Auto-cancel chạy mỗi giờ, nên có thể có độ trễ tối đa 1 giờ.

            **Validation:**
            - `bookingDate` + `startTime` không được trong quá khứ
            - `endTime` phải sau `startTime`
            - Tổng thời lượng thuê không được vượt quá 5 tiếng
            - Nếu bookingNature = URGENT: phải đặt trước 16-48 giờ
            - Nếu bookingNature = STANDARD: phải đặt trước ít nhất 1 tuần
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
            **Roles:** USER (Customer - Owner của booking)

            Khách hàng hủy booking khi booking đang ở trạng thái PENDING (chưa được provider accept).

            **Query Parameters:**
            - `bookingId`: ID của booking cần hủy (bắt buộc)

            **Điều kiện:**
            - ✅ Chỉ owner (customer tạo booking) mới có quyền hủy
            - ✅ Chỉ hủy được khi status = `BOOKING_PENDING` (chưa được provider accept)
            - ❌ Không thể hủy khi status = `BOOKING_ACCEPTED`, `BOOKING_ACTIVATE`, `BOOKING_COMPLETED`

            **Response:**
            Trả về `BookingCancelResponse` với:
            - Booking đã được cập nhật status = `BOOKING_CANCELLED`
            - Thông tin booking đã hủy

            **Luồng sau khi hủy:**
            1. ✅ Booking chuyển sang status = CANCELLED
            2. ✅ Crew assignments (nếu có) chuyển sang status = CANCELLED
            3. ✅ Work status của crew members được cập nhật tự động dựa trên số booking active còn lại
            4. ✅ Provider (nhóm nhảy/biên đạo) nhận notification "Booking đã bị hủy"
            5. ✅ Nếu đã thanh toán, sẽ được refund (nếu có logic refund)

            **Lưu ý:**
            - Sau khi hủy, booking không thể được khôi phục
            - Nếu muốn đặt lại, customer cần tạo booking mới
            - Provider sẽ thấy booking này trong danh sách với status CANCELLED
            - Work status của crew members sẽ tự động cập nhật (AVAILABLE/BUSY/FULL) dựa trên số booking còn lại
            """)
    public ResponseEntity<BookingCancelResponse> cancelBooking(@RequestParam Long bookingId) {
        return ResponseEntity.ok(bookingService.cancelWhenPending(bookingId));
    }

    @PatchMapping("/choreographer/cancel")
    @PreAuthorize("hasRole('CHOREOGRAPHY')")
    @Operation(
            summary = "Hủy booking khi đang PENDING (choreographer)",
            description =
                    """
            **Roles:**  CHOREOGRAPHY

            Biên đạo hủy booking khi booking đang ở trạng thái PENDING

            **Query Parameters:**
            - `bookingId`: ID của booking cần hủy (bắt buộc)

            **Điều kiện:*
            - ✅ Chỉ hủy được khi status = `BOOKING_PENDING` (chưa được provider accept)
            - ❌ Không thể hủy khi status = `BOOKING_ACCEPTED`, `BOOKING_ACTIVATE`, `BOOKING_COMPLETED`

            **Response:**
            Trả về `BookingCancelResponse` với:
            - Booking đã được cập nhật status = `BOOKING_CANCELLED`
            - Thông tin booking đã hủy

            **Luồng sau khi hủy:**
            1. ✅ Booking chuyển sang status = CANCELLED
            2. ✅ User nhận notification "Booking đã bị hủy"
            3. ✅ Nếu đã thanh toán, sẽ được refund (nếu có logic refund)

            **Lưu ý:**
            - Sau khi hủy, booking không thể được khôi phục
            - Nếu muốn đặt lại, customer cần tạo booking mới
            - Provider sẽ thấy booking này trong danh sách với status CANCELLED
            """)
    public ResponseEntity<BookingCancelResponse> choreographyCancelBooking(@RequestParam Long bookingId) {
        return ResponseEntity.ok(bookingService.choreographyCancelWhenPending(bookingId));
    }

    @GetMapping("/{bookingId}/qr-code")
    @PreAuthorize("hasAnyRole('USER', 'CHOREOGRAPHER', 'DANCER')")
    @Operation(
            summary = "Tạo QR code để xác nhận hoàn thành công việc",
            description =
                    """
            **Roles:** USER (Customer), CHOREOGRAPHER, DANCER

            Tạo QR code để xác nhận hoàn thành công việc. QR code này chứa thông tin booking và có thể được quét để verify.

            **Path Parameters:**
            - `bookingId`: ID của booking cần tạo QR code (bắt buộc)

            **Quyền truy cập:**
            - **Customer:** Có thể tạo QR code cho booking của mình
            - **Provider (CHOREOGRAPHER/DANCER):** Có thể tạo QR code cho booking của mình

            **Response:**
            Trả về `BookingQrCodeResponse` với:
            - `qrCode`: Mã QR code (string) - có thể là base64 hoặc URL
            - `bookingId`: ID của booking
            - `expiresAt`: Thời gian hết hạn của QR code (format: ISO-8601)

            **Mục đích:**
            - Provider quét QR code để xác nhận đã hoàn thành công việc
            - Customer có thể quét để verify booking đã được thực hiện
            - Sử dụng cho check-in/check-out tại sự kiện

            **Lưu ý:** QR code có thời gian hết hạn để đảm bảo bảo mật.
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
            summary = "Xác nhận hoàn thành booking và đánh giá provider (Customer)",
            description =
                    """
            **Roles:** USER (Customer - Owner của booking)

            Khách hàng xác nhận booking đã hoàn thành và đánh giá provider (rating + comment).

            **Request Body:**
            Gửi `BookingConfirmCompletionRequest` với:
            - `bookingId`: ID của booking cần xác nhận (bắt buộc)
            - `rating`: Điểm đánh giá (1-5 sao) (bắt buộc)
            - `comment`: Nhận xét về provider (optional, tối đa 2000 ký tự)

            **Điều kiện:**
            - ✅ Chỉ owner (customer tạo booking) mới có quyền xác nhận
            - ✅ Booking phải ở trạng thái `BOOKING_ACTIVATE` hoặc `BOOKING_COMPLETED`
            - ❌ Không thể xác nhận khi booking = PENDING, ACCEPTED, hoặc CANCELLED

            **Response:**
            Trả về `BookingConfirmCompletionResponse` với:
            - Booking đã được cập nhật status = `BOOKING_COMPLETED`
            - Rating và comment đã được lưu vào `BookingFeedback`
            - Provider được thông báo "Booking đã hoàn thành"

            **Luồng sau khi xác nhận:**
            1. ✅ Booking chuyển sang status = COMPLETED
            2. ✅ Crew assignments chuyển sang status = COMPLETED
            3. ✅ Work status của crew members được cập nhật tự động dựa trên số booking active còn lại
            4. ✅ Rating và comment được lưu
            5. ✅ Provider nhận notification "Booking đã hoàn thành" kèm feedback
            6. ✅ Provider có thể xem feedback trong profile
            7. ✅ Hệ thống tính toán rating trung bình cho provider

            **Lưu ý:**
            - Sau khi xác nhận, booking không thể chỉnh sửa feedback
            - Rating và comment sẽ hiển thị công khai trên profile của provider
            - Provider sẽ nhận được payout (nếu có logic payout)
            - Work status của crew members sẽ tự động cập nhật (AVAILABLE/BUSY/FULL) dựa trên số booking còn lại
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

    @PatchMapping("/{bookingId}")
    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Cập nhật booking DANCER (Customer)",
            description =
                    """
            **Roles:** USER (Customer - Owner của booking)

            Khách hàng cập nhật thông tin booking trước khi thanh toán.

            **Path Parameters:**
            - `bookingId`: ID của booking cần cập nhật (bắt buộc)

            **Request Body Example:**
            ```json
            {
              "location": "Địa điểm mới",
              "detail": "Mô tả chi tiết mới",
              "numberOfPeople": 6,
              "bookingDate": "2025-12-20",
              "startTime": "15:00",
              "endTime": "17:00",
              "customerPrice": 5500000,
              "actItems": [
                {
                  "songName": "Bài hát mới",
                  "danceTypeId": 2,
                  "durationMinutes": 6,
                  "description": "Mô tả mới",
                  "referenceLink": "https://youtube.com/watch?v=new",
                  "orderIndex": 1
                }
              ],
              "bookingExtraServiceRequests": [
                {
                  "extraServiceId": 2,
                  "quantity": 1
                }
              ],
              "goalId": 2,
              "bookingNature": "URGENT",
              "callTime": "2025-12-20T14:00:00"
            }
            ```

            **Lưu ý:** Tất cả các field đều optional, chỉ update những field được gửi.

            **Điều kiện:**
            - ✅ Chỉ owner (customer tạo booking) mới có quyền update
            - ✅ Chỉ update được khi status = `BOOKING_PENDING` và chưa thanh toán (`isPaid = false`)
            - ❌ Không thể update khi đã thanh toán hoặc đã được accept

            **Response Example:**
            ```json
            {
              "id": 123,
              "status": "BOOKING_PENDING",
              "price": 5500000,
              "suggestedPrice": 5200000,
              "customerPrice": 5500000,
              "isPaid": false,
              "paidAt": null,
              "platformFee": 916666.67,
              "providerAmount": 4400000,
              "goalId": 2,
              "goalName": "Sự kiện khai trương",
              "bookingNature": "URGENT",
              "callTime": "2025-12-20T14:00:00",
              "performanceDurationMinutes": 120,
              "actItems": [
                {
                  "id": 1,
                  "songName": "Bài hát mới",
                  "danceTypeId": 2,
                  "danceTypeName": "Hip-Hop",
                  "durationMinutes": 6,
                  "description": "Mô tả mới",
                  "referenceLink": "https://youtube.com/watch?v=new",
                  "orderIndex": 1
                }
              ],
              "totalActDurationMinutes": 6,
              "bookingExtraServices": [
                {
                  "name": "Trang điểm",
                  "price": 500000,
                  "quantity": 1
                }
              ],
              "area": {
                "id": 37,
                "city": "Hồ Chí Minh",
                "ward": "Quận 1"
              }
            }
            ```

            **Luồng sau khi update:**
            1. ✅ Hệ thống tính lại `suggestedPrice` dựa trên thông tin mới
            2. ✅ Nếu update `customerPrice`, hệ thống tính lại `providerAmount` và `platformFee`
            3. ✅ Dancer nhận notification "Booking đã được cập nhật"
            4. ✅ Dancer có thể xem lại thông tin mới (không cần xác nhận lại)

            **⚠️ Lưu ý về Auto-Cancel:**
            - Booking chưa thanh toán sẽ tự động hủy sau 2 ngày từ `createdAt`
            - Sau khi update, thời gian auto-cancel vẫn tính từ `createdAt` ban đầu (không reset)
            """)
    public ResponseEntity<BookingResponse> updateDancerBooking(
            @PathVariable Long bookingId, @Valid @RequestBody DancerBookingUpdateRequest request) {
        BookingResponse response = bookingService.updateDancerBooking(bookingId, request);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/choreographer/{bookingId}")
    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Cập nhật booking CHOREOGRAPHER (Customer)",
            description =
                    """
            **Roles:** USER (Customer - Owner của booking)

            Khách hàng cập nhật thông tin học viên, địa chỉ và mô tả của booking trước khi thanh toán.

            **Path Parameters:**
            - `bookingId`: ID của booking cần cập nhật (bắt buộc)

            **Request Body Example:**
            ```json
            {
              "location": "Phòng tập mới, 456 Đường ABC",
              "detail": "Cần choreographer dạy nhảy cho nhóm học viên trình độ trung cấp, tập luyện 2 buổi/tuần",
              "numberOfStudents": 8,
              "numberOfMaleStudents": 3,
              "numberOfFemaleStudents": 5,
              "averageAge": 22,
              "studentLevelId": 2,
              "studentGender": "BOTH",
              "customerPrice": 5500000
            }
            ```

            **Lưu ý:** Tất cả các field đều optional, chỉ update những field được gửi.

            **Điều kiện:**
            - ✅ Chỉ owner (customer tạo booking) mới có quyền update
            - ✅ Chỉ update được khi status = `BOOKING_PENDING` và chưa thanh toán (`isPaid = false`)
            - ❌ Không thể update khi đã thanh toán hoặc đã được accept
            - ✅ Chỉ cho phép update thông tin học viên, địa chỉ, mô tả và giá (không thể update training sessions, extra services, etc.)

            **Các field có thể update:**
            - `location`: Địa điểm tập luyện
            - `detail`: Mô tả chi tiết về yêu cầu booking (tối đa 2000 ký tự)
            - `numberOfStudents`: Số lượng học viên
            - `numberOfMaleStudents`: Số lượng học viên Nam
            - `numberOfFemaleStudents`: Số lượng học viên Nữ
            - `averageAge`: Độ tuổi trung bình
            - `studentLevelId`: ID trình độ học viên
            - `studentGender`: Giới tính (MALE, FEMALE, BOTH)
            - `customerPrice`: Giá customer muốn trả (VND). Khi update, hệ thống sẽ tính lại `suggestedPrice`, `platformFee` và `providerAmount`

            **Validation:**
            - `numberOfStudents` phải bằng `numberOfMaleStudents` + `numberOfFemaleStudents` (nếu cả 3 đều có)
            - `numberOfMaleStudents` và `numberOfFemaleStudents` không được < 0
            - `studentLevelId` phải tồn tại và đang active
            - `customerPrice` phải >= 0

            **Response Example:**
            ```json
            {
              "id": 123,
              "status": "BOOKING_PENDING",
              "price": 5000000,
              "suggestedPrice": 4800000,
              "customerPrice": 5000000,
              "isPaid": false,
              "paidAt": null,
              "platformFee": 833333.33,
              "providerAmount": 4000000,
              "numberOfStudents": 8,
              "numberOfMaleStudents": 3,
              "numberOfFemaleStudents": 5,
              "averageAge": 22,
              "studentLevelId": 2,
              "studentLevelName": "Trung cấp",
              "studentGender": "BOTH",
              "address": "Phòng tập mới, 456 Đường ABC",
              "detail": "Cần choreographer dạy nhảy cho nhóm học viên trình độ trung cấp, tập luyện 2 buổi/tuần",
              "trainingSessions": [...],
              "bookingExtraServices": [...],
              "choreography": {
                "id": 5,
                "choreographerName": "Nguyễn Văn A"
              },
              "customer": {
                "id": 1,
                "email": "customer@example.com"
              }
            }
            ```

            **Luồng sau khi update:**
            1. ✅ Hệ thống cập nhật các field được gửi
            2. ✅ Nếu update `customerPrice`, hệ thống tính lại `suggestedPrice` dựa trên training sessions và extra services hiện tại
            3. ✅ Nếu update `customerPrice`, hệ thống tính lại `platformFee` và `providerAmount` dựa trên giá mới
            4. ✅ Choreographer nhận notification "Booking đã được cập nhật"
            5. ✅ Choreographer có thể xem lại thông tin mới (không cần xác nhận lại)

            **⚠️ Lưu ý về Auto-Cancel:**
            - Booking chưa thanh toán sẽ tự động hủy sau 2 ngày từ `createdAt`
            - Sau khi update, thời gian auto-cancel vẫn tính từ `createdAt` ban đầu (không reset)
            """)
    public ResponseEntity<BookingResponse> updateChoreographyBooking(
            @PathVariable Long bookingId, @Valid @RequestBody ChoreographyBookingUpdateRequest request) {
        BookingResponse response = bookingService.updateChoreographyBooking(bookingId, request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{bookingId}/pay")
    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Thanh toán booking (Customer)",
            description =
                    """
            **Roles:** USER (Customer - Owner của booking)

            Khách hàng thanh toán booking (DANCER hoặc CHOREOGRAPHER) sau khi đã thỏa thuận giá với Provider.

            **Path Parameters:**
            - `bookingId`: ID của booking cần thanh toán (bắt buộc)

            **Request Body:**
            Request body không cần thiết (có thể gửi empty object `{}` hoặc không gửi body).

            **Điều kiện:**
            - ✅ Chỉ owner (customer tạo booking) mới có quyền thanh toán
            - ✅ Booking phải ở trạng thái `BOOKING_PENDING` và chưa thanh toán
            - ✅ Booking phải có `customerPrice` (nếu không gửi khi tạo, hệ thống đã tự set = suggestedPrice)
            - ✅ Số dư wallet phải đủ để thanh toán

            **Response Example:**
            ```json
            {
              "id": 123,
              "status": "BOOKING_PENDING",
              "price": 5000000,
              "suggestedPrice": 4800000,
              "customerPrice": 5000000,
              "isPaid": true,
              "paidAt": "2025-12-15T10:30:00Z",
              "platformFee": 833333.33,
              "providerAmount": 4000000,
              "goalId": 1,
              "goalName": "Sự kiện khai trương",
              "bookingNature": "STANDARD",
              "callTime": "2025-12-15T13:00:00",
              "performanceDurationMinutes": 120,
              "actItems": [
                {
                  "id": 1,
                  "songName": "Flower - Jisoo",
                  "danceTypeId": 1,
                  "danceTypeName": "K-POP",
                  "durationMinutes": 5,
                  "description": "Nhảy cover đúng MV",
                  "referenceLink": "https://youtube.com/watch?v=example",
                  "orderIndex": 1
                }
              ],
              "totalActDurationMinutes": 5,
              "bookingExtraServices": [],
              "area": {
                "id": 37,
                "city": "Hồ Chí Minh",
                "ward": "Quận 1"
              },
              "dancer": {
                "id": 16,
                "danceCrewName": "Nhóm nhảy ABC"
              },
              "customer": {
                "id": 1,
                "email": "customer@example.com"
              }
            }
            ```

            **Luồng sau khi thanh toán:**
            1. ✅ Tiền được trừ từ wallet với `customerPrice`
            2. ✅ Tạo `WalletTransaction` HOLDING
            3. ✅ Cập nhật `isPaid = true`, `paidAt = now()`
            4. ✅ Provider (Dancer/Choreographer) nhận notification "Booking đã được thanh toán"
            5. ✅ Provider có thể accept booking → Booking ACTIVATE
               - Dancer: Accept và assign crew qua POST /booking/dancer/accept
               - Choreographer: Accept qua PATCH /booking/choreographer/status?statusName=BOOKING_ACTIVATE

            **⚠️ Lưu ý về Auto-Cancel:**
            - Booking đã thanh toán nhưng chưa accept sẽ tự động hủy sau 2 ngày từ `createdAt`
            - Nếu bị auto-cancel, customer sẽ được refund 100% `customerPrice`
            - Thời gian auto-cancel tính từ `createdAt` ban đầu (không tính từ `paidAt`)

            **Lưu ý:**
            - Sau khi thanh toán, Provider có thể accept booking và chuyển sang ACTIVATE
            - Áp dụng cho cả DANCER và CHOREOGRAPHER booking
            """)
    public ResponseEntity<BookingResponse> payBooking(@PathVariable Long bookingId) {
        BookingResponse response = bookingService.payBooking(bookingId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/dancer/reject")
    @PreAuthorize("hasRole('DANCER')")
    @Operation(
            summary = "Reject booking DANCER (Provider)",
            description =
                    """
            **Roles:** DANCER (Chủ nhóm nhảy - Owner của booking)

            Dancer từ chối booking. Nếu booking đã thanh toán, sẽ refund 100% cho customer.

            **Request Body:**
            ```json
            {
              "bookingId": 123
            }
            ```

            **Điều kiện:**
            - ✅ Chỉ owner (dancer của booking) mới có quyền reject
            - ✅ Booking phải ở trạng thái `BOOKING_PENDING`
            - ✅ Có thể reject cả khi đã thanh toán (sẽ refund)

            **Response Example:**
            ```json
            {
              "id": 123,
              "status": "BOOKING_CANCELLED",
              "price": 5000000,
              "suggestedPrice": 4800000,
              "customerPrice": 5000000,
              "isPaid": false,
              "paidAt": null,
              "platformFee": 833333.33,
              "providerAmount": 4000000,
              "goalId": 1,
              "goalName": "Sự kiện khai trương",
              "bookingNature": "STANDARD",
              "callTime": "2025-12-15T13:00:00",
              "performanceDurationMinutes": 120,
              "actItems": [
                {
                  "id": 1,
                  "songName": "Flower - Jisoo",
                  "danceTypeId": 1,
                  "danceTypeName": "K-POP",
                  "durationMinutes": 5,
                  "description": "Nhảy cover đúng MV",
                  "referenceLink": "https://youtube.com/watch?v=example",
                  "orderIndex": 1
                }
              ],
              "totalActDurationMinutes": 5,
              "bookingExtraServices": [],
              "area": {
                "id": 37,
                "city": "Hồ Chí Minh",
                "ward": "Quận 1"
              },
              "dancer": {
                "id": 16,
                "danceCrewName": "Nhóm nhảy ABC"
              },
              "customer": {
                "id": 1,
                "email": "customer@example.com"
              }
            }
            ```

            **Luồng sau khi reject:**
            1. ✅ Nếu đã thanh toán (`isPaid = true`): Refund 100% cho customer
            2. ✅ Booking chuyển sang status = `CANCELLED`
            3. ✅ Customer nhận notification "Booking đã bị từ chối"
            4. ✅ Tiền được hoàn lại vào wallet (nếu đã thanh toán)

            **Lưu ý:**
            - Sau khi reject, booking không thể được khôi phục
            - Nếu booking đã thanh toán, tiền sẽ được refund 100% tự động
            """)
    public ResponseEntity<BookingResponse> rejectDancerBooking(@Valid @RequestBody DancerBookingRejectRequest request) {
        BookingResponse response = bookingService.rejectDancerBooking(request);
        return ResponseEntity.ok(response);
    }
}
