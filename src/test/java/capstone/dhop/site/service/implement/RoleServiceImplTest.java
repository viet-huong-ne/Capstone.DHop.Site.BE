package capstone.dhop.site.service.implement;

import capstone.dhop.site.model.Role;
import capstone.dhop.site.model.enums.RoleEnum;
import capstone.dhop.site.repository.RoleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Role Service Unit Tests")
class RoleServiceImplTest {

    @Mock
    private RoleRepository roleRepository;

    @InjectMocks
    private RoleServiceImpl roleService;

    private Role adminRole;
    private Role userRole;
    private Role staffRole;
    private Role dancerRole;
    private Role choreographyRole;

    @BeforeEach
    void setUp() {
        adminRole = Role.builder().name(RoleEnum.ADMIN).build();
        adminRole.setId(1L);
        userRole = Role.builder().name(RoleEnum.USER).build();
        userRole.setId(2L);
        staffRole = Role.builder().name(RoleEnum.STAFF).build();
        staffRole.setId(3L);
        dancerRole = Role.builder().name(RoleEnum.DANCER).build();
        dancerRole.setId(4L);
        choreographyRole = Role.builder().name(RoleEnum.CHOREOGRAPHY).build();
        choreographyRole.setId(5L);
    }

    // ==================== getAllRole() Tests ====================

    @Test
    @DisplayName("getAllRole should return list of all RoleEnum values")
    void testGetAllRole_Success() {
        // Arrange
        List<Role> roles = List.of(adminRole, userRole, staffRole, dancerRole, choreographyRole);
        when(roleRepository.findAll()).thenReturn(roles);

        // Act
        List<RoleEnum> result = roleService.getAllRole();

        // Assert
        assertNotNull(result);
        assertEquals(5, result.size());
        assertEquals(RoleEnum.ADMIN, result.get(0));
        assertEquals(RoleEnum.USER, result.get(1));
        assertEquals(RoleEnum.STAFF, result.get(2));
        assertEquals(RoleEnum.DANCER, result.get(3));
        assertEquals(RoleEnum.CHOREOGRAPHY, result.get(4));
        verify(roleRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("getAllRole should return empty list when no roles exist")
    void testGetAllRole_Empty() {
        // Arrange
        when(roleRepository.findAll()).thenReturn(List.of());

        // Act
        List<RoleEnum> result = roleService.getAllRole();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertEquals(0, result.size());
        verify(roleRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("getAllRole should return single role when only one exists")
    void testGetAllRole_SingleRole() {
        // Arrange
        when(roleRepository.findAll()).thenReturn(List.of(adminRole));

        // Act
        List<RoleEnum> result = roleService.getAllRole();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(RoleEnum.ADMIN, result.get(0));
        verify(roleRepository, times(1)).findAll();
    }

    // ==================== findRoleByName() Tests ====================

    @Test
    @DisplayName("findRoleByName should return role when it exists")
    void testFindRoleByName_RoleExists() {
        // Arrange
        when(roleRepository.findByName(RoleEnum.ADMIN)).thenReturn(Optional.of(adminRole));

        // Act
        Role result = roleService.findRoleByName(RoleEnum.ADMIN);

        // Assert
        assertNotNull(result);
        assertEquals(adminRole.getId(), result.getId());
        assertEquals(RoleEnum.ADMIN, result.getName());
        verify(roleRepository, times(1)).findByName(RoleEnum.ADMIN);
        verify(roleRepository, never()).save(any());
    }

    @Test
    @DisplayName("findRoleByName should create and return new role when it does not exist")
    void testFindRoleByName_RoleNotExists_CreateNew() {
        // Arrange
        RoleEnum newRole = RoleEnum.STAFF;
        Role newStaffRole = Role.builder().name(RoleEnum.STAFF).build();
        newStaffRole.setId(10L);

        when(roleRepository.findByName(newRole)).thenReturn(Optional.empty());
        when(roleRepository.save(any(Role.class))).thenReturn(newStaffRole);

        // Act
        Role result = roleService.findRoleByName(newRole);

        // Assert
        assertNotNull(result);
        assertEquals(newStaffRole.getId(), result.getId());
        assertEquals(RoleEnum.STAFF, result.getName());
        verify(roleRepository, times(1)).findByName(newRole);
        verify(roleRepository, times(1)).save(any(Role.class));
    }

    @Test
    @DisplayName("findRoleByName should create role with correct name when not found")
    void testFindRoleByName_VerifySavedRole() {
        // Arrange
        RoleEnum roleEnum = RoleEnum.CHOREOGRAPHY;
        Role savedRole = Role.builder().name(RoleEnum.CHOREOGRAPHY).build();
        savedRole.setId(20L);

        when(roleRepository.findByName(roleEnum)).thenReturn(Optional.empty());
        when(roleRepository.save(any(Role.class))).thenReturn(savedRole);

        // Act
        Role result = roleService.findRoleByName(roleEnum);

        // Assert
        assertNotNull(result);
        assertEquals(RoleEnum.CHOREOGRAPHY, result.getName());
        verify(roleRepository, times(1)).save(argThat(role -> role.getName() == roleEnum));
    }

    @Test
    @DisplayName("findRoleByName should return existing role for USER")
    void testFindRoleByName_UserRole() {
        // Arrange
        when(roleRepository.findByName(RoleEnum.USER)).thenReturn(Optional.of(userRole));

        // Act
        Role result = roleService.findRoleByName(RoleEnum.USER);

        // Assert
        assertNotNull(result);
        assertEquals(userRole, result);
        assertEquals(RoleEnum.USER, result.getName());
        verify(roleRepository, times(1)).findByName(RoleEnum.USER);
        verify(roleRepository, never()).save(any());
    }

    @Test
    @DisplayName("findRoleByName should return existing role for DANCER")
    void testFindRoleByName_DancerRole() {
        // Arrange
        when(roleRepository.findByName(RoleEnum.DANCER)).thenReturn(Optional.of(dancerRole));

        // Act
        Role result = roleService.findRoleByName(RoleEnum.DANCER);

        // Assert
        assertNotNull(result);
        assertEquals(dancerRole, result);
        assertEquals(RoleEnum.DANCER, result.getName());
        verify(roleRepository, times(1)).findByName(RoleEnum.DANCER);
        verify(roleRepository, never()).save(any());
    }

    @Test
    @DisplayName("findRoleByName should handle all RoleEnum types")
    void testFindRoleByName_AllRoleTypes() {
        // Arrange
        when(roleRepository.findByName(RoleEnum.ADMIN)).thenReturn(Optional.of(adminRole));
        when(roleRepository.findByName(RoleEnum.USER)).thenReturn(Optional.of(userRole));
        when(roleRepository.findByName(RoleEnum.STAFF)).thenReturn(Optional.of(staffRole));
        when(roleRepository.findByName(RoleEnum.DANCER)).thenReturn(Optional.of(dancerRole));
        when(roleRepository.findByName(RoleEnum.CHOREOGRAPHY))
                .thenReturn(Optional.of(choreographyRole));

        // Act & Assert
        for (RoleEnum roleEnum : RoleEnum.values()) {
            Role result = roleService.findRoleByName(roleEnum);
            assertNotNull(result);
            assertEquals(roleEnum, result.getName());
        }

        verify(roleRepository, times(5)).findByName(any(RoleEnum.class));
        verify(roleRepository, never()).save(any());
    }

    @Test
    @DisplayName("findRoleByName should not call save when role exists")
    void testFindRoleByName_NoSaveWhenExists() {
        // Arrange
        when(roleRepository.findByName(RoleEnum.STAFF)).thenReturn(Optional.of(staffRole));

        // Act
        roleService.findRoleByName(RoleEnum.STAFF);

        // Assert
        verify(roleRepository, times(1)).findByName(RoleEnum.STAFF);
        verify(roleRepository, never()).save(any());
    }

    @Test
    @DisplayName("findRoleByName should call save exactly once when role does not exist")
    void testFindRoleByName_SaveCalledOnce() {
        // Arrange
        Role newRole = Role.builder().name(RoleEnum.ADMIN).build();
        newRole.setId(30L);
        when(roleRepository.findByName(RoleEnum.ADMIN)).thenReturn(Optional.empty());
        when(roleRepository.save(any(Role.class))).thenReturn(newRole);

        // Act
        roleService.findRoleByName(RoleEnum.ADMIN);

        // Assert
        verify(roleRepository, times(1)).save(any(Role.class));
    }

    // ==================== Integration Tests ====================

    @Test
    @DisplayName("findRoleByName followed by getAllRole should include created role")
    void testFindRoleByName_ThenGetAllRole() {
        // Arrange
        Role createdRole = Role.builder().name(RoleEnum.CHOREOGRAPHY).build();
        createdRole.setId(40L);
        when(roleRepository.findByName(RoleEnum.CHOREOGRAPHY)).thenReturn(Optional.empty());
        when(roleRepository.save(any(Role.class))).thenReturn(createdRole);
        when(roleRepository.findAll())
                .thenReturn(
                        List.of(
                                adminRole,
                                userRole,
                                staffRole,
                                dancerRole,
                                createdRole));

        // Act
        Role foundRole = roleService.findRoleByName(RoleEnum.CHOREOGRAPHY);
        List<RoleEnum> allRoles = roleService.getAllRole();

        // Assert
        assertNotNull(foundRole);
        assertTrue(allRoles.contains(RoleEnum.CHOREOGRAPHY));
        assertEquals(5, allRoles.size());
    }
}

