package capstone.dhop.site.controller;

import capstone.dhop.site.dto.response.choreographer.EventTypeResponse;
import capstone.dhop.site.service.interfaces.EventTypeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/event-types")
@Tag(name = "Event Type Controller")
class EventTypeController {
    private final EventTypeService eventTypeService;

    @GetMapping
    @Operation(summary = "Lấy tất cả loại hình sự kiện")
    public ResponseEntity<List<EventTypeResponse>> getAllEventTypes() {
        return ResponseEntity.ok(eventTypeService.getAllEventTypes());
    }

    @GetMapping("/active")
    @Operation(summary = "Lấy các loại hình sự kiện đang active")
    public ResponseEntity<List<EventTypeResponse>> getActiveEventTypes() {
        return ResponseEntity.ok(eventTypeService.getActiveEventTypes());
    }
}

