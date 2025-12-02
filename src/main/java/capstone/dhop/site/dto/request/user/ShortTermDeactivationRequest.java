package capstone.dhop.site.dto.request.user;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShortTermDeactivationRequest {
    @NotNull(message = "Danh sách ngày không được để trống")
    @NotEmpty(message = "Phải chọn ít nhất 1 ngày")
    private List<@Future(message = "Các ngày phải trong tương lai") LocalDate> unavailableDates;

    private String reason;
}

