package capstone.dhop.site.dto.request.auth;

import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.exception.ErrorKey;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;

import static capstone.dhop.site.exception.ErrorConstant.DANCER_DANCE_CREW_NAME_NOT_EMPTY;
import static capstone.dhop.site.exception.ErrorConstant.DANCER_PHONE_PATTERN_NOT_CORRECT;

@Getter
@Builder
public class DancerRegisterRequest {

    @NotBlank
    @ErrorKey(@ErrorKey.Mapping(constraint = NotBlank.class, error = DANCER_DANCE_CREW_NAME_NOT_EMPTY))
    private String danceCrewName;

    @Pattern(regexp = "\\+?[0-9]{9,15}")
    @NotBlank
    @ErrorKey({
            @ErrorKey.Mapping(constraint = Pattern.class, error = DANCER_PHONE_PATTERN_NOT_CORRECT),
            @ErrorKey.Mapping(constraint = NotBlank.class, error = ErrorConstant.DANCER_PHONE_NOT_BLANK)
    })
    private String phone;

    @Size(min = 1)
    @NotEmpty
    @ErrorKey({
            @ErrorKey.Mapping(constraint = Size.class, error = ErrorConstant.DANCER_AREA_SIZE_VALUE),
            @ErrorKey.Mapping(constraint = NotEmpty.class, error = ErrorConstant.DANCER_AREA_NOT_EMPTY)
    })
    private List<Long> areaId;

    private String avatar;

    private String about;

    private List<Long> danceType;

    private BigDecimal price;

    //TODO: validation teamSize
    private Integer teamSize;

    private String businessLicense;

    private String bankAccount;

    private Integer yearExperience;

    private String identificationDocument;
}
