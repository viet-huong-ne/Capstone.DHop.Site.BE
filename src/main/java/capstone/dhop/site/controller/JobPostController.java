package capstone.dhop.site.controller;

import static org.springframework.data.domain.PageRequest.of;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.booking.*;
import capstone.dhop.site.dto.request.booking.ChoreographerJobPostCreateRequest;
import capstone.dhop.site.dto.request.booking.ChoreographerJobPostUpdateRequest;
import capstone.dhop.site.dto.request.booking.DancerJobPostCreateRequest;
import capstone.dhop.site.dto.request.booking.DancerJobPostUpdateRequest;
import capstone.dhop.site.dto.response.booking.*;
import capstone.dhop.site.dto.response.booking.AcceptApplicationResponse;
import capstone.dhop.site.service.interfaces.JobPostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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
 * Controller quản lý Job Posting flow.
 *
 * <h3>Luồng hoạt động:</h3>
 * <ol>
 *   <li>Customer tạo Job Post với thông tin công việc cần thuê dancer/choreographer</li>
 *   <li>Provider (dancer/choreographer) xem danh sách job đang mở và apply</li>
 *   <li>Customer nhận notification, xem danh sách ứng viên</li>
 *   <li>Customer chọn ứng viên phù hợp → Tạo Booking PENDING</li>
 *   <li>Customer thanh toán → Booking ACTIVATE → Xóa tất cả applications</li>
 * </ol>
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/job-posts")
@Tag(name = "Job Post Controller", description = "API quản lý đăng việc và ứng tuyển")
class JobPostController {

    private final JobPostService jobPostService;

    // ==================== CUSTOMER APIs ====================

    @PostMapping("/dancers")
    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Tạo Job Post mới cho DANCER (Nhóm nhảy)",
            description =
                    """
            **Roles:** USER (Customer tạo job)

            Customer tạo công việc cần thuê nhóm nhảy biểu diễn.

            **Request Body:**
            - `title`: Tiêu đề công việc (bắt buộc)
            - `description`: Mô tả chi tiết
            - `expectedPrice`: Giá đề xuất (VND, bắt buộc)
            - `eventDate`: Ngày diễn ra sự kiện (YYYY-MM-DD)
            - `startTime`: Giờ bắt đầu (HH:mm:ss)
            - `endTime`: Giờ kết thúc (HH:mm:ss)
            - `areaId`: ID khu vực (lấy từ GET /areas)
            - `locationText`: Địa chỉ chi tiết
            - `danceTypeIds`: Danh sách ID thể loại nhảy (lấy từ GET /dance-types), ví dụ: [1, 2, 3]
            - `goalId`: ID mục tiêu booking (lấy từ GET /booking-goals/active?providerType=DANCER)
            - `numberOfPeople`: Số lượng thành viên cần thuê
            - `performanceDurationMinutes`: Thời lượng biểu diễn (phút)
            - `desiredSongLinks`: Danh sách link bài hát mong muốn

            **Response:**
            Trả về `DancerJobPostResponse` với các field:
            - Thông tin cơ bản: id, title, description, expectedPrice
            - Lịch trình: eventDate, startTime, endTime
            - Địa điểm: area, locationText
            - Thể loại nhảy: danceTypeIds, danceTypeNames
            - Trạng thái: status (OPEN), expiresAt, applicationCount
            - Metadata: canApply, alreadyApplied (cho provider)

            **Lưu ý:**
            - Job post sẽ có status = OPEN sau khi tạo
            - Mặc định expiresAt = 7 ngày nếu không set
            - bookingType mặc định = "STANDARD_BOOKING"
            """)
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Tạo job post thành công"),
        @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ"),
        @ApiResponse(responseCode = "401", description = "Chưa xác thực")
    })
    public ResponseEntity<ResponseData> createDancerJobPost(@Valid @RequestBody DancerJobPostCreateRequest request) {
        DancerJobPostResponse response = jobPostService.createDancerJobPostV2(request);
        return ResponseEntity.status(201)
                .body(ResponseData.builder()
                        .code(201)
                        .message("Tạo công việc thành công")
                        .result(response)
                        .build());
    }

    @PostMapping("/choreographers")
    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Tạo Job Post mới cho CHOREOGRAPHER (Biên đạo)",
            description =
                    """
            **Roles:** USER (Customer tạo job)

            Customer tạo công việc cần thuê biên đạo dạy nhảy.

            **Request Body:**
            - `title`: Tiêu đề công việc (bắt buộc)
            - `description`: Mô tả chi tiết
            - `expectedPrice`: Giá đề xuất (VND, bắt buộc)
            - `numberOfSessions`: Số buổi tập
            - `sessionDurationMinutes`: Thời lượng mỗi buổi (phút)
            - `areaId`: ID khu vực (lấy từ GET /areas)
            - `locationText`: Địa chỉ chi tiết
            - `danceTypeIds`: Danh sách ID thể loại nhảy (lấy từ GET /dance-types), ví dụ: [1, 2]
            - `goalId`: ID mục tiêu booking (lấy từ GET /booking-goals/active?providerType=CHOREOGRAPHER)
            - `numberOfStudents`: Số lượng học viên
            - `averageAge`: Độ tuổi trung bình
            - `studentLevelId`: ID trình độ học viên (lấy từ GET /student-levels/active)
            - `studentGender`: Giới tính học viên (MALE, FEMALE, BOTH)

            **Response:**
            Trả về `ChoreographerJobPostResponse` với các field:
            - Thông tin cơ bản: id, title, description, expectedPrice
            - Lịch trình: numberOfSessions, sessionDurationMinutes
            - Địa điểm: area, locationText
            - Thể loại nhảy: danceTypeIds, danceTypeNames
            - Thông tin học viên: numberOfStudents, averageAge, studentLevelId, studentLevelName
            - Mục tiêu: goalId, goalName, goalDescription
            - Trạng thái: status (OPEN), expiresAt, applicationCount

            **Lưu ý:**
            - Job post sẽ có status = OPEN sau khi tạo
            - Mặc định expiresAt = 7 ngày nếu không set
            - CHOREOGRAPHER job post không có eventDate/startTime/endTime cố định
            """)
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Tạo job post thành công"),
        @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ"),
        @ApiResponse(responseCode = "401", description = "Chưa xác thực")
    })
    public ResponseEntity<ResponseData> createChoreographerJobPost(
            @Valid @RequestBody ChoreographerJobPostCreateRequest request) {
        ChoreographerJobPostResponse response = jobPostService.createChoreographerJobPostV2(request);
        return ResponseEntity.status(201)
                .body(ResponseData.builder()
                        .code(201)
                        .message("Tạo công việc thành công")
                        .result(response)
                        .build());
    }

    @PutMapping("/dancers/{jobPostId}")
    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Cập nhật Job Post DANCER",
            description =
                    """
            **Roles:** USER (Owner job post)

            Customer cập nhật thông tin job post DANCER (chỉ khi status = OPEN).

            **Request Body:**
            Tất cả các field giống như POST /dancers, nhưng tất cả đều optional.
            Chỉ cần gửi các field muốn cập nhật.

            **Response:**
            Trả về `DancerJobPostResponse` với thông tin đã được cập nhật.

            **Lưu ý:**
            - Chỉ owner mới có quyền cập nhật
            - Chỉ có thể cập nhật khi status = OPEN
            - Các field không gửi sẽ giữ nguyên giá trị cũ
            """)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Cập nhật thành công"),
        @ApiResponse(responseCode = "400", description = "Status không hợp lệ hoặc dữ liệu không hợp lệ"),
        @ApiResponse(responseCode = "403", description = "Không có quyền"),
        @ApiResponse(responseCode = "404", description = "Không tìm thấy job post")
    })
    public ResponseEntity<ResponseData> updateDancerJobPost(
            @Parameter(description = "ID của job post", example = "1") @PathVariable Long jobPostId,
            @Valid @RequestBody DancerJobPostUpdateRequest request) {
        DancerJobPostResponse response = jobPostService.updateDancerJobPostV2(jobPostId, request);
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Cập nhật công việc thành công")
                .result(response)
                .build());
    }

    @PutMapping("/choreographers/{jobPostId}")
    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Cập nhật Job Post CHOREOGRAPHER",
            description =
                    """
            **Roles:** USER (Owner job post)

            Customer cập nhật thông tin job post CHOREOGRAPHER (chỉ khi status = OPEN).

            **Request Body:**
            Tất cả các field giống như POST /choreographers, nhưng tất cả đều optional.
            Chỉ cần gửi các field muốn cập nhật.

            **Response:**
            Trả về `ChoreographerJobPostResponse` với thông tin đã được cập nhật.

            **Lưu ý:**
            - Chỉ owner mới có quyền cập nhật
            - Chỉ có thể cập nhật khi status = OPEN
            - Các field không gửi sẽ giữ nguyên giá trị cũ
            """)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Cập nhật thành công"),
        @ApiResponse(responseCode = "400", description = "Status không hợp lệ hoặc dữ liệu không hợp lệ"),
        @ApiResponse(responseCode = "403", description = "Không có quyền"),
        @ApiResponse(responseCode = "404", description = "Không tìm thấy job post")
    })
    public ResponseEntity<ResponseData> updateChoreographerJobPost(
            @Parameter(description = "ID của job post", example = "1") @PathVariable Long jobPostId,
            @Valid @RequestBody ChoreographerJobPostUpdateRequest request) {
        ChoreographerJobPostResponse response = jobPostService.updateChoreographerJobPostV2(jobPostId, request);
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Cập nhật công việc thành công")
                .result(response)
                .build());
    }

    @DeleteMapping("/{jobPostId}")
    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Xóa/Hủy Job Post",
            description =
                    """
            **Roles:** USER (Owner job post)

            Khách hàng xóa/hủy tin đăng công việc của mình.

            **Hành động:**
            - Chuyển status từ OPEN → DELETED_BY_CUSTOMER
            - Tin đăng sẽ không còn hiển thị trong danh sách công việc mở
            - Tất cả ứng viên đã apply sẽ được thông báo

            **Lưu ý:**
            - Chỉ owner mới có quyền xóa
            - Chỉ có thể xóa khi status = OPEN
            - Tin đăng không bị xóa khỏi database, chỉ đổi trạng thái
            - Có thể filter theo status DELETED_BY_CUSTOMER để xem lịch sử

            **Trạng thái sau khi xóa:**
            - Status: DELETED_BY_CUSTOMER (rõ ràng hơn CANCELLED, dễ phân biệt với booking cancellation)
            """)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Xóa thành công"),
        @ApiResponse(responseCode = "400", description = "Không thể xóa (status không phải OPEN)"),
        @ApiResponse(responseCode = "403", description = "Không có quyền"),
        @ApiResponse(responseCode = "404", description = "Không tìm thấy job post")
    })
    public ResponseEntity<ResponseData> cancelJobPost(
            @Parameter(description = "ID của job post", example = "1") @PathVariable Long jobPostId) {
        JobPostResponse response = jobPostService.cancelJobPost(jobPostId);
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Đã xóa tin đăng thành công")
                .result(response)
                .build());
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Lấy danh sách Job Post của tôi (Customer)",
            description =
                    """
            **Roles:** USER (Customer)

            Lấy danh sách các Job Post mà customer hiện tại đã tạo.

            **Filter:**
            - `status`: OPEN, CLOSED, DELETED_BY_CUSTOMER, EXPIRED
              - OPEN: Tin đăng đang mở, nhận ứng tuyển
              - CLOSED: Tin đăng đã đóng (có thể đã accept application)
              - DELETED_BY_CUSTOMER: Tin đăng đã bị khách hàng xóa/hủy
              - EXPIRED: Tin đăng đã hết hạn

            **Pagination:**
            - `pageNo`: Số trang (bắt đầu từ 1)
            - `pageSize`: Số items mỗi trang
            - `sortBy`: Field để sort (vd: `createdAt,DESC`)
            """)
    public ResponseEntity<ResponseData> getMyJobPosts(
            @Parameter(description = "Filter theo status", example = "OPEN") @RequestParam(required = false)
                    String status,
            @Parameter(description = "Số trang", example = "1") @RequestParam(defaultValue = "1") int pageNo,
            @Parameter(description = "Số items mỗi trang", example = "10") @RequestParam(defaultValue = "10")
                    int pageSize,
            @Parameter(description = "Sort by field", example = "createdAt,DESC") @RequestParam(required = false)
                    String sortBy) {
        Pageable pageable = createPageable(pageNo, pageSize, sortBy);
        JobPostPageResponse response = jobPostService.getMyJobPosts(status, pageable);
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Thành công")
                .result(response)
                .build());
    }

    @GetMapping("/{jobPostId}/applications")
    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Lấy danh sách ứng viên của Job Post",
            description =
                    """
            **Roles:** USER (Owner job post)

            Lấy danh sách tất cả applications cho một Job Post.

            **Response bao gồm:**
            - Thông tin user của ứng viên
            - Profile dancer/choreographer
            - Giá đề xuất của ứng viên
            - Cover note
            - Trạng thái application
            """)
    public ResponseEntity<ResponseData> getJobPostApplications(
            @Parameter(description = "ID của job post", example = "1") @PathVariable Long jobPostId) {
        List<JobApplicationResponse> response = jobPostService.getJobPostApplications(jobPostId);
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Thành công")
                .result(response)
                .build());
    }

    @GetMapping("/{jobPostId}/applications/{applicationId}")
    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Xem chi tiết một application (Customer owner)",
            description =
                    """
            **Roles:** USER (Owner job post)

            Customer xem chi tiết một application cụ thể thuộc job post của mình (bao gồm profile provider).
            """)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Thành công"),
        @ApiResponse(responseCode = "403", description = "Không có quyền"),
        @ApiResponse(responseCode = "404", description = "Không tìm thấy")
    })
    public ResponseEntity<ResponseData> getJobPostApplicationDetail(
            @Parameter(description = "ID của job post", example = "1") @PathVariable Long jobPostId,
            @Parameter(description = "ID của application", example = "10") @PathVariable Long applicationId) {
        JobApplicationResponse response = jobPostService.getApplicationForCustomer(jobPostId, applicationId);
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Thành công")
                .result(response)
                .build());
    }

    @PostMapping("/{jobPostId}/applications/{applicationId}/accept")
    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Chấp nhận ứng viên",
            description =
                    """
            **Roles:** USER (Owner job post)

            Customer chọn một ứng viên cho Job Post.

            **Request Body (Optional - có thể bỏ qua để backward compatible):**
            ```json
            {
              "useProposedPrice": false
            }
            ```
            
            **Field:**
            - `useProposedPrice` (Boolean, optional, nullable):
              - `true`: Sử dụng giá đề xuất của biên đạo/choreographer (proposedPrice). 
                - Nếu biên đạo đã đề xuất giá → dùng `proposedPrice`
                - Nếu biên đạo không đề xuất giá (proposedPrice = null) → fallback về `expectedPrice` (giá gốc)
              - `false`: Giữ nguyên giá gốc của job post (expectedPrice), bỏ qua giá đề xuất nếu có.
              - `null` hoặc không truyền body: Mặc định giữ nguyên giá gốc (backward compatible với code cũ).

            **Ví dụ cụ thể:**
            
            *Trường hợp 1: Job post 800k, biên đạo đề xuất 900k*
            - Request: `{"useProposedPrice": false}` → Booking tạo với giá **800k** (giữ nguyên giá gốc)
            - Request: `{"useProposedPrice": true}` → Booking tạo với giá **900k** (chấp nhận giá đề xuất)
            - Request: `null` hoặc không gửi body → Booking tạo với giá **800k** (mặc định)
            
            *Trường hợp 2: Job post 800k, biên đạo không đề xuất giá (proposedPrice = null)*
            - Request: `{"useProposedPrice": false}` → Booking tạo với giá **800k**
            - Request: `{"useProposedPrice": true}` → Booking tạo với giá **800k** (fallback vì không có proposedPrice)
            - Request: `null` hoặc không gửi body → Booking tạo với giá **800k**
            
            **Lưu ý quan trọng:**
            - Request body là **optional**, có thể gửi `null` hoặc không gửi body để tương thích với code cũ
            - Áp dụng cho cả **DANCER** và **CHOREOGRAPHER** job posts
            - Giá cuối cùng sẽ được hiển thị trong response booking để FE có thể verify

            **🔄 Luồng xử lý sau khi chấp nhận:**
            
            **Bước 1: Tính giá (Price Calculation)**
            1. ✅ Xác định `effectivePrice` dựa trên `useProposedPrice`:
               - `true` → Dùng proposedPrice (fallback expectedPrice nếu null)
               - `false/null` → Dùng expectedPrice (giá gốc)
            2. ✅ Tính platform fee: `platformFee = effectivePrice × 20%`
            3. ✅ Tính provider amount: `basePrice = effectivePrice - platformFee = effectivePrice × 80%`
            
            **Bước 2: Kiểm tra & Giữ tiền (Payment Hold)**
            4. ✅ Kiểm tra số dư ví customer >= effectivePrice
            5. ✅ Trừ tiền từ ví: `wallet.balance -= effectivePrice`
            6. ✅ Set payment status: `isPaid = true`, `paidAt = now()`
            7. ✅ Tạo WalletTransaction type = HOLDING
            
            **Bước 3: Tạo Booking & Notification**
            8. ✅ Tạo Booking với status = PENDING, lưu tất cả field giá
            9. ✅ Application status → ACCEPTED
            10. ✅ Job Post status → CLOSED
            11. ✅ Provider nhận notification "Bạn đã được chọn"
            
            **⚠️ LƯU Ý QUAN TRỌNG CHO FE:**
            - ❌ **Customer KHÔNG CẦN thanh toán thêm** (khác booking trực tiếp)
            - ✅ **Tiền đã được hold ngay** khi accept application
            - ✅ **Provider chỉ cần kích hoạt** để bắt đầu công việc
            - ✅ **Booking đã PAID** (`isPaid = true`) ngay từ đầu

            **Đối với Job Post loại DANCER:**
            - Booking được tạo với các ràng buộc thời gian tương tự luồng đặt trực tiếp:
              - Ngày/giờ diễn (eventDate + startTime) không được trong quá khứ
              - `endTime` phải sau `startTime` (có thể qua ngày hôm sau)
              - Tổng thời lượng show (`endTime - startTime`) không được vượt quá 5 tiếng
            - Hệ thống kiểm tra dancer & crew:
              - Dancer không ở trạng thái unavailable trong ngày diễn
              - Đủ số lượng crew chưa full 3 booking đang hoạt động
              - Đủ crew rảnh trong khung giờ show, nếu không việc chấp nhận sẽ bị từ chối với các lỗi:
                - `USER_UNAVAILABLE_ON_DATE`
                - `CREW_MEMBERS_INSUFFICIENT_WITH_USER_DEMAND`
                - `INSUFFICIENT_AVAILABLE_CREW_MEMBERS`

            **💡 Hướng dẫn FE hiển thị thông tin giá:**
            
            ```typescript
            // Response từ API
            const booking = response.result.booking;
            
            // Hiển thị cho Customer
            "Tổng thanh toán: {booking.price} VNĐ"           // 900,000 VNĐ
            "Phí nền tảng (20%): {booking.platformFee} VNĐ"  // 180,000 VNĐ
            "Trạng thái: Đã thanh toán"                      // isPaid = true
            "Thời gian: {booking.paidAt}"                     // 2025-01-10 10:30
            
            // Hiển thị cho Provider
            "Tổng booking: {booking.price} VNĐ"              // 900,000 VNĐ
            "Bạn sẽ nhận: {booking.basePrice} VNĐ"           // 720,000 VNĐ (80%)
            "Phí nền tảng: {booking.platformFee} VNĐ"        // 180,000 VNĐ (20%)
            "Trạng thái: Đã thanh toán, chờ bạn kích hoạt"   // isPaid = true
            ```
            
            **🎯 Business Rules:**
            - Chỉ có thể chấp nhận 1 ứng viên
            - Không có bước thanh toán tách riêng: tiền đã được hold khi chấp nhận
            - Khi provider kích hoạt/hoàn thành, hệ thống payout từ khoản hold
            - Các application khác vẫn tồn tại để xem lịch sử (job post đóng)
            - Job post status = CLOSED ngay sau khi accept (không thể reopen)

            **Response Example:**
            ```json
            {
              "code": 200,
              "message": "Đã chọn ứng viên",
              "result": {
                "message": "Đã chọn ứng viên. Hệ thống đã giữ tiền, chờ provider kích hoạt.",
                "booking": {
                  "id": 123,
                  "status": "BOOKING_PENDING",
                  
                  "price": 900000,
                  "basePrice": 720000,
                  "platformFee": 180000,
                  "suggestedPrice": 900000,
                  "customerPrice": 900000,
                  "isPaid": true,
                  "paidAt": "2025-01-10T10:30:00Z",
                  
                  "dancer": { "id": 16, "danceCrewName": "Nhóm ABC" },
                  "customer": { "id": 1, "email": "customer@example.com" },
                  "area": { "id": 37, "city": "Hồ Chí Minh" },
                  ... other booking fields ...
                }
              }
            }
            ```
            
            **📊 PRICING FIELDS - Giải thích chi tiết cho FE:**
            
            Hệ thống tính giá theo mô hình **20/80 split** (giống booking trực tiếp):
            
            | Field | Giá trị | Mô tả | Công thức |
            |-------|---------|-------|-----------|
            | **`price`** | 900,000 | 💰 Tổng tiền customer phải trả (100%) | `effectivePrice` |
            | **`platformFee`** | 180,000 | 🏦 Phí nền tảng (20%) | `price × 20%` |
            | **`basePrice`** | 720,000 | 👤 Tiền provider thực nhận (80%) | `price - platformFee` |
            | **`suggestedPrice`** | 900,000 | 💡 Giá gợi ý = effectivePrice | Từ job post |
            | **`customerPrice`** | 900,000 | 🎯 Giá customer đã chọn | = effectivePrice |
            | **`providerAmount`** | 720,000 | 💵 Alias của basePrice (trong response) | = basePrice |
            
            **🔑 effectivePrice là gì?**
            - Nếu `useProposedPrice = true`: effectivePrice = proposedPrice (hoặc expectedPrice nếu không có proposedPrice)
            - Nếu `useProposedPrice = false/null`: effectivePrice = expectedPrice (giá gốc job post)
            
            **💳 Payment Status:**
            - **`isPaid`**: `true` - Tiền đã được hold ngay khi accept (khác booking trực tiếp)
            - **`paidAt`**: Thời điểm accept application = thời điểm thanh toán
            
            **📝 Ví dụ tính toán cụ thể:**
            
            *Scenario 1: Job post 800k, Provider đề xuất 900k, Customer chọn `useProposedPrice = true`*
            ```
            effectivePrice = 900,000 VNĐ (chấp nhận giá đề xuất)
            ├─ price (100%)        = 900,000 VNĐ ← Customer trả
            ├─ platformFee (20%)   = 180,000 VNĐ ← Hệ thống thu
            └─ basePrice (80%)     = 720,000 VNĐ ← Provider nhận
            ```
            
            *Scenario 2: Job post 800k, Provider đề xuất 900k, Customer chọn `useProposedPrice = false`*
            ```
            effectivePrice = 800,000 VNĐ (giữ giá gốc)
            ├─ price (100%)        = 800,000 VNĐ ← Customer trả
            ├─ platformFee (20%)   = 160,000 VNĐ ← Hệ thống thu
            └─ basePrice (80%)     = 640,000 VNĐ ← Provider nhận
            ```
            
            **✅ Response Fields Summary:**
            - `booking.status`: Luôn là `BOOKING_PENDING` sau khi accept
            - `booking.isPaid`: Luôn là `true` (tiền đã hold ngay)
            - Tất cả field giá được tính tự động, FE chỉ cần hiển thị
            - Provider amount = basePrice = 80% của price
            
            **Error Codes có thể xảy ra:**
            - `400`: 
              - `JOB_APPLICATION_ALREADY_ACCEPTED`: Đã có ứng viên khác được chọn
              - `JOB_POST_NOT_OPEN`: Job post không ở trạng thái OPEN
              - `JOB_APPLICATION_INVALID_STATUS`: Application không ở trạng thái APPLIED
              - `INSUFFICIENT_BALLANCE`: Số dư ví không đủ để giữ tiền
              - `USER_UNAVAILABLE_ON_DATE`: (DANCER only) Dancer không available trong ngày diễn
              - `CREW_MEMBERS_INSUFFICIENT_WITH_USER_DEMAND`: (DANCER only) Không đủ crew
              - `INSUFFICIENT_AVAILABLE_CREW_MEMBERS`: (DANCER only) Không đủ crew available
            - `403`: `ACCESS_DENIED_`: Không phải owner của job post
            - `404`: 
              - `JOB_POST_NOT_FOUND`: Không tìm thấy job post
              - `JOB_APPLICATION_NOT_FOUND`: Không tìm thấy application
            """)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Chấp nhận thành công"),
        @ApiResponse(responseCode = "400", description = "Đã có ứng viên được chọn / Status không hợp lệ / Số dư ví không đủ"),
        @ApiResponse(responseCode = "403", description = "Không có quyền"),
        @ApiResponse(responseCode = "404", description = "Không tìm thấy job post hoặc application")
    })
    public ResponseEntity<ResponseData> acceptApplication(
            @Parameter(description = "ID của job post", example = "1") @PathVariable Long jobPostId,
            @Parameter(description = "ID của application (đơn ứng tuyển)", example = "1") @PathVariable Long applicationId,
            @Parameter(
                    description = "Request body chứa lựa chọn giá. Có thể bỏ qua (null) để giữ nguyên giá gốc (backward compatible).",
                    example = "{\"useProposedPrice\": false}")
            @RequestBody(required = false) @Valid AcceptApplicationRequest request) {
        AcceptApplicationResponse response = jobPostService.acceptApplication(jobPostId, applicationId, request);
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Đã chọn ứng viên")
                .result(response)
                .build());
    }

    @PostMapping("/{jobPostId}/applications/{applicationId}/reject")
    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Từ chối ứng viên",
            description =
                    """
            **Roles:** USER (Owner job post)

            Customer từ chối một ứng viên. Ứng viên sẽ được thông báo.
            """)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Từ chối thành công"),
        @ApiResponse(responseCode = "400", description = "Status không hợp lệ"),
        @ApiResponse(responseCode = "403", description = "Không có quyền"),
        @ApiResponse(responseCode = "404", description = "Không tìm thấy")
    })
    public ResponseEntity<ResponseData> rejectApplication(
            @Parameter(description = "ID của job post", example = "1") @PathVariable Long jobPostId,
            @Parameter(description = "ID của application", example = "1") @PathVariable Long applicationId) {
        JobApplicationResponse response = jobPostService.rejectApplication(jobPostId, applicationId);
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Đã từ chối ứng viên")
                .result(response)
                .build());
    }

    // ==================== PROVIDER APIs ====================

    @PostMapping("/{jobPostId}/apply")
    @PreAuthorize("hasAnyRole('DANCER', 'CHOREOGRAPHY')")
    @Operation(
            summary = "Ứng tuyển vào job post (Provider)",
            description =
                    """
            **Roles:** DANCER hoặc CHOREOGRAPHER (Provider)

            Provider ứng tuyển vào một job post.

            **Path Parameters:**
            - `jobPostId`: ID của job post muốn ứng tuyển (bắt buộc)

            **Request Body:**
            Gửi `JobApplicationCreateRequest` với:
            - `coverNote`: Thư xin việc/giới thiệu bản thân (optional)
            - `proposedPrice`: Giá đề xuất (VND, optional - nếu không gửi sẽ dùng expectedPrice của job post)

            **Validation:**
            - ✅ Job post phải ở trạng thái OPEN
            - ✅ Job post chưa hết hạn (expiresAt > now)
            - ✅ Provider type phải khớp (DANCER job chỉ DANCER apply, CHOREOGRAPHER job chỉ CHOREOGRAPHER apply)
            - ✅ Chưa apply vào job post này trước đó
            - ✅ **Không có conflict schedule:**
              - **DANCER job:** Không trùng lịch với bookings đang ACTIVATE/IN_PROGRESS
              - **CHOREOGRAPHER job:** Không trùng lịch training sessions với bookings đang ACTIVATE/IN_PROGRESS
            - ✅ **Không được đặt trong quá khứ:**
              - DANCER job: eventDate + startTime phải trong tương lai
              - CHOREOGRAPHER job: Tất cả training sessions phải trong tương lai

            **Response:**
            Trả về `JobApplicationResponse` với:
            - `id`: ID của application vừa tạo
            - `jobPostId`: ID của job post
            - `status`: APPLIED
            - `coverNote`, `proposedPrice`
            - `createdAt`: Thời gian tạo

            **Error Responses:**
            - `400 JOB_APPLICATION_SCHEDULE_CONFLICT`:
              - Message: "Bạn đã có booking/buổi tập trong thời gian này, không thể ứng tuyển. Chi tiết: [thông tin chi tiết]"
              - Message sẽ chứa: booking ID, thời gian conflict, session info (nếu là CHOREOGRAPHER)
              - FE có thể parse message để hiển thị thông báo rõ ràng cho người dùng
            - `400 JOB_POST_NOT_OPEN`: Job post không ở trạng thái OPEN
            - `400 JOB_POST_EXPIRED`: Job post đã hết hạn
            - `400 JOB_APPLICATION_ALREADY_EXISTS`: Đã apply vào job post này rồi
            - `403 PROVIDER_TYPE_MISMATCH`: Provider type không khớp

            **Luồng sau khi apply:**
            1. ✅ Application được tạo với status = APPLIED
            2. ✅ Customer nhận notification "Có ứng viên mới"
            3. ✅ Customer có thể xem danh sách applications và chọn ứng viên
            4. ✅ Khi customer chọn → Tạo booking PENDING
            """)
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Ứng tuyển thành công"),
        @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ hoặc có conflict schedule"),
        @ApiResponse(responseCode = "403", description = "Không có quyền hoặc provider type không khớp"),
        @ApiResponse(responseCode = "404", description = "Không tìm thấy job post")
    })
    public ResponseEntity<ResponseData> applyToJobPost(
            @Parameter(description = "ID của job post", example = "1") @PathVariable Long jobPostId,
            @Valid @RequestBody JobApplicationCreateRequest request) {
        JobApplicationResponse response = jobPostService.applyToJobPost(jobPostId, request);
        return ResponseEntity.status(201)
                .body(ResponseData.builder()
                        .code(201)
                        .message("Ứng tuyển thành công")
                        .result(response)
                        .build());
    }

    @DeleteMapping("/applications/{applicationId}")
    @PreAuthorize("hasAnyRole('DANCER', 'CHOREOGRAPHY')")
    @Operation(
            summary = "Rút đơn ứng tuyển",
            description =
                    """
            **Roles:** DANCER hoặc CHOREOGRAPHER (Owner application)

            Provider rút đơn ứng tuyển của mình.

            **Lưu ý:**
            - Chỉ owner mới có quyền rút
            - Chỉ rút được khi status = APPLIED
            """)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Rút đơn thành công"),
        @ApiResponse(responseCode = "400", description = "Status không hợp lệ"),
        @ApiResponse(responseCode = "403", description = "Không có quyền"),
        @ApiResponse(responseCode = "404", description = "Không tìm thấy")
    })
    public ResponseEntity<ResponseData> withdrawApplication(
            @Parameter(description = "ID của application", example = "1") @PathVariable Long applicationId) {
        JobApplicationResponse response = jobPostService.withdrawApplication(applicationId);
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Đã rút đơn ứng tuyển")
                .result(response)
                .build());
    }

    @GetMapping("/applications/{applicationId}")
    @PreAuthorize("hasAnyRole('DANCER', 'CHOREOGRAPHY')")
    @Operation(
            summary = "Xem chi tiết đơn ứng tuyển của tôi (Provider)",
            description =
                    """
            **Roles:** DANCER hoặc CHOREOGRAPHER (Owner application)

            Provider xem chi tiết một application mà họ đã gửi.
            """)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Thành công"),
        @ApiResponse(responseCode = "403", description = "Không có quyền"),
        @ApiResponse(responseCode = "404", description = "Không tìm thấy")
    })
    public ResponseEntity<ResponseData> getMyApplicationDetail(
            @Parameter(description = "ID của application", example = "1") @PathVariable Long applicationId) {
        JobApplicationResponse response = jobPostService.getApplicationForProvider(applicationId);
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Thành công")
                .result(response)
                .build());
    }

    @PutMapping("/applications/{applicationId}")
    @PreAuthorize("hasAnyRole('DANCER', 'CHOREOGRAPHY')")
    @Operation(
            summary = "Cập nhật đơn ứng tuyển (Provider)",
            description =
                    """
            **Roles:** DANCER hoặc CHOREOGRAPHER (Owner application)

            Provider chỉnh sửa coverNote hoặc proposedPrice khi application còn trạng thái APPLIED và job post vẫn OPEN.
            """)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Cập nhật thành công"),
        @ApiResponse(responseCode = "400", description = "Status không hợp lệ hoặc job post không mở"),
        @ApiResponse(responseCode = "403", description = "Không có quyền"),
        @ApiResponse(responseCode = "404", description = "Không tìm thấy")
    })
    public ResponseEntity<ResponseData> updateMyApplication(
            @Parameter(description = "ID của application", example = "1") @PathVariable Long applicationId,
            @Valid @RequestBody JobApplicationCreateRequest request) {
        JobApplicationResponse response = jobPostService.updateApplication(applicationId, request);
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Cập nhật đơn ứng tuyển thành công")
                .result(response)
                .build());
    }

    @GetMapping("/applications/my")
    @PreAuthorize("hasAnyRole('DANCER', 'CHOREOGRAPHY')")
    @Operation(
            summary = "Lấy danh sách đơn ứng tuyển của tôi (Provider)",
            description =
                    """
            **Roles:** DANCER hoặc CHOREOGRAPHER

            Provider xem danh sách các đơn ứng tuyển của mình.

            **Filter:**
            - `status`: APPLIED, ACCEPTED, REJECTED, WITHDRAWN
            """)
    public ResponseEntity<ResponseData> getMyApplications(
            @Parameter(description = "Filter theo status", example = "APPLIED") @RequestParam(required = false)
                    String status,
            @Parameter(description = "Số trang", example = "1") @RequestParam(defaultValue = "1") int pageNo,
            @Parameter(description = "Số items mỗi trang", example = "10") @RequestParam(defaultValue = "10")
                    int pageSize,
            @Parameter(description = "Sort by field", example = "createdAt,DESC") @RequestParam(required = false)
                    String sortBy) {
        Pageable pageable = createPageable(pageNo, pageSize, sortBy);
        JobApplicationPageResponse response = jobPostService.getMyApplications(status, pageable);
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Thành công")
                .result(response)
                .build());
    }

    @GetMapping("/choreographers/my-applied-job-posts")
    @PreAuthorize("hasRole('CHOREOGRAPHY')")
    @Operation(
            summary = "Lấy danh sách các công việc CHOREOGRAPHER mà biên đạo đã apply",
            description =
                    """
            **Roles:** CHOREOGRAPHER (Chỉ dành cho biên đạo viên)

            Biên đạo viên xem danh sách tất cả các công việc CHOREOGRAPHER mà họ đã ứng tuyển.

            **Response bao gồm:**
            - Thông tin application: applicationId, coverNote, proposedPrice, applicationStatus, appliedAt
            - Thông tin đầy đủ của job post: title, description, expectedPrice, numberOfSessions,
              sessionDurationMinutes, trainingSessions, goal, numberOfStudents, studentGender, etc.

            **Filter:**
            - `status`: Filter theo trạng thái application (APPLIED, ACCEPTED, REJECTED, WITHDRAWN)
              - Nếu không gửi, trả về tất cả các applications

            **Pagination:**
            - `pageNo`: Số trang (bắt đầu từ 1), mặc định: 1
            - `pageSize`: Số items mỗi trang, mặc định: 10
            - `sortBy`: Sắp xếp theo field (ví dụ: "appliedAt,DESC"), optional

            **Ví dụ sử dụng:**
            - GET /job-posts/choreographers/my-applied-job-posts?status=APPLIED&pageNo=1&pageSize=10
            - GET /job-posts/choreographers/my-applied-job-posts?status=ACCEPTED
            - GET /job-posts/choreographers/my-applied-job-posts?sortBy=appliedAt,DESC

            **Lưu ý:**
            - Chỉ biên đạo viên mới có quyền truy cập API này
            - Chỉ trả về các job posts có providerType = CHOREOGRAPHER
            - Nếu user không phải là choreographer, sẽ trả về lỗi ACCESS_DENIED
            """)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Thành công"),
        @ApiResponse(responseCode = "403", description = "Không có quyền (chỉ dành cho biên đạo viên)"),
        @ApiResponse(responseCode = "401", description = "Chưa xác thực")
    })
    public ResponseEntity<ResponseData> getMyAppliedJobPostsForChoreographer(
            @Parameter(description = "Filter theo trạng thái application", example = "APPLIED")
                    @RequestParam(required = false)
                    String status,
            @Parameter(description = "Số trang (bắt đầu từ 1)", example = "1") @RequestParam(defaultValue = "1")
                    int pageNo,
            @Parameter(description = "Số items mỗi trang", example = "10") @RequestParam(defaultValue = "10")
                    int pageSize,
            @Parameter(description = "Sort by field", example = "appliedAt,DESC") @RequestParam(required = false)
                    String sortBy) {
        Pageable pageable = createPageable(pageNo, pageSize, sortBy);
        capstone.dhop.site.dto.response.booking.ChoreographerAppliedJobPostPageResponse response =
                jobPostService.getMyAppliedJobPostsForChoreographer(status, pageable);
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Lấy danh sách công việc đã apply thành công")
                .result(response)
                .build());
    }

    @GetMapping("/dancers/my-applied-job-posts")
    @PreAuthorize("hasRole('DANCER')")
    @Operation(
            summary = "Lấy danh sách các công việc DANCER mà nhóm nhảy đã apply",
            description =
                    """
            **Roles:** DANCER (Chỉ dành cho nhóm nhảy)

            Nhóm nhảy xem danh sách tất cả các công việc DANCER mà họ đã ứng tuyển.

            **Response bao gồm:**
            - Thông tin application: applicationId, coverNote, proposedPrice, applicationStatus, appliedAt
            - Thông tin đầy đủ của job post: title, description, expectedPrice, eventDate, startTime,
              endTime, goalId, danceTypes, specificSong, numberOfPeople, etc.

            **Filter:**
            - `status`: Filter theo trạng thái application (APPLIED, ACCEPTED, REJECTED, WITHDRAWN)
              - Nếu không gửi, trả về tất cả các applications

            **Pagination:**
            - `pageNo`: Số trang (bắt đầu từ 1), mặc định: 1
            - `pageSize`: Số items mỗi trang, mặc định: 10
            - `sortBy`: Sắp xếp theo field (ví dụ: "appliedAt,DESC"), optional

            **Ví dụ sử dụng:**
            - GET /job-posts/dancers/my-applied-job-posts?status=APPLIED&pageNo=1&pageSize=10
            - GET /job-posts/dancers/my-applied-job-posts?status=ACCEPTED
            - GET /job-posts/dancers/my-applied-job-posts?sortBy=appliedAt,DESC

            **Lưu ý:**
            - Chỉ nhóm nhảy mới có quyền truy cập API này
            - Chỉ trả về các job posts có providerType = DANCER
            - Nếu user không phải là dancer, sẽ trả về lỗi ACCESS_DENIED
            """)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Thành công"),
        @ApiResponse(responseCode = "403", description = "Không có quyền (chỉ dành cho nhóm nhảy)"),
        @ApiResponse(responseCode = "401", description = "Chưa xác thực")
    })
    public ResponseEntity<ResponseData> getMyAppliedJobPostsForDancer(
            @Parameter(description = "Filter theo trạng thái application", example = "APPLIED")
                    @RequestParam(required = false)
                    String status,
            @Parameter(description = "Số trang (bắt đầu từ 1)", example = "1") @RequestParam(defaultValue = "1")
                    int pageNo,
            @Parameter(description = "Số items mỗi trang", example = "10") @RequestParam(defaultValue = "10")
                    int pageSize,
            @Parameter(description = "Sort by field", example = "appliedAt,DESC") @RequestParam(required = false)
                    String sortBy) {
        Pageable pageable = createPageable(pageNo, pageSize, sortBy);
        capstone.dhop.site.dto.response.booking.DancerAppliedJobPostPageResponse response =
                jobPostService.getMyAppliedJobPostsForDancer(status, pageable);
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Lấy danh sách công việc đã apply thành công")
                .result(response)
                .build());
    }

    @GetMapping("/dancers/{jobPostId}/detail")
    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Lấy chi tiết Job Post DANCER (bao gồm danh sách ứng viên)",
            description =
                    """
            **Roles:** USER (Owner job post)

            Customer xem chi tiết job post DANCER của mình, bao gồm danh sách tất cả ứng viên đã apply.

            **Response:**
            Trả về `DancerJobPostDetailResponse` bao gồm:
            - Tất cả thông tin từ `DancerJobPostResponse`
            - `applications`: Danh sách ứng viên với thông tin:
              - User info (name, avatar, phone)
              - Dancer profile (danceCrewName, experience)
              - Application info (proposedPrice, coverNote, status, createdAt)

            **Lưu ý:**
            - Chỉ owner mới có quyền xem danh sách ứng viên
            - Nếu không phải owner, sẽ chỉ trả về thông tin job post (không có applications)
            """)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Thành công"),
        @ApiResponse(responseCode = "403", description = "Không có quyền"),
        @ApiResponse(responseCode = "404", description = "Không tìm thấy job post")
    })
    public ResponseEntity<ResponseData> getDancerJobPostDetail(
            @Parameter(description = "ID của job post", example = "1") @PathVariable Long jobPostId) {
        DancerJobPostDetailResponse response = jobPostService.getDancerJobPostDetail(jobPostId);
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Thành công")
                .result(response)
                .build());
    }

    @GetMapping("/choreographers/{jobPostId}/detail")
    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Lấy chi tiết Job Post CHOREOGRAPHER (bao gồm danh sách ứng viên)",
            description =
                    """
            **Roles:** USER (Owner job post)

            Customer xem chi tiết job post CHOREOGRAPHER của mình, bao gồm danh sách tất cả ứng viên đã apply.

            **Response:**
            Trả về `ChoreographerJobPostDetailResponse` bao gồm:
            - Tất cả thông tin từ `ChoreographerJobPostResponse`
            - `applications`: Danh sách ứng viên với thông tin:
              - User info (name, avatar, phone)
              - Choreographer profile (studioName, experience)
              - Application info (proposedPrice, coverNote, status, createdAt)

            **Lưu ý:**
            - Chỉ owner mới có quyền xem danh sách ứng viên
            - Nếu không phải owner, sẽ chỉ trả về thông tin job post (không có applications)
            """)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Thành công"),
        @ApiResponse(responseCode = "403", description = "Không có quyền"),
        @ApiResponse(responseCode = "404", description = "Không tìm thấy job post")
    })
    public ResponseEntity<ResponseData> getChoreographerJobPostDetail(
            @Parameter(description = "ID của job post", example = "1") @PathVariable Long jobPostId) {
        ChoreographerJobPostDetailResponse response = jobPostService.getChoreographerJobPostDetail(jobPostId);
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Thành công")
                .result(response)
                .build());
    }

    @GetMapping("/dancers")
    @Operation(
            summary = "Lấy danh sách Job Post DANCER đang mở (cho Provider)",
            description =
                    """
            **Roles:** Public (provider có thể không đăng nhập; đăng nhập để xem canApply/alreadyApplied)

            Provider (DANCER) xem danh sách các job post đang mở để ứng tuyển.

            **Query Parameters:**
            - `areaId`: Filter theo khu vực (optional)
            - `pageNo`: Số trang (mặc định: 1)
            - `pageSize`: Số items mỗi trang (mặc định: 10)
            - `sortBy`: Sort field (ví dụ: "createdAt,DESC")

            **Response:**
            Trả về `DancerJobPostPageResponse` với:
            - `items`: Danh sách `DancerJobPostResponse` (chỉ các field DANCER)
            - `totalItems`: Tổng số job posts
            - `totalPages`: Tổng số trang
            - `currentPage`: Trang hiện tại
            - `pageSize`: Kích thước trang

            **Mỗi item trong danh sách bao gồm:**
            - Thông tin cơ bản: id, title, description, expectedPrice
            - Lịch trình: eventDate, startTime, endTime
            - Địa điểm: area, locationText
            - Thể loại nhảy: danceTypeIds, danceTypeNames
            - Trạng thái: status, expiresAt, applicationCount
            - Metadata cho provider: canApply, alreadyApplied, conflictReason
            """)
    public ResponseEntity<ResponseData> getOpenDancerJobPosts(
            @Parameter(description = "ID khu vực", example = "1") @RequestParam(required = false) Long areaId,
            @Parameter(description = "Số trang", example = "1") @RequestParam(defaultValue = "1") int pageNo,
            @Parameter(description = "Số items mỗi trang", example = "10") @RequestParam(defaultValue = "10")
                    int pageSize,
            @Parameter(description = "Sort by field", example = "createdAt,DESC") @RequestParam(required = false)
                    String sortBy) {
        Pageable pageable = createPageable(pageNo, pageSize, sortBy);
        DancerJobPostPageResponse response = jobPostService.getOpenDancerJobPosts(areaId, pageable);
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Thành công")
                .result(response)
                .build());
    }

    @GetMapping("/choreographers")
    @Operation(
            summary = "Lấy danh sách Job Post CHOREOGRAPHER đang mở (cho Provider)",
            description =
                    """
            **Roles:** Public (provider có thể không đăng nhập; đăng nhập để xem canApply/alreadyApplied)

            Provider (CHOREOGRAPHER) xem danh sách các job post đang mở để ứng tuyển.

            **Query Parameters:**
            - `areaId`: Filter theo khu vực (optional)
            - `pageNo`: Số trang (mặc định: 1)
            - `pageSize`: Số items mỗi trang (mặc định: 10)
            - `sortBy`: Sort field (ví dụ: "createdAt,DESC")

            **Response:**
            Trả về `ChoreographerJobPostPageResponse` với:
            - `items`: Danh sách `ChoreographerJobPostResponse` (chỉ các field CHOREOGRAPHER)
            - `totalItems`: Tổng số job posts
            - `totalPages`: Tổng số trang
            - `currentPage`: Trang hiện tại
            - `pageSize`: Kích thước trang

            **Mỗi item trong danh sách bao gồm:**
            - Thông tin cơ bản: id, title, description, expectedPrice
            - Lịch trình: numberOfSessions, sessionDurationMinutes
            - Địa điểm: area, locationText
            - Thể loại nhảy: danceTypeIds, danceTypeNames
            - Thông tin học viên: numberOfStudents, averageAge, studentLevelId, studentLevelName
            - Mục tiêu: goalId, goalName, goalDescription
            - Trạng thái: status, expiresAt, applicationCount
            - Metadata cho provider: canApply, alreadyApplied, conflictReason
            """)
    public ResponseEntity<ResponseData> getOpenChoreographerJobPosts(
            @Parameter(description = "ID khu vực", example = "1") @RequestParam(required = false) Long areaId,
            @Parameter(description = "Số trang", example = "1") @RequestParam(defaultValue = "1") int pageNo,
            @Parameter(description = "Số items mỗi trang", example = "10") @RequestParam(defaultValue = "10")
                    int pageSize,
            @Parameter(description = "Sort by field", example = "createdAt,DESC") @RequestParam(required = false)
                    String sortBy) {
        Pageable pageable = createPageable(pageNo, pageSize, sortBy);
        ChoreographerJobPostPageResponse response = jobPostService.getOpenChoreographerJobPosts(areaId, pageable);
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Thành công")
                .result(response)
                .build());
    }

    @GetMapping("/dancers/{jobPostId}")
    @Operation(
            summary = "Lấy chi tiết Job Post DANCER cho Provider",
            description =
                    """
            **Roles:** Public (login optional; login để xem canApply/alreadyApplied)

            Provider (DANCER) xem chi tiết một job post để quyết định có apply hay không.

            **Response:**
            Trả về `DancerJobPostResponse` với:
            - Tất cả thông tin job post DANCER
            - `canApply`: true/false - Provider có thể apply không (dựa trên schedule conflict)
            - `alreadyApplied`: true/false - Provider đã apply chưa
            - `conflictReason`: Lý do không thể apply (nếu canApply = false)

            **Lưu ý:**
            - API này không yêu cầu authentication (public)
            - Nếu đã login, sẽ có thông tin canApply và alreadyApplied
            - Nếu chưa login, canApply và alreadyApplied sẽ là null
            """)
    public ResponseEntity<ResponseData> getDancerJobPostForProvider(
            @Parameter(description = "ID của job post", example = "1") @PathVariable Long jobPostId) {
        DancerJobPostResponse response = jobPostService.getDancerJobPostForProvider(jobPostId);
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Thành công")
                .result(response)
                .build());
    }

    @GetMapping("/choreographers/{jobPostId}")
    @Operation(
            summary = "Lấy chi tiết Job Post CHOREOGRAPHER cho Provider",
            description =
                    """
            **Roles:** Public (login optional; login để xem canApply/alreadyApplied)

            Provider (CHOREOGRAPHER) xem chi tiết một job post để quyết định có apply hay không.

            **Response:**
            Trả về `ChoreographerJobPostResponse` với:
            - Tất cả thông tin job post CHOREOGRAPHER
            - `canApply`: true/false - Provider có thể apply không (dựa trên schedule conflict)
            - `alreadyApplied`: true/false - Provider đã apply chưa
            - `conflictReason`: Lý do không thể apply (nếu canApply = false)

            **Lưu ý:**
            - API này không yêu cầu authentication (public)
            - Nếu đã login, sẽ có thông tin canApply và alreadyApplied
            - Nếu chưa login, canApply và alreadyApplied sẽ là null
            """)
    public ResponseEntity<ResponseData> getChoreographerJobPostForProvider(
            @Parameter(description = "ID của job post", example = "1") @PathVariable Long jobPostId) {
        ChoreographerJobPostResponse response = jobPostService.getChoreographerJobPostForProvider(jobPostId);
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Thành công")
                .result(response)
                .build());
    }

    // ==================== PRIVATE HELPERS ====================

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
}
