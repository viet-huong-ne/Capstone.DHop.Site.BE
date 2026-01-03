package capstone.dhop.site.dto.request.booking;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request DTO để Dancer reject booking.
 *
 * <p><b>Dành cho:</b> DANCER (Provider) - Nhóm nhảy từ chối booking
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request để Dancer reject booking")
public class DancerBookingRejectRequest {

    @NotNull(message = "Booking ID không được để trống")
    @Positive(message = "Booking ID phải là số dương")
    @Schema(example = "123", description = "ID của booking cần reject")
    private Long bookingId;
}

