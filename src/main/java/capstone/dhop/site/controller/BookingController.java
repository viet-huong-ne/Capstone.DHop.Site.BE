package capstone.dhop.site.controller;

import static org.springframework.data.domain.PageRequest.of;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.booking.BookingConfirmCompletionRequest;
import capstone.dhop.site.dto.request.booking.ChoreographyBookingRequest;
import capstone.dhop.site.dto.request.booking.CustomerBookingConfirmPriceRequest;
import capstone.dhop.site.dto.request.booking.DancerBookingAcceptRequest;
import capstone.dhop.site.dto.request.booking.DancerBookingCreateRequest;
import capstone.dhop.site.dto.request.booking.DancerBookingPriceRequest;
import capstone.dhop.site.dto.request.booking.DancerBookingProposePriceRequest;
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
            - `BOOKING_ACCEPTED`: Chấp nhận booking (từ PENDING → ACCEPTED)
            - `BOOKING_REJECTED`: Từ chối booking (từ PENDING → REJECTED)
            - `BOOKING_ACTIVATE`: Kích hoạt booking sau khi customer thanh toán (từ ACCEPTED → ACTIVATE)
            - `BOOKING_COMPLETED`: Hoàn thành công việc (từ ACTIVATE → COMPLETED)

            **Điều kiện:**
            - Chỉ owner (biên đạo viên của booking) mới có quyền cập nhật
            - Phải tuân theo flow trạng thái hợp lệ
            - Khi accept booking, hệ thống sẽ kiểm tra booking limit

            **Response:**
            Trả về `BookingResponse` với booking đã được cập nhật trạng thái.

            **Lưu ý:** Customer sẽ nhận được notification khi trạng thái thay đổi.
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
            - Booking phải ở trạng thái PENDING
            - Chỉ owner (dancer của booking) mới có quyền accept
            - Số lượng crew phải bằng với numberOfTeamMember trong booking
            - Mỗi crew member tối đa 3 booking đang hoạt động cùng lúc (ACTIVATE, IN_PROGRESS, WORK_DONE)
            - Crew members không được trùng lịch với booking khác
            - Dancer chưa vượt quá booking limit

            **Response:**
            Trả về `BookingResponse` với booking đã được cập nhật trạng thái ACTIVATE.

            **Lưu ý:**
            - Customer sẽ nhận được notification khi booking được accept
            - Crew members được assign thông qua bảng trung gian BookingCrewAssignment
            - Nếu crew đã full 3 booking hoặc trùng lịch, hệ thống sẽ báo lỗi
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
            - Mỗi booking bao gồm: thông tin customer, lịch tập (trainingSessions), giá, trạng thái, performanceDate, etc.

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
            - **Giá:** price, basePrice, platformFee
            - **Trạng thái:** bookingStatus, statusCode, statusName
            - **Thông tin người dùng:** customer, dancer/choreography
            - **Lịch trình:** trainingSessions (cho CHOREOGRAPHER), eventDate (cho DANCER)
            - **Dịch vụ:** bookingExtraServices, crewDanceGroups
            - **Đánh giá:** bookingFeedbacks
            - **Flags:** canAcceptNewBooking, canAcceptBooking (dựa trên booking limit)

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
            - Mỗi booking bao gồm: thông tin nhóm nhảy, ngày giờ diễn (performanceDate, startTime, endTime), giá, trạng thái, etc.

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
            - `totalPrice`: Tổng giá booking (VND) - bao gồm giá training sessions + extra services + platform fee
            - `trainingSessions`: Chi tiết giá từng buổi tập
            - `extraServices`: Chi tiết giá dịch vụ thêm
            - `breakdown`: Phân tích chi tiết (nếu có)

            **Mục đích:**
            - Giúp customer biết giá trước khi quyết định tạo booking
            - So sánh giá giữa các biên đạo viên
            - Tính toán ngân sách

            **Lưu ý:** API này chỉ tính giá, không tạo booking. Để tạo booking thực tế, sử dụng POST /booking/choreographer.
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
            Gửi `DancerBookingPriceRequest` với đầy đủ thông tin booking:
            - `dancerId`: ID nhóm nhảy (bắt buộc)
            - `bookingDate`: Ngày diễn (yyyy-MM-dd) (bắt buộc)
            - `startTime`, `endTime`: Giờ bắt đầu và kết thúc (HH:mm) (bắt buộc)
            - `numberOfPeople`: Số lượng thành viên (bắt buộc) - Dùng để tính tiền: (giá/người/giờ × số người × số giờ)
            - `bookingExtraServiceRequests`: Danh sách dịch vụ thêm (optional)
            - `bookingNature`: STANDARD hoặc URGENT (optional)

            **Response:**
            Trả về `TotalPriceResponse` với:
            - `totalPrice`: Tổng giá booking (VND) - bao gồm giá base + extra services + platform fee
            - `breakdown`: Phân tích chi tiết (nếu có)

            **Mục đích:**
            - Giúp customer biết giá trước khi quyết định tạo booking
            - So sánh giá giữa các nhóm nhảy
            - Tính toán ngân sách

            **Lưu ý:** API này chỉ tính giá, không tạo booking. Để tạo booking thực tế, sử dụng POST /booking/dancers.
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
              - Mỗi session cần: `durationMinutes` (tối thiểu 30 phút), `scheduledTime` (format: yyyy-MM-ddTHH:mm:ss)
            - `goalId`: ID mục tiêu booking (lấy từ GET /booking-goals/active?providerType=CHOREOGRAPHER)
            - `numberOfStudents`: Số lượng học viên
            - `studentLevelId`: ID trình độ học viên (lấy từ GET /student-levels/active)
            - `studentGender`: Giới tính học viên (MALE, FEMALE, BOTH)
            - `bookingExtraServiceRequests`: Danh sách dịch vụ thêm (optional)
            - `bookingNature`: STANDARD hoặc URGENT (optional)

            **Response:**
            Trả về `BookingResponse` với booking vừa tạo:
            - Status = `BOOKING_PENDING` (chờ biên đạo accept/reject)
            - `performanceDate`: Ngày diễn (từ training session đầu tiên)
            - `trainingSessions`: Danh sách các buổi tập đã tạo
            - `price`: Tổng giá booking

            **Luồng sau khi tạo:**
            1. ✅ Booking được tạo với status = PENDING
            2. ✅ Biên đạo viên nhận notification "Có booking mới"
            3. ✅ Biên đạo viên có thể accept/reject qua PATCH /booking/choreographer/status
            4. ✅ Customer thanh toán → Booking chuyển sang ACTIVATE
            5. ✅ Biên đạo thực hiện các buổi tập
            6. ✅ Customer xác nhận hoàn thành → Booking COMPLETED

            **Validation:**
            - Training sessions không được trùng lịch với booking khác của biên đạo
            - ScheduledTime phải trong tương lai
            - Nếu bookingNature = URGENT: buổi tập đầu tiên phải sau 16-48 giờ
            - Nếu bookingNature = STANDARD: buổi tập đầu tiên phải sau 1 tuần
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
              "expectedPrice": 5000000,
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
            - `actItems` (bắt buộc): Danh sách các tiết mục (ít nhất 1 item)
            - `expectedPrice` (optional): Giá mong muốn của bạn (VND). Nếu không gửi, hệ thống sẽ tự tính giá sàn.

            **Price Negotiation Flow:**
            1. Hệ thống tự động tính `calculatedPrice` (giá sàn) dựa trên:
               - Giá của dancer (pricePerPersonPerHour)
               - Số lượng người (numberOfPeople)
               - Thời lượng (durationHours)
               - Dịch vụ thêm (extra services)
               - Phụ phí URGENT (nếu có)
            
            2. Nếu bạn gửi `expectedPrice`:
               - Hệ thống sẽ dùng `expectedPrice` làm giá ban đầu
               - Tiền sẽ được trừ từ wallet với giá này (HOLDING)
            
            3. Nếu bạn không gửi `expectedPrice`:
               - Hệ thống sẽ dùng `calculatedPrice` làm giá ban đầu
               - Tiền sẽ được trừ từ wallet với giá này (HOLDING)
            
            4. Provider (nhóm nhảy) xem booking và có thể:
               - Chấp nhận giá hiện tại
               - Đề xuất giá khác qua API `POST /booking/dancers/propose-price`
            
            5. Bạn sẽ nhận notification nếu provider đề xuất giá mới
            
            6. Bạn có thể:
               - Chấp nhận giá của provider (ACCEPT_PROPOSED)
               - Giữ giá cũ (KEEP_ORIGINAL)
               - Qua API `POST /booking/confirm-price`
            
            7. Nếu giá thay đổi, hệ thống tự động refund/charge lại wallet

            **Response Example:**
            ```json
            {
              "id": 123,
              "status": "BOOKING_PENDING",
              "price": 5000000,
              "calculatedPrice": 4800000,
              "expectedPrice": 5000000,
              "proposedPrice": null,
              "finalPrice": null,
              "basePrice": 5000000,
              "platformFee": 1000000,
              "providerAmount": 4000000,
              "actItems": [...],
              "totalActDurationMinutes": 9
            }
            ```

            **Luồng sau khi tạo:**
            1. ✅ Booking được tạo với status = PENDING
            2. ✅ Tiền được trừ từ wallet (HOLDING) với giá ban đầu
            3. ✅ Nhóm nhảy nhận notification "Có booking mới"
            4. ✅ Nhóm nhảy có thể đề xuất giá khác (nếu muốn)
            5. ✅ Bạn xác nhận giá cuối cùng
            6. ✅ Nhóm nhảy accept và assign crew → Booking ACTIVATE
            7. ✅ Nhóm nhảy thực hiện show
            8. ✅ Bạn xác nhận hoàn thành → Booking COMPLETED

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
            2. ✅ Provider (nhóm nhảy/biên đạo) nhận notification "Booking đã bị hủy"
            3. ✅ Nếu đã thanh toán, sẽ được refund (nếu có logic refund)

            **Lưu ý:**
            - Sau khi hủy, booking không thể được khôi phục
            - Nếu muốn đặt lại, customer cần tạo booking mới
            - Provider sẽ thấy booking này trong danh sách với status CANCELLED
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
            2. ✅ Rating và comment được lưu
            3. ✅ Provider nhận notification "Booking đã hoàn thành" kèm feedback
            4. ✅ Provider có thể xem feedback trong profile
            5. ✅ Hệ thống tính toán rating trung bình cho provider

            **Lưu ý:**
            - Sau khi xác nhận, booking không thể chỉnh sửa feedback
            - Rating và comment sẽ hiển thị công khai trên profile của provider
            - Provider sẽ nhận được payout (nếu có logic payout)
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

    @PostMapping("/dancers/propose-price")
    @PreAuthorize("hasRole('DANCER')")
    @Operation(
            summary = "Provider đề xuất giá cho booking",
            description =
                    """
            **Roles:** DANCER (Chủ nhóm nhảy - Owner của booking)

            Provider xem booking với `calculatedPrice` (giá sàn tự động) và `expectedPrice` (giá customer muốn), 
            sau đó đề xuất giá của mình (`proposedPrice`).

            **Request Body Example:**
            ```json
            {
              "bookingId": 123,
              "proposedPrice": 5500000
            }
            ```

            **Các trường:**
            - `bookingId` (bắt buộc): ID của booking cần đề xuất giá
            - `proposedPrice` (bắt buộc): Giá bạn muốn đề xuất (VND, phải > 0)
              - Đây là giá tổng mà customer sẽ phải trả (đã bao gồm platform fee)
              - Customer sẽ xem giá này và có thể chấp nhận hoặc giữ giá cũ

            **Điều kiện:**
            - ✅ Booking phải ở trạng thái `BOOKING_PENDING`
            - ✅ Chỉ owner (dancer của booking) mới có quyền propose
            - ✅ `proposedPrice` phải > 0

            **Response Example:**
            ```json
            {
              "id": 123,
              "status": "BOOKING_PENDING",
              "calculatedPrice": 4800000,
              "expectedPrice": 5000000,
              "proposedPrice": 5500000,
              "finalPrice": null,
              "price": 5000000
            }
            ```

            **Luồng sau khi đề xuất:**
            1. ✅ `proposedPrice` được lưu vào booking
            2. ✅ Customer nhận notification "Provider đã đề xuất giá mới"
            3. ✅ Customer có thể:
               - Chấp nhận giá của bạn (ACCEPT_PROPOSED) → `finalPrice = proposedPrice`
               - Giữ giá cũ (KEEP_ORIGINAL) → `finalPrice = expectedPrice` hoặc `calculatedPrice`
            4. ✅ Nếu customer chấp nhận, hệ thống tự động refund/charge lại wallet

            **Lưu ý:**
            - Bạn có thể đề xuất giá cao hơn hoặc thấp hơn giá customer muốn
            - Customer sẽ quyết định cuối cùng qua API `POST /booking/confirm-price`
            """)
    public ResponseEntity<BookingResponse> proposePriceForBooking(
            @Valid @RequestBody DancerBookingProposePriceRequest request) {
        BookingResponse response = bookingService.proposePriceForBooking(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/confirm-price")
    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Customer xác nhận giá cuối cùng cho booking",
            description =
                    """
            **Roles:** USER (Customer - Owner của booking)

            Sau khi provider đề xuất giá (`proposedPrice`), bạn có thể chọn:
            - Chấp nhận giá của provider (ACCEPT_PROPOSED)
            - Giữ giá cũ (KEEP_ORIGINAL)

            **Request Body Example:**
            ```json
            {
              "bookingId": 123,
              "priceChoice": "ACCEPT_PROPOSED"
            }
            ```

            **Các trường:**
            - `bookingId` (bắt buộc): ID của booking cần xác nhận giá
            - `priceChoice` (bắt buộc): Lựa chọn giá cuối cùng
              - `"ACCEPT_PROPOSED"`: Chấp nhận giá của provider (`proposedPrice`)
              - `"KEEP_ORIGINAL"`: Giữ giá cũ (`expectedPrice` hoặc `calculatedPrice`)

            **Điều kiện:**
            - ✅ Booking phải ở trạng thái `BOOKING_PENDING`
            - ✅ Chỉ owner (customer của booking) mới có quyền confirm
            - ✅ Nếu chọn `ACCEPT_PROPOSED`, booking phải có `proposedPrice` (provider đã đề xuất)

            **Response Example:**
            ```json
            {
              "id": 123,
              "status": "BOOKING_PENDING",
              "calculatedPrice": 4800000,
              "expectedPrice": 5000000,
              "proposedPrice": 5500000,
              "finalPrice": 5500000,
              "price": 5500000,
              "basePrice": 5500000,
              "platformFee": 1100000,
              "providerAmount": 4400000
            }
            ```

            **Luồng xử lý:**
            1. Hệ thống xác định `finalPrice` dựa trên `priceChoice`:
               - Nếu `ACCEPT_PROPOSED`: `finalPrice = proposedPrice`
               - Nếu `KEEP_ORIGINAL`: `finalPrice = expectedPrice` (nếu có) hoặc `calculatedPrice`
            
            2. So sánh `finalPrice` với giá ban đầu (`price`):
               - Nếu `finalPrice > price`: Trừ thêm tiền từ wallet
               - Nếu `finalPrice < price`: Hoàn lại tiền vào wallet
               - Nếu `finalPrice = price`: Không thay đổi
            
            3. Cập nhật booking với `finalPrice` và tính lại `platformFee`, `providerAmount`
            
            4. Provider nhận notification "Customer đã xác nhận giá"

            **Ví dụ:**
            - Giá ban đầu: 5,000,000 VNĐ (đã trừ từ wallet)
            - Provider đề xuất: 5,500,000 VNĐ
            - Bạn chọn `ACCEPT_PROPOSED`:
              - Hệ thống trừ thêm 500,000 VNĐ từ wallet
              - `finalPrice = 5,500,000 VNĐ`
            
            - Hoặc bạn chọn `KEEP_ORIGINAL`:
              - Không thay đổi gì
              - `finalPrice = 5,000,000 VNĐ`

            **Lưu ý:**
            - Sau khi xác nhận giá, booking vẫn ở trạng thái PENDING
            - Provider vẫn cần accept và assign crew để booking chuyển sang ACTIVATE
            - Nếu wallet không đủ tiền để trả thêm, API sẽ báo lỗi `INSUFFICIENT_BALLANCE`
            """)
    public ResponseEntity<BookingResponse> confirmPriceForBooking(
            @Valid @RequestBody CustomerBookingConfirmPriceRequest request) {
        BookingResponse response = bookingService.confirmPriceForBooking(request);
        return ResponseEntity.ok(response);
    }
}
