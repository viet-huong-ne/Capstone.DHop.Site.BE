package capstone.dhop.site.controller;

import capstone.dhop.site.service.implement.StaffServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/staff")
@Slf4j(topic = "Staff Controller")
public class StaffController {

    private final StaffServiceImpl staffService;

    @GetMapping
    public ResponseEntity<List<Object>> getAllPendingApprovalChoreographer() {
        return ResponseEntity.ok(staffService.findAllPendingChoreographers());
    }
}
