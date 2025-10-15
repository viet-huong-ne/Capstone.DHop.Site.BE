package capstone.dhop.site.controller;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.performance.PerformanceRequest;
import capstone.dhop.site.dto.response.performance.PerformanceResponse;
import capstone.dhop.site.service.interfaces.PerformanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/performances")
@Tag(name = "Performance Controller")
class PerformanceController {

    private final PerformanceService performanceService;

    @PostMapping
    @Operation(summary = "Submit performance for staff approve")
    ResponseEntity<ResponseData> submitPerformance(@RequestBody PerformanceRequest performanceRequest) {
        return ResponseEntity.ok(performanceService.submitPerformance(performanceRequest));
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Get all performance of user")
    ResponseEntity<List<PerformanceResponse>> getAllPerformance(@PathVariable long userId) {
        return ResponseEntity.ok(performanceService.getAllPerformance(userId));
    }

    @PatchMapping("/update/{id}")
    @Operation(summary = "Update performance")
    ResponseEntity<ResponseData> updatePerformance(
            @PathVariable long id, @RequestBody PerformanceRequest performanceRequest) {
        return ResponseEntity.ok(performanceService.updatePerformance(id, performanceRequest));
    }

    @PatchMapping("/flag/{id}")
    @Operation(summary = "Flag performance")
    ResponseEntity<ResponseData> flagPerformance(@PathVariable long id) {
        return ResponseEntity.ok(performanceService.flagPerformance(id));
    }

    @PatchMapping("/delete/{id}")
    @Operation(summary = "Delete performance")
    ResponseEntity<ResponseData> deletePerformance(@PathVariable long id) {
        return ResponseEntity.ok(performanceService.deletePerformance(id));
    }
}
