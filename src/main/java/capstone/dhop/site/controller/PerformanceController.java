package capstone.dhop.site.controller;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.performance.PerformanceRequest;
import capstone.dhop.site.dto.response.performance.PerformanceResponse;
import capstone.dhop.site.service.interfaces.PerformanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller quản lý Performance (Video/Ảnh biểu diễn).
 *
 * <h3>Mục đích:</h3>
 * <p>
 * Cung cấp các API để Provider (DANCER/CHOREOGRAPHER) quản lý portfolio biểu diễn của mình:
 * </p>
 * <ul>
 *   <li><b>Submit Performance:</b> Gửi video/ảnh biểu diễn để staff duyệt</li>
 *   <li><b>View Performance:</b> Xem danh sách performance đã được approve</li>
 *   <li><b>Update Performance:</b> Cập nhật thông tin performance</li>
 *   <li><b>Delete Performance:</b> Xóa performance</li>
 * </ul>
 *
 * <h3>Luồng hoạt động:</h3>
 * <ol>
 *   <li>Provider submit performance với videos và images</li>
 *   <li>Staff review và approve/reject performance</li>
 *   <li>Performance được hiển thị công khai trên profile của provider</li>
 *   <li>Provider có thể update hoặc delete performance của mình</li>
 * </ol>
 *
 * <h3>Lưu ý:</h3>
 * <ul>
 *   <li>Performance phải có ít nhất 1 video hoặc 1 image</li>
 *   <li>Performance cần được staff approve trước khi hiển thị công khai</li>
 *   <li>Provider chỉ có thể quản lý performance của chính mình</li>
 * </ul>
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/performances")
@Tag(name = "Performance Controller", description = "API quản lý portfolio biểu diễn (videos/ảnh) của Provider")
class PerformanceController {

    private final PerformanceService performanceService;

    @PostMapping
    @Operation(
            summary = "Gửi performance để staff duyệt",
            description =
                    """
            **Roles:** DANCER hoặc CHOREOGRAPHER (Provider)
            
            Provider gửi video/ảnh biểu diễn để staff duyệt và hiển thị trên profile.
            
            **Request Body:**
            Gửi `PerformanceRequest` với:
            - `description`: Mô tả về performance (bắt buộc, không được để trống)
            - `images`: Danh sách URL ảnh (bắt buộc, ít nhất 1 ảnh)
            - `videos`: Danh sách URL video (bắt buộc, ít nhất 1 video)
            
            **Validation:**
            - `description` không được để trống
            - Phải có ít nhất 1 image HOẶC 1 video (có thể có cả hai)
            
            **Response:**
            Trả về `ResponseData` với:
            - `code`: 201 (Created)
            - `message`: Thông báo thành công
            - `result`: Thông tin performance vừa tạo (chưa được approve)
            
            **Luồng sau khi submit:**
            1. Performance được tạo với status PENDING
            2. Staff sẽ nhận notification để review
            3. Sau khi approve, performance sẽ hiển thị trên profile của provider
            4. Customer có thể xem performance khi tìm kiếm provider
            
            **Mục đích:**
            - Provider showcase tài năng và kinh nghiệm của mình
            - Giúp customer đánh giá chất lượng dịch vụ trước khi booking
            - Tăng độ tin cậy và uy tín của provider
            
            **Lưu ý:**
            - URLs của images/videos phải là URLs hợp lệ và có thể truy cập được
            - Performance sẽ không hiển thị công khai cho đến khi được staff approve
            - Provider có thể submit nhiều performance để showcase portfolio đa dạng
            """)
    ResponseEntity<ResponseData> submitPerformance(@Valid @RequestBody PerformanceRequest performanceRequest) {
        return ResponseEntity.status(201).body(performanceService.submitPerformance(performanceRequest));
    }

    @GetMapping("/choreographers/{choreographyId}")
    @Operation(
            summary = "Lấy danh sách tất cả performance của biên đạo viên",
            description =
                    """
            **Roles:** Public (Không cần đăng nhập)
            
            Lấy danh sách tất cả các performance đã được approve của một biên đạo viên cụ thể.
            
            **Path Parameters:**
            - `choreographyId`: ID của biên đạo viên (choreography) cần xem performance
            
            **Response:**
            Trả về danh sách `PerformanceResponse` (không phân trang) với mỗi item chứa:
            - `id`: ID của performance
            - `description`: Mô tả về performance
            - `images`: Set các URL ảnh
            - `videos`: Set các URL video
            - `createdAt`: Thời gian tạo
            - `updatedAt`: Thời gian cập nhật
            
            **Mục đích:**
            - Customer xem portfolio của biên đạo viên trước khi booking
            - Hiển thị trên profile page của biên đạo viên
            - Showcase tài năng và phong cách giảng dạy
            
            **Lưu ý:**
            - Chỉ trả về các performance đã được staff approve
            - Performance được sắp xếp theo thời gian tạo (mới nhất trước)
            - Nếu biên đạo viên chưa có performance nào, trả về danh sách rỗng []
            
            **Ví dụ sử dụng:**
            - GET /performances/choreographers/123 - Xem tất cả performance của biên đạo viên ID 123
            """)
    ResponseEntity<List<PerformanceResponse>> getAllPerformanceOfChoreography(@PathVariable long choreographyId) {
        return ResponseEntity.ok(performanceService.getAllPerformanceOfChoreography(choreographyId));
    }

    @GetMapping("/dancers/{dancerId}")
    @Operation(
            summary = "Lấy danh sách tất cả performance của nhóm nhảy",
            description =
                    """
            **Roles:** Public (Không cần đăng nhập)
            
            Lấy danh sách tất cả các performance đã được approve của một nhóm nhảy cụ thể.
            
            **Path Parameters:**
            - `dancerId`: ID của nhóm nhảy (dancer) cần xem performance
            
            **Response:**
            Trả về danh sách `PerformanceResponse` (không phân trang) với mỗi item chứa:
            - `id`: ID của performance
            - `description`: Mô tả về performance
            - `images`: Set các URL ảnh
            - `videos`: Set các URL video
            - `createdAt`: Thời gian tạo
            - `updatedAt`: Thời gian cập nhật
            
            **Mục đích:**
            - Customer xem portfolio của nhóm nhảy trước khi booking
            - Hiển thị trên profile page của nhóm nhảy
            - Showcase tài năng và phong cách biểu diễn
            
            **Lưu ý:**
            - Chỉ trả về các performance đã được staff approve
            - Performance được sắp xếp theo thời gian tạo (mới nhất trước)
            - Nếu nhóm nhảy chưa có performance nào, trả về danh sách rỗng []
            
            **Ví dụ sử dụng:**
            - GET /performances/dancers/456 - Xem tất cả performance của nhóm nhảy ID 456
            """)
    ResponseEntity<List<PerformanceResponse>> getAllPerformanceOfDancer(@PathVariable long dancerId) {
        return ResponseEntity.ok(performanceService.getAllPerformanceOfDancer(dancerId));
    }

    @PatchMapping("/update/{performanceId}")
    @Operation(
            summary = "Cập nhật performance",
            description =
                    """
            **Roles:** DANCER hoặc CHOREOGRAPHER (Owner của performance)
            
            Provider cập nhật thông tin performance của chính mình.
            
            **Path Parameters:**
            - `performanceId`: ID của performance cần cập nhật
            
            **Request Body:**
            Gửi `PerformanceRequest` với các field muốn cập nhật:
            - `description`: Mô tả mới (bắt buộc nếu gửi)
            - `images`: Danh sách URL ảnh mới (bắt buộc nếu gửi, ít nhất 1 ảnh)
            - `videos`: Danh sách URL video mới (bắt buộc nếu gửi, ít nhất 1 video)
            
            **Validation:**
            - Chỉ owner của performance mới có quyền cập nhật
            - `description` không được để trống
            - Phải có ít nhất 1 image HOẶC 1 video
            
            **Response:**
            Trả về `ResponseData` với:
            - `code`: 200 (OK)
            - `message`: Thông báo cập nhật thành công
            - `result`: Thông tin performance đã được cập nhật
            
            **Lưu ý:**
            - Nếu performance đã được approve, sau khi update có thể cần staff review lại
            - Tất cả field trong request body sẽ được thay thế hoàn toàn (không merge)
            - Nếu muốn giữ nguyên một field, không gửi field đó trong request
            
            **Mục đích:**
            - Sửa lỗi thông tin sai
            - Cập nhật videos/ảnh chất lượng tốt hơn
            - Cải thiện mô tả để thu hút khách hàng hơn
            """)
    ResponseEntity<ResponseData> updatePerformance(
            @PathVariable long performanceId, @Valid @RequestBody PerformanceRequest performanceRequest) {
        return ResponseEntity.ok(performanceService.updatePerformance(performanceId, performanceRequest));
    }

    @PatchMapping("/delete/{performanceId}")
    @Operation(
            summary = "Xóa performance",
            description =
                    """
            **Roles:** DANCER hoặc CHOREOGRAPHER (Owner của performance)
            
            Provider xóa performance của chính mình khỏi portfolio.
            
            **Path Parameters:**
            - `performanceId`: ID của performance cần xóa
            
            **Validation:**
            - Chỉ owner của performance mới có quyền xóa
            - Performance phải tồn tại
            
            **Response:**
            Trả về `ResponseData` với:
            - `code`: 200 (OK)
            - `message`: Thông báo xóa thành công
            - `result`: null hoặc thông tin performance đã xóa
            
            **Hành động:**
            - Performance sẽ bị xóa khỏi database
            - Không còn hiển thị trên profile của provider
            - Customer không còn thấy performance này khi xem profile
            
            **Lưu ý:**
            - Hành động này không thể hoàn tác (permanent delete)
            - Nếu muốn ẩn tạm thời, có thể yêu cầu staff reject thay vì xóa
            - Xóa performance có thể ảnh hưởng đến độ tin cậy của provider
            
            **Mục đích:**
            - Xóa performance không còn phù hợp
            - Dọn dẹp portfolio
            - Loại bỏ nội dung không mong muốn
            """)
    ResponseEntity<ResponseData> deletePerformance(@PathVariable long performanceId) {
        return ResponseEntity.ok(performanceService.deletePerformance(performanceId));
    }

    @GetMapping("/me")
    @Operation(
            summary = "Lấy tất cả performance của user hiện tại",
            description =
                    """
            **Roles:** DANCER hoặc CHOREOGRAPHER
            
            Lấy danh sách tất cả performance của user hiện tại (bao gồm cả performance đã được approve, 
            đang chờ duyệt, hoặc bị flagged).
            
            **Response:**
            Trả về danh sách `PerformanceResponse` với mỗi item chứa:
            - `id`: ID của performance
            - `description`: Mô tả về performance
            - `images`: Set các URL ảnh
            - `videos`: Set các URL video
            - `status`: Trạng thái của performance (ACTIVE, FLAGGED, INACTIVE)
            - `createdAt`: Thời gian tạo
            - `updatedAt`: Thời gian cập nhật
            
            **Mục đích:**
            - Provider xem tất cả performance của mình
            - Quản lý portfolio cá nhân
            - Kiểm tra trạng thái của các performance
            
            **Lưu ý:**
            - Trả về tất cả performance bất kể trạng thái
            - Nếu chưa có performance nào, trả về danh sách rỗng []
            """)
    ResponseEntity<List<PerformanceResponse>> getMyPerformances() {
        return ResponseEntity.ok(performanceService.getMyPerformances());
    }

    @PostMapping("/{performanceId}/resubmit")
    @Operation(
            summary = "Gửi lại performance bị flagged",
            description =
                    """
            **Roles:** DANCER hoặc CHOREOGRAPHER (Owner của performance)
            
            Provider gửi lại performance đã bị staff đánh dấu là PERFORMANCE_FLAGGED để xét duyệt lại.
            
            **Path Parameters:**
            - `performanceId`: ID của performance cần gửi lại
            
            **Validation:**
            - Chỉ owner của performance mới có quyền resubmit
            - Performance phải có status là PERFORMANCE_FLAGGED
            
            **Response:**
            Trả về `ResponseData` với:
            - `code`: 200 (OK)
            - `message`: Thông báo gửi lại thành công
            
            **Hành động:**
            - Performance sẽ được set lại status thành PERFORMANCE_ACTIVE
            - Staff sẽ nhận được notification để review lại
            
            **Mục đích:**
            - Provider có thể sửa chữa và gửi lại performance bị reject
            - Cải thiện chất lượng nội dung
            - Tăng cơ hội được approve
            
            **Lưu ý:**
            - Chỉ có thể resubmit performance đã bị flagged
            - Nên cập nhật nội dung trước khi resubmit
            """)
    ResponseEntity<ResponseData> resubmitPerformance(@PathVariable long performanceId) {
        return ResponseEntity.ok(performanceService.resubmitPerformance(performanceId));
    }

    @PatchMapping("/{performanceId}/review")
    @Operation(
            summary = "Staff duyệt hoặc từ chối performance",
            description =
                    """
            **Roles:** STAFF
            
            Staff approve hoặc deny performance của provider.
            
            **Path Parameters:**
            - `performanceId`: ID của performance cần review
            
            **Query Parameters:**
            - `action`: Hành động cần thực hiện (approve hoặc deny)
            
            **Response:**
            Trả về `ResponseData` với:
            - `code`: 200 (OK)
            - `message`: Thông báo review thành công
            
            **Hành động:**
            - Nếu `action=approve`: Performance sẽ được set thành PERFORMANCE_ACTIVE
            - Nếu `action=deny`: Performance sẽ được set thành PERFORMANCE_FLAGGED
            
            **Mục đích:**
            - Staff quản lý chất lượng nội dung trên platform
            - Đảm bảo performance phù hợp với tiêu chuẩn
            - Bảo vệ trải nghiệm người dùng
            
            **Lưu ý:**
            - Chỉ staff mới có quyền review performance
            - Action phải là 'approve' hoặc 'deny'
            """)
    ResponseEntity<ResponseData> reviewPerformance(
            @PathVariable long performanceId, @RequestParam String action) {
        return ResponseEntity.ok(performanceService.reviewPerformance(performanceId, action));
    }

    @GetMapping("/pending")
    @Operation(
            summary = "Lấy tất cả performance đang chờ duyệt",
            description =
                    """
            **Roles:** STAFF
            
            Staff lấy danh sách tất cả performance đang ở trạng thái PENDING để duyệt.
            
            **Response:**
            Trả về danh sách `PerformanceResponse` với mỗi item chứa:
            - `id`: ID của performance
            - `description`: Mô tả về performance
            - `images`: Set các URL ảnh
            - `videos`: Set các URL video
            - `status`: Trạng thái PERFORMANCE_PENDING
            - `createdAt`: Thời gian tạo
            - `updatedAt`: Thời gian cập nhật
            - Thông tin dancer hoặc choreographer (owner của performance)
            
            **Mục đích:**
            - Staff xem danh sách performance cần duyệt
            - Quản lý và kiểm duyệt nội dung
            - Đảm bảo chất lượng nội dung trên platform
            
            **Lưu ý:**
            - Chỉ trả về các performance có status là PERFORMANCE_PENDING
            - Performance được sắp xếp theo thời gian tạo (mới nhất trước)
            - Nếu không có performance nào đang chờ duyệt, trả về danh sách rỗng []
            
            **Luồng xử lý:**
            1. Staff xem danh sách performance pending
            2. Staff review từng performance
            3. Staff approve (PERFORMANCE_ACTIVE) hoặc deny (PERFORMANCE_FLAGGED)
            4. Provider nhận notification về kết quả review
            """)
    ResponseEntity<List<PerformanceResponse>> getAllPendingPerformances() {
        return ResponseEntity.ok(performanceService.getAllPendingPerformances());
    }
}
