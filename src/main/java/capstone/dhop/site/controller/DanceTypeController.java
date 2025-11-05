package capstone.dhop.site.controller;

import capstone.dhop.site.dto.response.DanceTypeResponse;
import capstone.dhop.site.service.interfaces.DanceTypeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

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
}
