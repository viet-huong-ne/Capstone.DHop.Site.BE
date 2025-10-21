package capstone.dhop.site.dto.request.choreographer;

import capstone.dhop.site.dto.request.booking.BookingExtraServiceRequest;
import capstone.dhop.site.dto.request.training.TrainingSessionRequest;
import capstone.dhop.site.exception.ErrorKey;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import lombok.Builder;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import static capstone.dhop.site.exception.ErrorConstant.TRAINING_SESSION_NOT_NULL;

@Getter
@Builder
public class ChoreographyBookingRequest {
    @Schema(example = "id biên đạo")
    private Long choreographerId;

    @Schema(example = "truyền id của phường vô cho t")
    private Long areaId;

    @Schema(example = "điền nều muốn tập địa điểm riêng")
    private String location;

    private String detail;
    @ErrorKey({
            @ErrorKey.Mapping(constraint = NotNull.class, error = TRAINING_SESSION_NOT_NULL),
            @ErrorKey.Mapping(constraint = NotEmpty.class, error = TRAINING_SESSION_NOT_NULL)
    })
    @NotEmpty
    private List<TrainingSessionRequest> trainingSessionRequests;

    private List<BookingExtraServiceRequest> bookingExtraServiceRequests;
}
