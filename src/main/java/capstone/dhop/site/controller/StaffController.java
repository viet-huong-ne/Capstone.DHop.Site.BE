package capstone.dhop.site.controller;

import static org.springframework.http.ResponseEntity.ok;

import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.staff.ApprovalAction;
import capstone.dhop.site.dto.response.chat.ChatMessageResponse;
import capstone.dhop.site.dto.response.chat.ComplainConversationResponse;
import capstone.dhop.site.dto.response.choreographer.ChoreographerResponse;
import capstone.dhop.site.dto.response.dancer.DancerResponse;
import capstone.dhop.site.dto.response.performance.PerformanceResponse;
import capstone.dhop.site.service.interfaces.StaffService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller quản lý các chức năng của Staff.
 *
 * <h3>Mục đích:</h3>
 * <p>
 * Cung cấp các API để Staff quản lý và duyệt các nội dung trong hệ thống:
 * </p>
 * <ul>
 *   <li><b>Duyệt Provider:</b> Approve/reject đăng ký của DANCER và CHOREOGRAPHER</li>
 *   <li><b>Duyệt Performance:</b> Xem và duyệt video/ảnh biểu diễn của Provider</li>
 *   <li><b>Quản lý Complain:</b> Xem và xử lý các khiếu nại từ user</li>
 *   <li><b>Quản lý Report:</b> Xem các báo cáo từ user</li>
 * </ul>
 *
 * <h3>Luồng duyệt Provider:</h3>
 * <ol>
 *   <li>Provider đăng ký và điền thông tin → Status PENDING</li>
 *   <li>Staff xem danh sách pending → Review thông tin</li>
 *   <li>Staff approve/reject → Provider nhận notification</li>
 *   <li>Nếu approve, Provider có thể sử dụng hệ thống</li>
 * </ol>
 *
 * <h3>Luồng duyệt Performance:</h3>
 * <ol>
 *   <li>Provider submit performance → Status PENDING</li>
 *   <li>Staff xem performance → Review nội dung</li>
 *   <li>Staff approve/reject → Performance hiển thị công khai hoặc bị từ chối</li>
 * </ol>
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/staff")
@Slf4j(topic = "Staff Controller")
@Tag(name = "Staff Controller", description = "API quản lý và duyệt nội dung cho Staff")
class StaffController {

    private final StaffService staffService;

    @GetMapping("/dancers/pending")
    @Operation(
            summary = "Lấy danh sách nhóm nhảy đang chờ duyệt",
            description =
                    """
            **Roles:** STAFF, ADMIN
            
            Staff xem danh sách các nhóm nhảy (DANCER) đang chờ được duyệt sau khi đăng ký và điền thông tin.
            
            **Query Parameters:**
            - `pageNo`: Số trang (mặc định: 1)
            - `pageSize`: Số items mỗi trang (mặc định: 20, tối thiểu: 10)
            - `sortBy`: Sort field và direction (optional, ví dụ: "createdAt,DESC")
            
            **Response:**
            Trả về `PageResponse` với:
            - Danh sách `DancerResponse` của các nhóm nhảy đang pending
            - Thông tin pagination (pageNo, pageSize, totalPage, totalElements)
            
            **Mục đích:**
            - Staff review thông tin nhóm nhảy trước khi approve
            - Kiểm tra tính hợp lệ của thông tin đăng ký
            - Quản lý danh sách provider mới
            
            **Lưu ý:**
            - Chỉ hiển thị các nhóm nhảy có status PENDING
            - Sau khi approve/reject, nhóm nhảy sẽ không còn trong danh sách này
            """)
    ResponseEntity<PageResponse<List<DancerResponse>>> getAllPendingApprovalDancers(
            @RequestParam(defaultValue = "1", required = false) int pageNo,
            @Min(10) @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String sortBy) {
        return ok(staffService.getPendingDancers(pageNo, pageSize, sortBy));
    }

    @GetMapping("/choreographers/pending")
    @Operation(
            summary = "Lấy danh sách biên đạo viên đang chờ duyệt",
            description =
                    """
            **Roles:** STAFF, ADMIN
            
            Staff xem danh sách các biên đạo viên (CHOREOGRAPHER) đang chờ được duyệt sau khi đăng ký và điền thông tin.
            
            **Query Parameters:**
            - `pageNo`: Số trang (mặc định: 1)
            - `pageSize`: Số items mỗi trang (mặc định: 20, tối thiểu: 10)
            - `sortBy`: Sort field và direction (optional)
            
            **Response:**
            Trả về `PageResponse` với:
            - Danh sách `ChoreographerResponse` của các biên đạo viên đang pending
            - Thông tin pagination
            
            **Mục đích:**
            - Staff review thông tin biên đạo viên trước khi approve
            - Kiểm tra tính hợp lệ của thông tin đăng ký
            - Quản lý danh sách provider mới
            
            **Lưu ý:** Tương tự như `/dancers/pending` nhưng cho biên đạo viên.
            """)
    ResponseEntity<PageResponse<List<ChoreographerResponse>>> getAllPendingApprovalChoreographers(
            @RequestParam(defaultValue = "1", required = false) int pageNo,
            @Min(10) @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String sortBy) {
        return ok(staffService.getPendingChoreographers(pageNo, pageSize, sortBy));
    }

    @PutMapping("/dancers/{id}/approval")
    @Operation(
            summary = "Duyệt hoặc từ chối nhóm nhảy",
            description =
                    """
            **Roles:** STAFF, ADMIN
            
            Staff duyệt (approve) hoặc từ chối (reject) đăng ký của một nhóm nhảy.
            
            **Path Parameters:**
            - `id`: ID của nhóm nhảy cần duyệt (bắt buộc)
            
            **Query Parameters:**
            - `action`: Hành động duyệt (bắt buộc)
              - `APPROVE`: Duyệt đăng ký → Nhóm nhảy có thể sử dụng hệ thống
              - `REJECT`: Từ chối đăng ký → Nhóm nhảy không thể sử dụng hệ thống
            
            **Response:**
            Trả về `ResponseData` với:
            - `code`: 200 (OK)
            - `message`: Thông báo kết quả duyệt
            - `result`: Thông tin nhóm nhảy đã được cập nhật
            
            **Luồng sau khi duyệt:**
            1. Nếu APPROVE: Nhóm nhảy nhận notification, có thể đăng nhập và sử dụng hệ thống
            2. Nếu REJECT: Nhóm nhảy nhận notification, không thể sử dụng hệ thống
            
            **Lưu ý:**
            - Chỉ có thể duyệt các nhóm nhảy đang ở trạng thái PENDING
            - Sau khi duyệt, không thể thay đổi quyết định (cần liên hệ admin nếu có sai sót)
            """)
    ResponseEntity<ResponseData> processApprovalDancer(@PathVariable Long id, @RequestParam ApprovalAction action) {
        return ok(staffService.processApprovalDancer(id, action));
    }

    @PutMapping("/choreographer/{id}/approval")
    @Operation(
            summary = "Duyệt hoặc từ chối biên đạo viên",
            description =
                    """
            **Roles:** STAFF, ADMIN
            
            Staff duyệt (approve) hoặc từ chối (reject) đăng ký của một biên đạo viên.
            
            **Path Parameters:**
            - `id`: ID của biên đạo viên cần duyệt (bắt buộc)
            
            **Query Parameters:**
            - `action`: Hành động duyệt (bắt buộc)
              - `APPROVE`: Duyệt đăng ký
              - `REJECT`: Từ chối đăng ký
            
            **Response:** Tương tự như `/dancers/{id}/approval` nhưng cho biên đạo viên.
            
            **Lưu ý:** Tương tự như duyệt nhóm nhảy.
            """)
    ResponseEntity<ResponseData> processApprovalChoreographer(
            @PathVariable Long id, @RequestParam ApprovalAction action) {
        return ok(staffService.processApprovalChoreographer(id, action));
    }

    @GetMapping("/choreographers/performances/{id}")
    @Operation(
            summary = "Xem danh sách performance của biên đạo viên (Staff)",
            description =
                    """
            **Roles:** STAFF, ADMIN
            
            Staff xem danh sách tất cả performance (bao gồm cả pending) của một biên đạo viên để review và duyệt.
            
            **Path Parameters:**
            - `id`: ID của biên đạo viên (choreography) cần xem performance
            
            **Response:**
            Trả về danh sách `PerformanceResponse` (không phân trang) với:
            - Tất cả performance của biên đạo viên (cả approved và pending)
            - Thông tin chi tiết: description, images, videos, createdAt, status
            
            **Mục đích:**
            - Staff review performance trước khi approve
            - Kiểm tra chất lượng nội dung
            - Đảm bảo performance phù hợp với tiêu chuẩn hệ thống
            
            **Lưu ý:**
            - Khác với API public, API này hiển thị cả performance pending
            - Staff có thể xem chi tiết để quyết định approve/reject
            """)
    ResponseEntity<List<PerformanceResponse>> viewPerformanceOfChoreographer(@PathVariable long id) {
        return ok(staffService.viewPerformanceOfChoreographer(id));
    }

    @GetMapping("/dancers/performances/{id}")
    @Operation(
            summary = "Xem danh sách performance của nhóm nhảy (Staff)",
            description =
                    """
            **Roles:** STAFF, ADMIN
            
            Staff xem danh sách tất cả performance (bao gồm cả pending) của một nhóm nhảy để review và duyệt.
            
            **Path Parameters:**
            - `id`: ID của nhóm nhảy (dancer) cần xem performance
            
            **Response:** Tương tự như `/choreographers/performances/{id}` nhưng cho nhóm nhảy.
            
            **Mục đích:** Tương tự như xem performance của biên đạo viên.
            """)
    ResponseEntity<List<PerformanceResponse>> viewPerformanceOfDancer(@PathVariable long id) {
        return ok(staffService.viewPerformanceOfDancer(id));
    }

    @GetMapping("/report")
    @Operation(
            summary = "Lấy danh sách các báo cáo từ user",
            description =
                    """
            **Roles:** STAFF, ADMIN
            
            Staff xem danh sách tất cả các báo cáo (report) mà user đã gửi lên hệ thống.
            
            **Response:**
            Trả về danh sách `ChatMessageResponse` (không phân trang) với:
            - Thông tin các tin nhắn báo cáo từ user
            - Nội dung báo cáo, người gửi, thời gian gửi
            
            **Mục đích:**
            - Staff xem và xử lý các báo cáo từ user
            - Theo dõi các vấn đề trong hệ thống
            - Phản hồi và giải quyết khiếu nại
            
            **Lưu ý:**
            - Chỉ hiển thị các tin nhắn được đánh dấu là report
            - Staff có thể xem chi tiết để quyết định cách xử lý
            """)
    ResponseEntity<List<ChatMessageResponse>> getReport() {
        return ok(staffService.getAllReportConversation());
    }

    @GetMapping("/complain-conversations")
    @Operation(
            summary = "Xem cuộc trò chuyện khiếu nại giữa 2 user",
            description =
                    """
            **Roles:** STAFF, ADMIN
            
            Staff xem toàn bộ cuộc trò chuyện giữa 2 user liên quan đến một khiếu nại (complain).
            
            **Query Parameters:**
            - `user1`: ID của user thứ nhất (bắt buộc)
            - `user2`: ID của user thứ hai (bắt buộc)
            
            **Response:**
            Trả về `ComplainConversationResponse` với:
            - Thông tin complain
            - Toàn bộ cuộc trò chuyện giữa 2 user
            - Các tin nhắn liên quan đến khiếu nại
            
            **Mục đích:**
            - Staff xem chi tiết cuộc trò chuyện để hiểu rõ vấn đề
            - Đánh giá và đưa ra quyết định xử lý khiếu nại
            - Làm bằng chứng để giải quyết tranh chấp
            
            **Lưu ý:**
            - Chỉ hiển thị các tin nhắn liên quan đến complain giữa 2 user này
            - Staff cần có quyền để xem cuộc trò chuyện của user khác
            """)
    ResponseEntity<ComplainConversationResponse> getComplainConversation(
            @RequestParam long user1, @RequestParam long user2) {
        return ok(staffService.getComplainChat(user1, user2));
    }
}
