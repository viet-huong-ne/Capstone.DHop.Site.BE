package capstone.dhop.site.controller;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.performance.PerformanceRequest;
import capstone.dhop.site.service.interfaces.PerformanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
