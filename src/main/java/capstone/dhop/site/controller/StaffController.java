package capstone.dhop.site.controller;

import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.dto.response.dancer.DancerResponse;
import capstone.dhop.site.service.interfaces.StaffService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/staff")
@Slf4j(topic = "Staff Controller")
@Tag(name = "Staff Controller")
public class StaffController {

    private final StaffService staffService;

    @GetMapping
    public ResponseEntity<PageResponse<List<DancerResponse>>> getAllPendingApprovalDancers
            (
                    @RequestParam(defaultValue = "0", required = false) int pageNo,
                    @Min(10) @RequestParam(defaultValue = "20") int pageSize,
                    @RequestParam(required = false) String sortBy) {
        return ResponseEntity.ok(staffService.getAllPendingApprovalsDancers(pageNo, pageSize, sortBy));
    }
}
