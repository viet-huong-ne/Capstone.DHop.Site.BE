package capstone.dhop.site.controller;

import capstone.dhop.site.dto.response.area.AreaResponse;
import capstone.dhop.site.service.interfaces.AreaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/areas")
@Tag(name = "Area Controller")
public class AreaController {

    private final AreaService areaService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all area")
    public ResponseEntity<List<AreaResponse>> getAllAreas() {
        return ResponseEntity.ok(areaService.getAreas());
    }

    @GetMapping("/")
    @PreAuthorize("hasAuthority('CREATE_AREA')")
    public ResponseEntity<List<AreaResponse>> getAllAreasByStatus(@RequestParam("cityName") String cityName) {
        return ResponseEntity.ok(areaService.getAreasByCity(cityName));
    }
}
