package capstone.dhop.site.controller;


import capstone.dhop.site.dto.response.dancer.CrewDanceGroupResponse;
import capstone.dhop.site.dto.request.dancer.CrewDanceGroupRequest;
import capstone.dhop.site.service.interfaces.CrewDanceGroupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/dancer")
@Tag(name = "Dancer Controller")
public class DancerController {

    private final CrewDanceGroupService crewDanceGroupService;

    @PostMapping("/crew/members")
    @Operation(summary = "Create dancer crew members (no booking)")
    public ResponseEntity<List<CrewDanceGroupResponse>> createCrewMembers(@RequestBody CrewDanceGroupRequest request) {
        var responses = crewDanceGroupService.createDancerMembers(request);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/crew/members")
    @Operation(summary = "Get all crew members for a dancer")
    public ResponseEntity<List<CrewDanceGroupResponse>> getCrewMembers(@RequestParam("dancerId") Long dancerId) {
        var responses = crewDanceGroupService.getCrewMembers(dancerId);
        return ResponseEntity.ok(responses);
    }

    @PutMapping("/crew/members")
    @Operation(summary = "Update a crew member status/name")
    public ResponseEntity<CrewDanceGroupResponse> updateCrewMember(@RequestBody CrewDanceGroupRequest request) {
        var response = crewDanceGroupService.updateDancerMembers(request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/crew/members")
    @Operation(summary = "Disable a crew member (set INACTIVE)")
    public ResponseEntity<Void> disableCrewMember(@RequestBody CrewDanceGroupRequest request) {
        crewDanceGroupService.disableDancerMembers(request);
        return ResponseEntity.noContent().build();
    }

}
