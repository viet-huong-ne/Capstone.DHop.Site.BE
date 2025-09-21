package capstone.dhop.site.controller;

import capstone.dhop.site.model.Role;
import capstone.dhop.site.model.enums.RoleEnum;
import capstone.dhop.site.service.interfaces.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/roles")
@Tag(name = "Role Controller")
public class RoleController {

    private final RoleService roleService;

    @GetMapping("/all")
    @Operation(summary = "Lấy tất cả vai trò trong hệ thống")
    public ResponseEntity<List<RoleEnum>> getAllRole() {
        return ResponseEntity.ok(roleService.getAllRole());
    }

    @GetMapping("/")
    @Operation(summary = "Tìm vai trò theo tên")
    public ResponseEntity<Role> findRoleByRoleName(@RequestParam RoleEnum roleEnum) {
        return ResponseEntity.ok(roleService.findRoleByName(roleEnum));
    }
}
