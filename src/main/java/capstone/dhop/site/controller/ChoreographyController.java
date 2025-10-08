package capstone.dhop.site.controller;

import capstone.dhop.site.dto.response.TrainningSessionResponse;
import capstone.dhop.site.service.interfaces.ChoreographyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequiredArgsConstructor
@RequestMapping("/choreography")
@Tag(name = "Choreography Controller")
public class ChoreographyController {
    private final ChoreographyService chreographyService;
    @GetMapping("/schedule")
    @Operation(summary = "lấy các booking của biên đạo trong khoảng thời gian")
    public ResponseEntity<ArrayList<TrainningSessionResponse>> getChoreographyBookingSchedule(@PathVariable Long id) {
        ArrayList<TrainningSessionResponse> responses = chreographyService.getChoreographyBookingSchedule(id);
        return ResponseEntity.ok(responses);
    }
}
