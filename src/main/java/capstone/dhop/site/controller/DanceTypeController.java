package capstone.dhop.site.controller;

import static org.springframework.http.ResponseEntity.ok;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.danceType.DanceTypeRequest;
import capstone.dhop.site.dto.response.DanceTypeResponse;
import capstone.dhop.site.service.interfaces.DanceTypeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/dance-types")
@Tag(name = "Dance Type Controller")
class DanceTypeController {

    private final DanceTypeService danceTypeService;

    @GetMapping
    @Operation(summary = "Get all dance type")
    ResponseEntity<List<DanceTypeResponse>> findAll() {
        return ResponseEntity.ok(danceTypeService.getAllDanceType());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get dance type by id")
    ResponseEntity<DanceTypeResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(danceTypeService.getDanceTypeById(id));
    }

    @PostMapping("/dance-types")
    @PreAuthorize("hasRole('STAFF') || hasRole('ADMIN')")
    @Operation(summary = "Create new dance type")
    ResponseEntity<DanceTypeResponse> createDanceType(@RequestBody DanceTypeRequest request) {
        return ResponseEntity.status(201).body(danceTypeService.createDanceType(request));
    }

    @PutMapping("/dance-types/{id}")
    @PreAuthorize("hasRole('STAFF')|| hasRole('ADMIN')")
    @Operation(summary = "Update existing dance type")
    ResponseEntity<DanceTypeResponse> updateDanceType(@PathVariable long id, @RequestBody DanceTypeRequest request) {
        return ok(danceTypeService.updateDanceType(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('STAFF')|| hasRole('ADMIN')")
    @Operation(summary = "Deactivate dance type")
    ResponseEntity<ResponseData> deactivateDanceType(@PathVariable Long id) {
        danceTypeService.deleteDanceType(id);
        return ResponseEntity.ok(ResponseData.builder()
                .code(null)
                .message("Xoá thành công")
                .result(null)
                .build());
    }
}
