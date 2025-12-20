package capstone.dhop.site.controller;

import static org.springframework.data.domain.PageRequest.of;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.booking.*;
import capstone.dhop.site.dto.request.booking.DancerJobPostCreateRequest;
import capstone.dhop.site.dto.request.booking.ChoreographerJobPostCreateRequest;
import capstone.dhop.site.dto.request.booking.DancerJobPostUpdateRequest;
import capstone.dhop.site.dto.request.booking.ChoreographerJobPostUpdateRequest;
import capstone.dhop.site.dto.response.booking.AcceptApplicationResponse;
import capstone.dhop.site.dto.response.booking.*;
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
            summary = "Tạo Job Post mới cho DANCER",
            description = "Form chuyên biệt cho thuê dancer. providerType mặc định = DANCER.")
    public ResponseEntity<ResponseData> createDancerJobPost(@Valid @RequestBody DancerJobPostCreateRequest request) {
        JobPostResponse response = jobPostService.createDancerJobPost(request);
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
            summary = "Tạo Job Post mới cho CHOREOGRAPHER",
            description = "Form chuyên biệt cho thuê biên đạo. providerType mặc định = CHOREOGRAPHER.")
    public ResponseEntity<ResponseData> createChoreographerJobPost(
            @Valid @RequestBody ChoreographerJobPostCreateRequest request) {
        JobPostResponse response = jobPostService.createChoreographerJobPost(request);
        return ResponseEntity.status(201)
                .body(ResponseData.builder()
                        .code(201)
                        .message("Tạo công việc thành công")
                        .result(response)
                        .build());
    }

    @PutMapping("/dancers/{jobPostId}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Cập nhật Job Post DANCER", description = "Chỉ áp dụng cho job providerType = DANCER.")
    public ResponseEntity<ResponseData> updateDancerJobPost(
            @Parameter(description = "ID của job post", example = "1") @PathVariable Long jobPostId,
            @Valid @RequestBody DancerJobPostUpdateRequest request) {
        JobPostResponse response = jobPostService.updateDancerJobPost(jobPostId, request);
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
            description = "Chỉ áp dụng cho job providerType = CHOREOGRAPHER.")
    public ResponseEntity<ResponseData> updateChoreographerJobPost(
            @Parameter(description = "ID của job post", example = "1") @PathVariable Long jobPostId,
            @Valid @RequestBody ChoreographerJobPostUpdateRequest request) {
        JobPostResponse response = jobPostService.updateChoreographerJobPost(jobPostId, request);
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Cập nhật công việc thành công")
                .result(response)
                .build());
    }

    @DeleteMapping("/{jobPostId}")
    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Hủy Job Post",
            description =
                    """
            Hủy Job Post (chuyển status sang CANCELLED).

            **Lưu ý:**
            - Chỉ owner mới có quyền hủy
            - Chỉ có thể hủy khi status = OPEN
            - Tất cả ứng viên sẽ được thông báo
            """)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Hủy thành công"),
        @ApiResponse(responseCode = "400", description = "Không thể hủy"),
        @ApiResponse(responseCode = "403", description = "Không có quyền"),
        @ApiResponse(responseCode = "404", description = "Không tìm thấy job post")
    })
    public ResponseEntity<ResponseData> cancelJobPost(
            @Parameter(description = "ID của job post", example = "1") @PathVariable Long jobPostId) {
        JobPostResponse response = jobPostService.cancelJobPost(jobPostId);
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Đã hủy công việc")
                .result(response)
                .build());
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Lấy danh sách Job Post của tôi (Customer)",
            description =
                    """
            Lấy danh sách các Job Post mà customer hiện tại đã tạo.

            **Filter:**
            - `status`: OPEN, CLOSED, CANCELLED, EXPIRED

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

    @GetMapping("/{jobPostId}/detail")
    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Lấy chi tiết Job Post (bao gồm danh sách ứng viên)",
            description =
                    """
            Lấy thông tin chi tiết của Job Post, bao gồm danh sách tất cả applications.

            **Lưu ý:** Chỉ owner mới có quyền xem danh sách ứng viên.
            """)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Thành công"),
        @ApiResponse(responseCode = "403", description = "Không có quyền"),
        @ApiResponse(responseCode = "404", description = "Không tìm thấy job post")
    })
    public ResponseEntity<ResponseData> getJobPostDetail(
            @Parameter(description = "ID của job post", example = "1") @PathVariable Long jobPostId) {
        JobPostDetailResponse response = jobPostService.getJobPostDetail(jobPostId);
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

    @PostMapping("/{jobPostId}/applications/{applicationId}/accept")
    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Chấp nhận ứng viên",
            description =
                    """
            Customer chọn một ứng viên cho Job Post.

            **Sau khi chấp nhận:**
            - Application được chọn → status = ACCEPTED
            - Tạo Booking với status = PENDING
            - Giá booking = `proposedPrice` của ứng viên (hoặc `expectedPrice` nếu không có)
            - Provider được thông báo

            **Lưu ý:**
            - Chỉ có thể chấp nhận 1 ứng viên
            - Sau khi chấp nhận, customer cần thanh toán để activate booking
            - Sau khi thanh toán, tất cả applications sẽ bị xóa

            **Response:**
            ```json
            {
              "message": "Đã chọn ứng viên. Vui lòng thanh toán để xác nhận booking.",
              "booking": { ... booking info ... }
            }
            ```
            """)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Chấp nhận thành công"),
        @ApiResponse(responseCode = "400", description = "Đã có ứng viên được chọn / Status không hợp lệ"),
        @ApiResponse(responseCode = "403", description = "Không có quyền"),
        @ApiResponse(responseCode = "404", description = "Không tìm thấy")
    })
    public ResponseEntity<ResponseData> acceptApplication(
            @Parameter(description = "ID của job post", example = "1") @PathVariable Long jobPostId,
            @Parameter(description = "ID của application", example = "1") @PathVariable Long applicationId) {
        AcceptApplicationResponse response = jobPostService.acceptApplication(jobPostId, applicationId);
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
            description = "Customer từ chối một ứng viên. Ứng viên sẽ được thông báo.")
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

    @GetMapping
    @Operation(
            summary = "Lấy danh sách Job Post đang mở (cho Provider)",
            description =
                    """
            Provider xem danh sách các Job Post đang mở để ứng tuyển.

            **Filter:**
            - `providerType`: DANCER hoặc CHOREOGRAPHER
            - `areaId`: ID khu vực

            **Response bao gồm:**
            - `canApply`: Provider có thể apply không (dựa trên schedule)
            - `conflictReason`: Lý do không thể apply (nếu có)
            - `alreadyApplied`: Đã apply chưa

            **Example Response:**
            ```json
            {
              "items": [
                {
                  "id": 1,
                  "title": "Cần thuê nhóm nhảy",
                  "expectedPrice": 5000000,
                  "canApply": true,
                  "alreadyApplied": false,
                  ...
                },
                {
                  "id": 2,
                  "title": "Cần biên đạo",
                  "canApply": false,
                  "conflictReason": "Bạn đã có booking vào thời gian này",
                  ...
                }
              ]
            }
            ```
            """)
    public ResponseEntity<ResponseData> getOpenJobPosts(
            @Parameter(description = "Loại provider", example = "DANCER") @RequestParam(required = false)
                    String providerType,
            @Parameter(description = "ID khu vực", example = "1") @RequestParam(required = false) Long areaId,
            @Parameter(description = "Số trang", example = "1") @RequestParam(defaultValue = "1") int pageNo,
            @Parameter(description = "Số items mỗi trang", example = "10") @RequestParam(defaultValue = "10")
                    int pageSize,
            @Parameter(description = "Sort by field", example = "createdAt,DESC") @RequestParam(required = false)
                    String sortBy) {
        Pageable pageable = createPageable(pageNo, pageSize, sortBy);
        JobPostPageResponse response = jobPostService.getOpenJobPosts(providerType, areaId, pageable);
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Thành công")
                .result(response)
                .build());
    }

    @GetMapping("/{jobPostId}")
    @Operation(
            summary = "Lấy chi tiết Job Post (cho Provider)",
            description =
                    """
            Provider xem chi tiết một Job Post.

            **Response bao gồm:**
            - Thông tin đầy đủ của job post
            - `canApply`: Có thể apply không
            - `conflictReason`: Lý do không thể apply
            - `alreadyApplied`: Đã apply chưa
            """)
    public ResponseEntity<ResponseData> getJobPostForProvider(
            @Parameter(description = "ID của job post", example = "1") @PathVariable Long jobPostId) {
        JobPostResponse response = jobPostService.getJobPostForProvider(jobPostId);
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Thành công")
                .result(response)
                .build());
    }

    @PostMapping("/{jobPostId}/apply")
    @PreAuthorize("hasAnyRole('DANCER', 'CHOREOGRAPHER')")
    @Operation(
            summary = "Ứng tuyển vào Job Post",
            description =
                    """
            Provider gửi đơn ứng tuyển vào Job Post.

            **Request:**
            - `coverNote`: Lời nhắn/giới thiệu bản thân
            - `proposedPrice`: Giá đề xuất (optional, nếu không điền sẽ dùng `expectedPrice` của job)

            **Validation:**
            - Provider phải có profile phù hợp với `providerType` của job
            - Không được trùng lịch với booking đang có
            - Chưa apply job này trước đó

            **Example Request:**
            ```json
            {
              "coverNote": "Tôi có 5 năm kinh nghiệm biểu diễn...",
              "proposedPrice": 6000000
            }
            ```
            """)
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Ứng tuyển thành công"),
        @ApiResponse(responseCode = "400", description = "Không thể ứng tuyển (đã apply / trùng lịch / job đã đóng)"),
        @ApiResponse(responseCode = "401", description = "Chưa xác thực"),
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
    @PreAuthorize("hasAnyRole('DANCER', 'CHOREOGRAPHER')")
    @Operation(
            summary = "Rút đơn ứng tuyển",
            description =
                    """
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

    @GetMapping("/applications/my")
    @PreAuthorize("hasAnyRole('DANCER', 'CHOREOGRAPHER')")
    @Operation(
            summary = "Lấy danh sách đơn ứng tuyển của tôi (Provider)",
            description =
                    """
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

    // ==================== NEW APIs WITH SEPARATED RESPONSES ====================

    @PostMapping("/v2/dancers")
    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Tạo Job Post mới cho DANCER (V2 - Response riêng)",
            description = "Trả về DancerJobPostResponse với chỉ các field liên quan đến DANCER.")
    public ResponseEntity<ResponseData> createDancerJobPostV2(@Valid @RequestBody DancerJobPostCreateRequest request) {
        DancerJobPostResponse response = jobPostService.createDancerJobPostV2(request);
        return ResponseEntity.status(201)
                .body(ResponseData.builder()
                        .code(201)
                        .message("Tạo công việc thành công")
                        .result(response)
                        .build());
    }

    @PostMapping("/v2/choreographers")
    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Tạo Job Post mới cho CHOREOGRAPHER (V2 - Response riêng)",
            description = "Trả về ChoreographerJobPostResponse với chỉ các field liên quan đến CHOREOGRAPHER.")
    public ResponseEntity<ResponseData> createChoreographerJobPostV2(
            @Valid @RequestBody ChoreographerJobPostCreateRequest request) {
        ChoreographerJobPostResponse response = jobPostService.createChoreographerJobPostV2(request);
        return ResponseEntity.status(201)
                .body(ResponseData.builder()
                        .code(201)
                        .message("Tạo công việc thành công")
                        .result(response)
                        .build());
    }

    @GetMapping("/v2/dancers/{jobPostId}/detail")
    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Lấy chi tiết Job Post DANCER (V2 - Response riêng)",
            description = "Trả về DancerJobPostDetailResponse với chỉ các field liên quan đến DANCER.")
    public ResponseEntity<ResponseData> getDancerJobPostDetailV2(
            @Parameter(description = "ID của job post", example = "1") @PathVariable Long jobPostId) {
        DancerJobPostDetailResponse response = jobPostService.getDancerJobPostDetail(jobPostId);
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Thành công")
                .result(response)
                .build());
    }

    @GetMapping("/v2/choreographers/{jobPostId}/detail")
    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Lấy chi tiết Job Post CHOREOGRAPHER (V2 - Response riêng)",
            description = "Trả về ChoreographerJobPostDetailResponse với chỉ các field liên quan đến CHOREOGRAPHER.")
    public ResponseEntity<ResponseData> getChoreographerJobPostDetailV2(
            @Parameter(description = "ID của job post", example = "1") @PathVariable Long jobPostId) {
        ChoreographerJobPostDetailResponse response = jobPostService.getChoreographerJobPostDetail(jobPostId);
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Thành công")
                .result(response)
                .build());
    }

    @GetMapping("/v2/dancers")
    @Operation(
            summary = "Lấy danh sách Job Post DANCER đang mở (V2 - Response riêng)",
            description = "Trả về DancerJobPostPageResponse với chỉ các field liên quan đến DANCER.")
    public ResponseEntity<ResponseData> getOpenDancerJobPostsV2(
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

    @GetMapping("/v2/choreographers")
    @Operation(
            summary = "Lấy danh sách Job Post CHOREOGRAPHER đang mở (V2 - Response riêng)",
            description = "Trả về ChoreographerJobPostPageResponse với chỉ các field liên quan đến CHOREOGRAPHER.")
    public ResponseEntity<ResponseData> getOpenChoreographerJobPostsV2(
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

    @GetMapping("/v2/dancers/{jobPostId}")
    @Operation(
            summary = "Lấy chi tiết Job Post DANCER cho Provider (V2 - Response riêng)",
            description = "Trả về DancerJobPostResponse với canApply info.")
    public ResponseEntity<ResponseData> getDancerJobPostForProviderV2(
            @Parameter(description = "ID của job post", example = "1") @PathVariable Long jobPostId) {
        DancerJobPostResponse response = jobPostService.getDancerJobPostForProvider(jobPostId);
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Thành công")
                .result(response)
                .build());
    }

    @GetMapping("/v2/choreographers/{jobPostId}")
    @Operation(
            summary = "Lấy chi tiết Job Post CHOREOGRAPHER cho Provider (V2 - Response riêng)",
            description = "Trả về ChoreographerJobPostResponse với canApply info.")
    public ResponseEntity<ResponseData> getChoreographerJobPostForProviderV2(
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

