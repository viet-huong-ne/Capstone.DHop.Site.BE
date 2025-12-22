package capstone.dhop.site.controller;

import capstone.dhop.site.dto.request.extra_service.CreateExtraServiceRequest;
import capstone.dhop.site.dto.request.extra_service.DeleteExtraServiceRequest;
import capstone.dhop.site.dto.request.extra_service.UpdateExtraServiceListRequest;
import capstone.dhop.site.dto.response.extra_service.ExtraServiceResponse;
import capstone.dhop.site.service.interfaces.ExtraServiceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/extraservice")
@Tag(
        name = "Extra Service Controller",
        description =
                """
        API quản lý dịch vụ thêm (Extra Service) của Dancer / Choreographer.

        **Ví dụ extra service:**
        - Thuê thêm quay phim, chụp ảnh
        - Thuê thêm giờ tập, thuê phòng tập, hỗ trợ makeup, v.v.

        **Các chức năng chính:**
        - Lấy danh sách extra service của một provider
        - Tạo nhiều extra service cùng lúc
        - Cập nhật danh sách extra service
        - Xóa nhiều extra service
        """)
class ExtraServiceController {
    private final ExtraServiceService extraServiceService;

    @GetMapping()
    @Operation(
            summary = "Lấy danh sách extra service của Dancer/Biên đạo",
            description =
                    """
            **Roles:** Public / USER (tùy rule)

            Lấy danh sách dịch vụ thêm (extra service) của một provider (dancer/choreographer).
            Nếu không truyền `userId` có thể sẽ ngầm hiểu là current user (tùy implement trong service).

            **Query Parameters:**
            - `userId` (optional): ID user (dancer/choreographer) muốn lấy danh sách extra service

            **Response (`List<ExtraServiceResponse>`):**
            - Danh sách dịch vụ thêm với thông tin: id, name, description, price, unit, status, ...
            """)
    public ResponseEntity<List<ExtraServiceResponse>> getExtraService(@RequestParam(required = false) Long userId) {
        return ResponseEntity.ok(extraServiceService.getExtraServiceOfDancerOrChoreographer(userId));
    }

    @PostMapping("/create-multiple")
    @Operation(
            summary = "Tạo nhiều extra service cùng lúc cho provider",
            description =
                    """
            **Roles:** DANCER, CHOREOGRAPHER

            Cho phép tạo nhiều dịch vụ thêm trong một lần gọi API (dùng cho màn cấu hình dịch vụ của provider).

            **Request Body (`CreateExtraServiceRequest`):**
            - Thông tin owner (userId / providerId) và danh sách extra service cần tạo.

            **Response (`List<ExtraServiceResponse>`):**
            - Danh sách extra service vừa được tạo.
            """)
    public ResponseEntity<List<ExtraServiceResponse>> createExtraServices(
            @RequestBody CreateExtraServiceRequest request) {
        List<ExtraServiceResponse> responses = extraServiceService.createExtraServices(request);
        return ResponseEntity.status(201).body(responses);
    }

    @PutMapping("/update-multiple")
    @Operation(
            summary = "Cập nhật danh sách extra service",
            description =
                    """
            **Roles:** DANCER, CHOREOGRAPHER

            Cập nhật thông tin nhiều extra service (tên, giá, mô tả, trạng thái, ...) trong một lần gọi.

            **Request Body (`UpdateExtraServiceListRequest`):**
            - Danh sách các extra service kèm id và thông tin mới.

            **Response (`List<ExtraServiceResponse>`):**
            - Danh sách extra service sau khi cập nhật.
            """)
    public ResponseEntity<List<ExtraServiceResponse>> updateExtraServices(
            @RequestBody UpdateExtraServiceListRequest request) {
        List<ExtraServiceResponse> responses = extraServiceService.updateExtraServices(request);
        return ResponseEntity.ok(responses);
    }

    @DeleteMapping("/delete-multiple")
    @Operation(
            summary = "Xóa nhiều extra service",
            description =
                    """
            **Roles:** DANCER, CHOREOGRAPHER

            Xóa (thường là soft-delete) nhiều extra service trong một lần gọi.

            **Request Body (`DeleteExtraServiceRequest`):**
            - Danh sách id extra service cần xóa.
            """)
    public ResponseEntity<Void> deleteExtraServices(@RequestBody DeleteExtraServiceRequest request) {
        extraServiceService.deleteExtraServices(request);
        return ResponseEntity.noContent().build();
    }
}
