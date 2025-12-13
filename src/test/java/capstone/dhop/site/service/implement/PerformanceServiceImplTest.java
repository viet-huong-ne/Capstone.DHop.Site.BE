package capstone.dhop.site.service.implement;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.performance.PerformanceRequest;
import capstone.dhop.site.dto.response.performance.PerformanceResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.model.Choreography;
import capstone.dhop.site.model.Dancer;
import capstone.dhop.site.model.Performance;
import capstone.dhop.site.model.Role;
import capstone.dhop.site.model.Status;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.enums.RoleEnum;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.PerformanceRepository;
import capstone.dhop.site.service.interfaces.AuthService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("PerformanceServiceImpl Unit Tests")
class PerformanceServiceImplTest {

    @Mock private AuthService authService;
    @Mock private PerformanceRepository performanceRepository;
    @Mock private StatusHelperService statusHelperService;

    @InjectMocks private PerformanceServiceImpl performanceService;

    private User dancerUser;
    private User choreographerUser;
    private Dancer dancer;
    private Choreography choreography;
    private Status performanceActiveStatus;
    private Status performanceInactiveStatus;
    private Status performanceFlaggedStatus;
    private PerformanceRequest performanceRequest;
    private Performance performance;

    @BeforeEach
    void setUp() {
        // Setup status
        performanceActiveStatus = Status.builder()
                .statusType("PERFORMANCE")
                .statusName("PERFORMANCE_ACTIVE")
                .build();
        performanceActiveStatus.setId(1L);

        performanceInactiveStatus = Status.builder()
                .statusType("PERFORMANCE")
                .statusName("PERFORMANCE_INACTIVE")
                .build();
        performanceInactiveStatus.setId(2L);

        performanceFlaggedStatus = Status.builder()
                .statusType("PERFORMANCE")
                .statusName("PERFORMANCE_FLAGGED")
                .build();
        performanceFlaggedStatus.setId(3L);

        // Setup dancer
        dancer = Dancer.builder()
                .about("Professional dancer")
                .build();
        dancer.setId(1L);

        // Setup choreography
        choreography = Choreography.builder()
                .build();
        choreography.setId(2L);

        // Setup dancer user
        Role dancerRole = Role.builder().name(RoleEnum.DANCER).build();
        dancerRole.setId(1L);

        dancerUser = User.builder()
                .userUUID(UUID.randomUUID().toString())
                .name("Dancer User")
                .email("dancer@example.com")
                .dancer(dancer)
                .build();
        dancerUser.setId(1L);
        dancerUser.setRoles(Set.of(dancerRole));

        // Setup choreographer user
        Role choreographyRole = Role.builder().name(RoleEnum.CHOREOGRAPHY).build();
        choreographyRole.setId(2L);

        choreographerUser = User.builder()
                .userUUID(UUID.randomUUID().toString())
                .name("Choreographer User")
                .email("choreographer@example.com")
                .choreography(choreography)
                .build();
        choreographerUser.setId(2L);
        choreographerUser.setRoles(Set.of(choreographyRole));

        // Setup performance request
        performanceRequest = PerformanceRequest.builder()
                .description("Amazing performance")
                .images(List.of("image1.jpg", "image2.jpg"))
                .videos(List.of("video1.mp4", "video2.mp4"))
                .build();

        // Setup performance
        performance = Performance.builder()
                .description("Amazing performance")
                .images(new HashSet<>(List.of("image1.jpg", "image2.jpg")))
                .videos(new HashSet<>(List.of("video1.mp4", "video2.mp4")))
                .dancer(dancer)
                .choreographer(null)
                .status(performanceActiveStatus)
                .build();
        performance.setId(1L);
    }

    // ==================== submitPerformance() Happy Path Tests ====================

    @Test
    @DisplayName("submitPerformance should successfully save performance for DANCER role")
    void testSubmitPerformance_DancerRole_Success() {
        // Arrange
        when(authService.getCurrentUser()).thenReturn(dancerUser);
        when(statusHelperService.get(StatusEnum.PERFORMANCE_ACTIVE))
                .thenReturn(performanceActiveStatus);
        when(performanceRepository.save(any(Performance.class))).thenReturn(performance);

        // Act
        ResponseData result = performanceService.submitPerformance(performanceRequest);

        // Assert
        assertNotNull(result);
        assertEquals("Thành công", result.getMessage());
        verify(authService, times(1)).getCurrentUser();
        verify(statusHelperService, times(1)).get(StatusEnum.PERFORMANCE_ACTIVE);
        verify(performanceRepository, times(1)).save(any(Performance.class));
    }

    @Test
    @DisplayName("submitPerformance should successfully save performance for CHOREOGRAPHY role")
    void testSubmitPerformance_ChoreographyRole_Success() {
        // Arrange
        when(authService.getCurrentUser()).thenReturn(choreographerUser);
        when(statusHelperService.get(StatusEnum.PERFORMANCE_ACTIVE))
                .thenReturn(performanceActiveStatus);
        when(performanceRepository.save(any(Performance.class))).thenReturn(performance);

        // Act
        ResponseData result = performanceService.submitPerformance(performanceRequest);

        // Assert
        assertNotNull(result);
        assertEquals("Thành công", result.getMessage());
        verify(performanceRepository, times(1)).save(any(Performance.class));
    }

    @Test
    @DisplayName("submitPerformance should create Performance with correct dancer for DANCER role")
    void testSubmitPerformance_DancerRole_VerifyPerformanceData() {
        // Arrange
        when(authService.getCurrentUser()).thenReturn(dancerUser);
        when(statusHelperService.get(StatusEnum.PERFORMANCE_ACTIVE))
                .thenReturn(performanceActiveStatus);
        when(performanceRepository.save(any(Performance.class))).thenReturn(performance);

        // Act
        performanceService.submitPerformance(performanceRequest);

        // Assert
        ArgumentCaptor<Performance> performanceCaptor = ArgumentCaptor.forClass(Performance.class);
        verify(performanceRepository).save(performanceCaptor.capture());
        Performance savedPerformance = performanceCaptor.getValue();
        assertEquals(dancer.getId(), savedPerformance.getDancer().getId());
        assertNull(savedPerformance.getChoreographer());
        assertEquals("Amazing performance", savedPerformance.getDescription());
    }

    @Test
    @DisplayName("submitPerformance should create Performance with correct choreographer for CHOREOGRAPHY role")
    void testSubmitPerformance_ChoreographyRole_VerifyPerformanceData() {
        // Arrange
        when(authService.getCurrentUser()).thenReturn(choreographerUser);
        when(statusHelperService.get(StatusEnum.PERFORMANCE_ACTIVE))
                .thenReturn(performanceActiveStatus);
        when(performanceRepository.save(any(Performance.class))).thenReturn(performance);

        // Act
        performanceService.submitPerformance(performanceRequest);

        // Assert
        ArgumentCaptor<Performance> performanceCaptor = ArgumentCaptor.forClass(Performance.class);
        verify(performanceRepository).save(performanceCaptor.capture());
        Performance savedPerformance = performanceCaptor.getValue();
        assertEquals(choreography.getId(), savedPerformance.getChoreographer().getId());
        assertNull(savedPerformance.getDancer());
    }

    @Test
    @DisplayName("submitPerformance should handle null images by creating empty set")
    void testSubmitPerformance_NullImages_Success() {
        // Arrange
        PerformanceRequest requestWithNullImages = PerformanceRequest.builder()
                .description("Performance without images")
                .images(null)
                .videos(List.of("video1.mp4"))
                .build();

        when(authService.getCurrentUser()).thenReturn(dancerUser);
        when(statusHelperService.get(StatusEnum.PERFORMANCE_ACTIVE))
                .thenReturn(performanceActiveStatus);
        when(performanceRepository.save(any(Performance.class))).thenReturn(performance);

        // Act
        ResponseData result = performanceService.submitPerformance(requestWithNullImages);

        // Assert
        assertNotNull(result);
        ArgumentCaptor<Performance> performanceCaptor = ArgumentCaptor.forClass(Performance.class);
        verify(performanceRepository).save(performanceCaptor.capture());
        Performance savedPerformance = performanceCaptor.getValue();
        assertTrue(savedPerformance.getImages().isEmpty());
    }

    @Test
    @DisplayName("submitPerformance should handle null videos by creating empty set")
    void testSubmitPerformance_NullVideos_Success() {
        // Arrange
        PerformanceRequest requestWithNullVideos = PerformanceRequest.builder()
                .description("Performance without videos")
                .images(List.of("image1.jpg"))
                .videos(null)
                .build();

        when(authService.getCurrentUser()).thenReturn(dancerUser);
        when(statusHelperService.get(StatusEnum.PERFORMANCE_ACTIVE))
                .thenReturn(performanceActiveStatus);
        when(performanceRepository.save(any(Performance.class))).thenReturn(performance);

        // Act
        ResponseData result = performanceService.submitPerformance(requestWithNullVideos);

        // Assert
        assertNotNull(result);
        ArgumentCaptor<Performance> performanceCaptor = ArgumentCaptor.forClass(Performance.class);
        verify(performanceRepository).save(performanceCaptor.capture());
        Performance savedPerformance = performanceCaptor.getValue();
        assertTrue(savedPerformance.getVideos().isEmpty());
    }

    // ==================== updatePerformance() Happy Path Tests ====================

    @Test
    @DisplayName("updatePerformance should successfully update performance for DANCER role")
    void testUpdatePerformance_DancerRole_Success() {
        // Arrange
        long performanceId = 1L;
        when(authService.getCurrentUser()).thenReturn(dancerUser);
        when(performanceRepository.belongsToDancer(performanceId, dancer.getId()))
                .thenReturn(true);
        when(performanceRepository.findByPerformanceId(performanceId))
                .thenReturn(Optional.of(performance));
        when(performanceRepository.save(any(Performance.class))).thenReturn(performance);

        // Act
        ResponseData result = performanceService.updatePerformance(performanceId, performanceRequest);

        // Assert
        assertNotNull(result);
        assertEquals("Cập nhật thành công", result.getMessage());
        verify(performanceRepository, times(1)).findByPerformanceId(performanceId);
        verify(performanceRepository, times(1)).save(any(Performance.class));
    }

    @Test
    @DisplayName("updatePerformance should successfully update performance for CHOREOGRAPHY role")
    void testUpdatePerformance_ChoreographyRole_Success() {
        // Arrange
        long performanceId = 1L;
        Performance choreographyPerformance = Performance.builder()
                .description("Old description")
                .choreographer(choreography)
                .dancer(null)
                .status(performanceActiveStatus)
                .images(new HashSet<>())
                .videos(new HashSet<>())
                .build();
        choreographyPerformance.setId(performanceId);

        when(authService.getCurrentUser()).thenReturn(choreographerUser);
        when(performanceRepository.belongsToChoreographer(performanceId, choreography.getId()))
                .thenReturn(true);
        when(performanceRepository.findByPerformanceId(performanceId))
                .thenReturn(Optional.of(choreographyPerformance));
        when(performanceRepository.save(any(Performance.class))).thenReturn(choreographyPerformance);

        // Act
        ResponseData result = performanceService.updatePerformance(performanceId, performanceRequest);

        // Assert
        assertNotNull(result);
        assertEquals("Cập nhật thành công", result.getMessage());
        verify(performanceRepository, times(1)).findByPerformanceId(performanceId);
        verify(performanceRepository, times(1)).save(any(Performance.class));
    }

    @Test
    @DisplayName("updatePerformance should update description correctly")
    void testUpdatePerformance_UpdateDescription_Success() {
        // Arrange
        long performanceId = 1L;
        String newDescription = "Updated description";
        PerformanceRequest updateRequest = PerformanceRequest.builder()
                .description(newDescription)
                .images(List.of("new_image.jpg"))
                .videos(List.of("new_video.mp4"))
                .build();

        when(authService.getCurrentUser()).thenReturn(dancerUser);
        when(performanceRepository.belongsToDancer(performanceId, dancer.getId()))
                .thenReturn(true);
        when(performanceRepository.findByPerformanceId(performanceId))
                .thenReturn(Optional.of(performance));
        when(performanceRepository.save(any(Performance.class))).thenReturn(performance);

        // Act
        performanceService.updatePerformance(performanceId, updateRequest);

        // Assert
        ArgumentCaptor<Performance> performanceCaptor = ArgumentCaptor.forClass(Performance.class);
        verify(performanceRepository).save(performanceCaptor.capture());
        Performance savedPerformance = performanceCaptor.getValue();
        assertEquals(newDescription, savedPerformance.getDescription());
    }

    @Test
    @DisplayName("updatePerformance should update images and videos correctly")
    void testUpdatePerformance_UpdateMediaFiles_Success() {
        // Arrange
        long performanceId = 1L;
        List<String> newImages = List.of("new_image1.jpg", "new_image2.jpg");
        List<String> newVideos = List.of("new_video1.mp4");
        PerformanceRequest updateRequest = PerformanceRequest.builder()
                .description("Updated description")
                .images(newImages)
                .videos(newVideos)
                .build();

        when(authService.getCurrentUser()).thenReturn(dancerUser);
        when(performanceRepository.belongsToDancer(performanceId, dancer.getId()))
                .thenReturn(true);
        when(performanceRepository.findByPerformanceId(performanceId))
                .thenReturn(Optional.of(performance));
        when(performanceRepository.save(any(Performance.class))).thenReturn(performance);

        // Act
        performanceService.updatePerformance(performanceId, updateRequest);

        // Assert
        ArgumentCaptor<Performance> performanceCaptor = ArgumentCaptor.forClass(Performance.class);
        verify(performanceRepository).save(performanceCaptor.capture());
        Performance savedPerformance = performanceCaptor.getValue();
        assertEquals(2, savedPerformance.getImages().size());
        assertEquals(1, savedPerformance.getVideos().size());
    }

    // ==================== deletePerformance() Happy Path Tests ====================

    @Test
    @DisplayName("deletePerformance should successfully delete performance for DANCER role")
    void testDeletePerformance_DancerRole_Success() {
        // Arrange
        long performanceId = 1L;
        when(authService.getCurrentUser()).thenReturn(dancerUser);
        when(performanceRepository.belongsToDancer(performanceId, dancer.getId()))
                .thenReturn(true);
        when(performanceRepository.findByPerformanceId(performanceId))
                .thenReturn(Optional.of(performance));
        when(performanceRepository.save(any(Performance.class))).thenReturn(performance);

        // Act
        ResponseData result = performanceService.deletePerformance(performanceId);

        // Assert
        assertNotNull(result);
        assertEquals("Xóa thành công", result.getMessage());
        verify(performanceRepository, times(1)).findByPerformanceId(performanceId);
        verify(performanceRepository, times(1)).save(any(Performance.class));
    }

    @Test
    @DisplayName("deletePerformance should successfully delete performance for CHOREOGRAPHY role")
    void testDeletePerformance_ChoreographyRole_Success() {
        // Arrange
        long performanceId = 1L;
        Performance choreographyPerformance = Performance.builder()
                .description("Choreography performance")
                .choreographer(choreography)
                .dancer(null)
                .status(performanceActiveStatus)
                .images(new HashSet<>())
                .videos(new HashSet<>())
                .build();
        choreographyPerformance.setId(performanceId);

        when(authService.getCurrentUser()).thenReturn(choreographerUser);
        when(performanceRepository.belongsToChoreographer(performanceId, choreography.getId()))
                .thenReturn(true);
        when(performanceRepository.findByPerformanceId(performanceId))
                .thenReturn(Optional.of(choreographyPerformance));
        when(performanceRepository.save(any(Performance.class))).thenReturn(choreographyPerformance);
        when(statusHelperService.get(StatusEnum.PERFORMANCE_INACTIVE))
                .thenReturn(performanceInactiveStatus);

        // Act
        ResponseData result = performanceService.deletePerformance(performanceId);

        // Assert
        assertNotNull(result);
        assertEquals("Xóa thành công", result.getMessage());
    }

    @Test
    @DisplayName("deletePerformance should set status to INACTIVE")
    void testDeletePerformance_SetStatusToInactive() {
        // Arrange
        long performanceId = 1L;
        when(authService.getCurrentUser()).thenReturn(dancerUser);
        when(performanceRepository.belongsToDancer(performanceId, dancer.getId()))
                .thenReturn(true);
        when(performanceRepository.findByPerformanceId(performanceId))
                .thenReturn(Optional.of(performance));
        when(statusHelperService.get(StatusEnum.PERFORMANCE_INACTIVE))
                .thenReturn(performanceInactiveStatus);
        when(performanceRepository.save(any(Performance.class))).thenReturn(performance);

        // Act
        performanceService.deletePerformance(performanceId);

        // Assert
        ArgumentCaptor<Performance> performanceCaptor = ArgumentCaptor.forClass(Performance.class);
        verify(performanceRepository).save(performanceCaptor.capture());
        Performance savedPerformance = performanceCaptor.getValue();
        assertEquals(performanceInactiveStatus.getId(), savedPerformance.getStatus().getId());
    }

    // ==================== flagPerformance() Happy Path Tests ====================

    @Test
    @DisplayName("flagPerformance should successfully flag performance")
    void testFlagPerformance_Success() {
        // Arrange
        long performanceId = 1L;
        when(performanceRepository.findByPerformanceId(performanceId))
                .thenReturn(Optional.of(performance));
        when(statusHelperService.get(StatusEnum.PERFORMANCE_FLAGGED))
                .thenReturn(performanceFlaggedStatus);
        when(performanceRepository.save(any(Performance.class))).thenReturn(performance);

        // Act
        ResponseData result = performanceService.flagPerformance(performanceId);

        // Assert
        assertNotNull(result);
        assertEquals("Successfully flagged performance", result.getMessage());
        verify(performanceRepository, times(1)).findByPerformanceId(performanceId);
        verify(performanceRepository, times(1)).save(any(Performance.class));
    }

    @Test
    @DisplayName("flagPerformance should set status to FLAGGED")
    void testFlagPerformance_SetStatusToFlagged() {
        // Arrange
        long performanceId = 1L;
        when(performanceRepository.findByPerformanceId(performanceId))
                .thenReturn(Optional.of(performance));
        when(statusHelperService.get(StatusEnum.PERFORMANCE_FLAGGED))
                .thenReturn(performanceFlaggedStatus);
        when(performanceRepository.save(any(Performance.class))).thenReturn(performance);

        // Act
        performanceService.flagPerformance(performanceId);

        // Assert
        ArgumentCaptor<Performance> performanceCaptor = ArgumentCaptor.forClass(Performance.class);
        verify(performanceRepository).save(performanceCaptor.capture());
        Performance savedPerformance = performanceCaptor.getValue();
        assertEquals(performanceFlaggedStatus.getId(), savedPerformance.getStatus().getId());
    }

    // ==================== getPerformances() Happy Path Tests ====================

    @Test
    @DisplayName("getAllPerformanceOfChoreography should return list of performances")
    void testGetAllPerformanceOfChoreography_Success() {
        // Arrange
        long choreographyId = 2L;
        List<Performance> performanceList = List.of(performance);
        when(performanceRepository.findByChoreographerId(choreographyId, "PERFORMANCE_ACTIVE"))
                .thenReturn(performanceList);

        // Act
        List<PerformanceResponse> result =
                performanceService.getAllPerformanceOfChoreography(choreographyId);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(performanceRepository, times(1)).findByChoreographerId(choreographyId, "PERFORMANCE_ACTIVE");
    }

    @Test
    @DisplayName("getAllPerformanceOfChoreography should return empty list when no performances exist")
    void testGetAllPerformanceOfChoreography_EmptyList() {
        // Arrange
        long choreographyId = 2L;
        when(performanceRepository.findByChoreographerId(choreographyId, "PERFORMANCE_ACTIVE"))
                .thenReturn(List.of());

        // Act
        List<PerformanceResponse> result =
                performanceService.getAllPerformanceOfChoreography(choreographyId);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertEquals(0, result.size());
    }

    @Test
    @DisplayName("getAllPerformanceOfDancer should return list of performances")
    void testGetAllPerformanceOfDancer_Success() {
        // Arrange
        long dancerId = 1L;
        List<Performance> performanceList = List.of(performance);
        when(performanceRepository.findByDancerId(dancerId, "PERFORMANCE_ACTIVE"))
                .thenReturn(performanceList);

        // Act
        List<PerformanceResponse> result = performanceService.getAllPerformanceOfDancer(dancerId);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(performanceRepository, times(1)).findByDancerId(dancerId, "PERFORMANCE_ACTIVE");
    }

    @Test
    @DisplayName("getAllPerformanceOfDancer should return empty list when no performances exist")
    void testGetAllPerformanceOfDancer_EmptyList() {
        // Arrange
        long dancerId = 1L;
        when(performanceRepository.findByDancerId(dancerId, "PERFORMANCE_ACTIVE"))
                .thenReturn(List.of());

        // Act
        List<PerformanceResponse> result = performanceService.getAllPerformanceOfDancer(dancerId);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertEquals(0, result.size());
    }

    // ==================== submitPerformance() Error Tests ====================

    @Test
    @DisplayName("submitPerformance should handle user with no DANCER or CHOREOGRAPHY role")
    void testSubmitPerformance_NoRelevantRole_Success() {
        // Arrange - User with no DANCER/CHOREOGRAPHY role
        User regularUser = User.builder()
                .userUUID(UUID.randomUUID().toString())
                .name("Regular User")
                .build();
        regularUser.setId(3L);
        Role userRole = Role.builder().name(RoleEnum.USER).build();
        regularUser.setRoles(Set.of(userRole));

        when(authService.getCurrentUser()).thenReturn(regularUser);
        when(statusHelperService.get(StatusEnum.PERFORMANCE_ACTIVE))
                .thenReturn(performanceActiveStatus);
        when(performanceRepository.save(any(Performance.class))).thenReturn(performance);

        // Act
        ResponseData result = performanceService.submitPerformance(performanceRequest);

        // Assert
        assertNotNull(result);
        assertEquals("Thành công", result.getMessage());
        // Both dancer and choreographer should be null
        ArgumentCaptor<Performance> performanceCaptor = ArgumentCaptor.forClass(Performance.class);
        verify(performanceRepository).save(performanceCaptor.capture());
        Performance savedPerformance = performanceCaptor.getValue();
        assertNull(savedPerformance.getDancer());
        assertNull(savedPerformance.getChoreographer());
    }

    // ==================== updatePerformance() Error Tests ====================

    @Test
    @DisplayName("updatePerformance should throw exception when performance not found")
    void testUpdatePerformance_PerformanceNotFound_ThrowException() {
        // Arrange
        long performanceId = 999L;
        when(authService.getCurrentUser()).thenReturn(dancerUser);
        when(performanceRepository.belongsToDancer(performanceId, dancer.getId()))
                .thenReturn(true);
        when(performanceRepository.findByPerformanceId(performanceId))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ApplicationException.class,
                () -> performanceService.updatePerformance(performanceId, performanceRequest));
        verify(performanceRepository, times(1)).findByPerformanceId(performanceId);
        verify(performanceRepository, never()).save(any());
    }

    @Test
    @DisplayName("updatePerformance should throw exception when user is not owner (DANCER)")
    void testUpdatePerformance_UnauthorizedDancer_ThrowException() {
        // Arrange
        long performanceId = 1L;
        when(authService.getCurrentUser()).thenReturn(dancerUser);
        when(performanceRepository.belongsToDancer(performanceId, dancer.getId()))
                .thenReturn(false);

        // Act & Assert
        assertThrows(ApplicationException.class,
                () -> performanceService.updatePerformance(performanceId, performanceRequest));
        verify(performanceRepository, never()).findByPerformanceId(performanceId);
        verify(performanceRepository, never()).save(any());
    }

    @Test
    @DisplayName("updatePerformance should throw exception when user is not owner (CHOREOGRAPHY)")
    void testUpdatePerformance_UnauthorizedChoreography_ThrowException() {
        // Arrange
        long performanceId = 1L;
        when(authService.getCurrentUser()).thenReturn(choreographerUser);
        when(performanceRepository.belongsToChoreographer(performanceId, choreography.getId()))
                .thenReturn(false);

        // Act & Assert
        assertThrows(ApplicationException.class,
                () -> performanceService.updatePerformance(performanceId, performanceRequest));
        verify(performanceRepository, never()).findByPerformanceId(performanceId);
        verify(performanceRepository, never()).save(any());
    }

    // ==================== deletePerformance() Error Tests ====================

    @Test
    @DisplayName("deletePerformance should throw exception when performance not found")
    void testDeletePerformance_PerformanceNotFound_ThrowException() {
        // Arrange
        long performanceId = 999L;
        when(authService.getCurrentUser()).thenReturn(dancerUser);
        when(performanceRepository.belongsToDancer(performanceId, dancer.getId()))
                .thenReturn(true);
        when(performanceRepository.findByPerformanceId(performanceId))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ApplicationException.class,
                () -> performanceService.deletePerformance(performanceId));
        verify(performanceRepository, times(1)).findByPerformanceId(performanceId);
        verify(performanceRepository, never()).save(any());
    }

    @Test
    @DisplayName("deletePerformance should throw exception when user is not owner (DANCER)")
    void testDeletePerformance_UnauthorizedDancer_ThrowException() {
        // Arrange
        long performanceId = 1L;
        when(authService.getCurrentUser()).thenReturn(dancerUser);
        when(performanceRepository.belongsToDancer(performanceId, dancer.getId()))
                .thenReturn(false);

        // Act & Assert
        assertThrows(ApplicationException.class,
                () -> performanceService.deletePerformance(performanceId));
        verify(performanceRepository, never()).findByPerformanceId(performanceId);
        verify(performanceRepository, never()).save(any());
    }

    @Test
    @DisplayName("deletePerformance should throw exception when user is not owner (CHOREOGRAPHY)")
    void testDeletePerformance_UnauthorizedChoreography_ThrowException() {
        // Arrange
        long performanceId = 1L;
        when(authService.getCurrentUser()).thenReturn(choreographerUser);
        when(performanceRepository.belongsToChoreographer(performanceId, choreography.getId()))
                .thenReturn(false);

        // Act & Assert
        assertThrows(ApplicationException.class,
                () -> performanceService.deletePerformance(performanceId));
        verify(performanceRepository, never()).findByPerformanceId(performanceId);
        verify(performanceRepository, never()).save(any());
    }

    // ==================== flagPerformance() Error Tests ====================

    @Test
    @DisplayName("flagPerformance should throw exception when performance not found")
    void testFlagPerformance_PerformanceNotFound_ThrowException() {
        // Arrange
        long performanceId = 999L;
        when(performanceRepository.findByPerformanceId(performanceId))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ApplicationException.class,
                () -> performanceService.flagPerformance(performanceId));
        verify(performanceRepository, times(1)).findByPerformanceId(performanceId);
        verify(performanceRepository, never()).save(any());
    }
}

