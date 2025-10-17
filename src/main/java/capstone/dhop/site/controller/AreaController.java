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
@Tag(name = "Area Controller")
class AreaController {

    private final AreaService areaService;

    @GetMapping
    @Operation(summary = "Get all area")
    ResponseEntity<List<AreaResponse>> getAllAreas() {
        return ResponseEntity.ok(areaService.getAreas());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get area by id")
    ResponseEntity<AreaResponse> getAreaById(@PathVariable Long id) {
        return ResponseEntity.ok(areaService.getAreaById(id));
    }
}
