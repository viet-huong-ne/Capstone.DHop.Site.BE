package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.request.area.AreaRequest;
import capstone.dhop.site.dto.response.area.AreaResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.Area;
import capstone.dhop.site.model.Booking;
import capstone.dhop.site.model.Status;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.AreaRepository;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AreaServiceImplTest {

    @Mock
    private AreaRepository areaRepository;

    @Mock
    private StatusHelperService statusHelperService;

    @InjectMocks
    private AreaServiceImpl areaService;

    @Test
    @DisplayName("Create Area: Should save area with ACTIVE status")
    void createArea_Success() {
        // Arrange
        AreaRequest request = AreaRequest.builder()
                .city("HCM")
                .ward("District 1")
                .build();

        Status activeStatus = new Status();
        activeStatus.setId(1L);

        // Giả lập Area sau khi save (có ID)
        Area savedArea = new Area();
        savedArea.setId(10L);
        savedArea.setCity("HCM");
        savedArea.setWard("District 1");
        savedArea.setStatus(activeStatus);

        // Mock behavior
        when(statusHelperService.get(StatusEnum.AREA_ACTIVE)).thenReturn(activeStatus);
        when(areaRepository.save(any(Area.class))).thenReturn(savedArea);

        // Act
        AreaResponse response = areaService.createArea(request);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getCity()).isEqualTo("HCM");

        // Verify: Đảm bảo save đã được gọi
        verify(areaRepository, times(1)).save(any(Area.class));
    }

    @Test
    @DisplayName("Update Area: Should update fields when ID exists")
    void updateArea_Success() {
        // Arrange
        Long id = 1L;
        AreaRequest request = AreaRequest.builder()
                .city("HCM")
                .ward("District 1")
                .build();

        Area existingArea = new Area();
        existingArea.setId(id);
        existingArea.setCity("Old City");

        when(areaRepository.findById(id)).thenReturn(Optional.of(existingArea));

        // Act
        areaService.updateArea(id, request);

        // Assert
        assertThat(existingArea.getCity()).isEqualTo("HCM");
        verify(areaRepository).save(existingArea);
    }

    @Test
    @DisplayName("Update Area: Should throw exception when ID not found")
    void updateArea_NotFound_ShouldThrowException() {
        // Arrange
        Long id = 999L;
        AreaRequest request = AreaRequest.builder()
                .city("HCM")
                .build();
        when(areaRepository.findById(id)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> areaService.updateArea(id, request))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining(ErrorConstant.AREA_NOT_FOUND.getMessage());

        verify(areaRepository, never()).save(any());
    }

    // --- TEST DISABLE (Complex Logic) ---

    @Test
    @DisplayName("Disable Area: Should succeed when no relations exist")
    void disableArea_NoRelations_Success() {
        // Arrange
        Long id = 1L;
        Area area = new Area();
        area.setId(id);
        // Khởi tạo các List/Set rỗng để mô phỏng không có quan hệ
        area.setChoreographers(new HashSet<>());
        area.setDancers(new HashSet<>());
        area.setBookings(new HashSet<>());

        Status inactiveStatus = new Status();
        when(areaRepository.findAllRelationWithId(id)).thenReturn(Optional.of(area));
        when(statusHelperService.get(StatusEnum.AREA_INACTIVE)).thenReturn(inactiveStatus);

        // Act
        areaService.disableArea(id);

        // Assert
        assertThat(area.getStatus()).isEqualTo(inactiveStatus);
        verify(areaRepository).save(area);
    }

    @Test
    @DisplayName("Disable Area: Should throw exception when Area is In Use")
    void disableArea_HasRelations_ShouldThrowException() {
        // Arrange
        Long id = 1L;
        Area area = new Area();
        area.setChoreographers(new HashSet<>());
        area.setDancers(new HashSet<>());
        // Giả lập đang có 1 Booking liên quan
        // (Lưu ý: Bạn cần mock object Booking hoặc dùng constructor tùy entity của bạn)
        area.setBookings(new HashSet<>(List.of(new Booking())));

        when(areaRepository.findAllRelationWithId(id)).thenReturn(Optional.of(area));

        // Act & Assert
        assertThatThrownBy(() -> areaService.disableArea(id))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining(ErrorConstant.AREA_IN_USE.getMessage());

        // Verify: Đảm bảo KHÔNG lưu
        verify(areaRepository, never()).save(any());
    }

    // --- TEST IMPORT ---

    @Test
    @DisplayName("Import Areas: Should skip if city exists")
    void importAreas_CityExists_ShouldSkip() {
        // Arrange
        String city = "Hanoi";
        when(areaRepository.existsByCity(city)).thenReturn(true);

        // Act
        areaService.importAreas(city, List.of("Ba Dinh", "Tay Ho"));

        // Assert
        verify(areaRepository, never()).saveAll(any());
    }

    @Test
    @DisplayName("Import Areas: Should save all if city is new")
    void importAreas_NewCity_ShouldSave() {
        // Arrange
        String city = "Hanoi";
        List<String> wards = List.of("Ba Dinh", "Tay Ho");

        when(areaRepository.existsByCity(city)).thenReturn(false);
        when(statusHelperService.get(StatusEnum.AREA_ACTIVE)).thenReturn(new Status());

        // Act
        areaService.importAreas(city, wards);

        // Assert
        verify(areaRepository, times(1)).saveAll(anyList());
    }
}
