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
        return ResponseEntity.status(201).body(performanceService.submitPerformance(performanceRequest));
    }

    @GetMapping("/choreographers/{choreographyId}")
    @Operation(summary = "Get all performance of choreography")
    ResponseEntity<List<PerformanceResponse>> getAllPerformanceOfChoreography(@PathVariable long choreographyId) {
        return ResponseEntity.ok(performanceService.getAllPerformanceOfChoreography(choreographyId));
    }

    @GetMapping("/dancers/{dancerId}")
    @Operation(summary = "Get all performance of dancer")
    ResponseEntity<List<PerformanceResponse>> getAllPerformanceOfDancer(@PathVariable long dancerId) {
        return ResponseEntity.ok(performanceService.getAllPerformanceOfDancer(dancerId));
    }

    @PatchMapping("/update/{performanceId}")
    @Operation(summary = "Update performance")
    ResponseEntity<ResponseData> updatePerformance(
            @PathVariable long performanceId, @RequestBody PerformanceRequest performanceRequest) {
        return ResponseEntity.ok(performanceService.updatePerformance(performanceId, performanceRequest));
    }

    @PatchMapping("/flag/{performanceId}")
    @Operation(summary = "Flag performance")
    ResponseEntity<ResponseData> flagPerformance(@PathVariable long performanceId) {
        return ResponseEntity.ok(performanceService.flagPerformance(performanceId));
    }

    @PatchMapping("/delete/{performanceId}")
    @Operation(summary = "Delete performance")
    ResponseEntity<ResponseData> deletePerformance(@PathVariable long performanceId) {
        return ResponseEntity.ok(performanceService.deletePerformance(performanceId));
    }
}
