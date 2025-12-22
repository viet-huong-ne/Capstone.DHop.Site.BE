package capstone.dhop.site.controller;

import capstone.dhop.site.dto.response.area.AreaResponse;
import capstone.dhop.site.service.interfaces.AreaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/areas")
@Tag(
        name = "Area Controller",
        description =
                """
        API public lấy danh sách khu vực (Area) cho FE dùng trong các form/filter.

        **Use case chính:**
        - Hiển thị danh sách khu vực trong form tạo booking
        - Lọc dancer/choreographer theo khu vực
        - Hiển thị thông tin khu vực tại profile provider
        """)
class AreaController {

    private final AreaService areaService;

    @GetMapping
    @Operation(
            summary = "Lấy tất cả khu vực đang hoạt động",
            description =
                    """
            **Roles:** Public

            Lấy full danh sách area để FE hiển thị trong các form select, filter.

            **Response (`List<AreaResponse>`):**
            - `id`, `name`, `type` (CITY/DISTRICT/...), `parentId` (nếu có), `status`, ...
            """)
    ResponseEntity<List<AreaResponse>> getAllAreas() {
        return ResponseEntity.ok(areaService.getAreas());
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Lấy chi tiết một khu vực theo ID",
            description =
                    """
            **Roles:** Public

            Lấy thông tin chi tiết của một area.

            **Path Parameters:**
            - `id`: ID khu vực

            **Response (`AreaResponse`):**
            - Thông tin khu vực tương ứng.
            """)
    ResponseEntity<AreaResponse> getAreaById(@PathVariable Long id) {
        return ResponseEntity.ok(areaService.getAreaById(id));
    }
}
