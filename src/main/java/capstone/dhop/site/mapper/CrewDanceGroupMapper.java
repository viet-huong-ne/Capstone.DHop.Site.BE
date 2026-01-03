package capstone.dhop.site.mapper;

import capstone.dhop.site.dto.response.dancer.CrewDanceGroupResponse;
import capstone.dhop.site.model.CrewDanceGroup;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.service.interfaces.CrewAvailabilityService;

/**
 * Mapper class để convert CrewDanceGroup entity sang CrewDanceGroupResponse DTO
 * Bao gồm đầy đủ thông tin về activation status, work status, và booking info
 */
public class CrewDanceGroupMapper {

    /**
     * Build CrewDanceGroupResponse từ CrewDanceGroup entity với đầy đủ thông tin
     *
     * @param crew CrewDanceGroup entity
     * @param crewAvailabilityService Service để count active bookings
     * @return CrewDanceGroupResponse với đầy đủ thông tin
     */
    public static CrewDanceGroupResponse buildResponse(
            CrewDanceGroup crew, CrewAvailabilityService crewAvailabilityService) {
        if (crew == null) {
            return null;
        }

        // ✅ Lấy activation status
        String activationStatusName = crew.getActivationStatus() != null
                ? crew.getActivationStatus().getStatusName()
                : null;
        boolean isActivated = StatusEnum.DANCE_CREW_ACTIVATED.getName().equals(activationStatusName);
        String activationDisplay = isActivated ? "Đã kích hoạt" : "Chưa kích hoạt";

        // ✅ Lấy work status
        String workStatusName = crew.getWorkStatus() != null
                ? crew.getWorkStatus().getStatusName()
                : null;
        String workDisplay = getWorkStatusDisplay(workStatusName);

        // ✅ Đếm số booking active
        long activeCount = crewAvailabilityService != null
                ? crewAvailabilityService.countActiveBookings(crew.getId())
                : 0L;
        boolean canAccept = isActivated && !StatusEnum.DANCE_CREW_FULL.getName().equals(workStatusName);

        return CrewDanceGroupResponse.builder()
                .crewId(crew.getId())
                .dancerName(crew.getDancerName())
                .sex(crew.isSex())
                .description(crew.getDescription())
                .dancerId(crew.getDancer() != null ? crew.getDancer().getId() : null)
                // ✅ Activation Status
                .activationStatus(activationStatusName)
                .activationStatusDisplay(activationDisplay)
                .isActivated(isActivated)
                // ✅ Work Status
                .workStatus(workStatusName)
                .workStatusDisplay(workDisplay)
                // ✅ Booking Info
                .activeBookingCount((int) activeCount)
                .canAcceptNewBooking(canAccept)
                .maxActiveBookings(3)
                // Legacy fields (backward compatibility)
                .dancerStatus(crew.getStatus() != null ? crew.getStatus().getDescription() : null)
                .statusEnumName(crew.getStatus() != null ? crew.getStatus().getStatusName() : null)
                .build();
    }

    /**
     * Build CrewDanceGroupResponse từ CrewDanceGroup entity (không có service)
     * Dùng khi không cần count active bookings (ví dụ: list view đơn giản)
     *
     * @param crew CrewDanceGroup entity
     * @return CrewDanceGroupResponse với thông tin cơ bản (không có activeBookingCount)
     */
    public static CrewDanceGroupResponse buildResponseWithoutBookingCount(CrewDanceGroup crew) {
        if (crew == null) {
            return null;
        }

        // ✅ Lấy activation status
        String activationStatusName = crew.getActivationStatus() != null
                ? crew.getActivationStatus().getStatusName()
                : null;
        boolean isActivated = StatusEnum.DANCE_CREW_ACTIVATED.getName().equals(activationStatusName);
        String activationDisplay = isActivated ? "Đã kích hoạt" : "Chưa kích hoạt";

        // ✅ Lấy work status
        String workStatusName = crew.getWorkStatus() != null
                ? crew.getWorkStatus().getStatusName()
                : null;
        String workDisplay = getWorkStatusDisplay(workStatusName);

        // Không có service nên không thể count, set default
        boolean canAccept = isActivated && !StatusEnum.DANCE_CREW_FULL.getName().equals(workStatusName);

        return CrewDanceGroupResponse.builder()
                .crewId(crew.getId())
                .dancerName(crew.getDancerName())
                .sex(crew.isSex())
                .description(crew.getDescription())
                .dancerId(crew.getDancer() != null ? crew.getDancer().getId() : null)
                // ✅ Activation Status
                .activationStatus(activationStatusName)
                .activationStatusDisplay(activationDisplay)
                .isActivated(isActivated)
                // ✅ Work Status
                .workStatus(workStatusName)
                .workStatusDisplay(workDisplay)
                // ✅ Booking Info (default values)
                .activeBookingCount(0) // Không có service nên không thể count
                .canAcceptNewBooking(canAccept)
                .maxActiveBookings(3)
                // Legacy fields (backward compatibility)
                .dancerStatus(crew.getStatus() != null ? crew.getStatus().getDescription() : null)
                .statusEnumName(crew.getStatus() != null ? crew.getStatus().getStatusName() : null)
                .build();
    }

    /**
     * Helper method: Get work status display text
     */
    private static String getWorkStatusDisplay(String workStatusName) {
        if (workStatusName == null) {
            return "N/A";
        }
        return switch (workStatusName) {
            case "DANCE_CREW_AVAILABLE" -> "Đang rảnh";
            case "DANCE_CREW_BUSY" -> "Đang bận";
            case "DANCE_CREW_FULL" -> "Đầy tải";
            default -> "N/A";
        };
    }

}

