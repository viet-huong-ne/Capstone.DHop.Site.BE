package capstone.dhop.site.dto.request.auth;

import static capstone.dhop.site.exception.ErrorConstant.DANCER_DANCE_CREW_NAME_NOT_EMPTY;
import static capstone.dhop.site.exception.ErrorConstant.DANCER_PHONE_PATTERN_NOT_CORRECT;

import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.exception.ErrorKey;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DancerRegisterRequest {

    @NotBlank
    @ErrorKey(@ErrorKey.Mapping(constraint = NotBlank.class, error = DANCER_DANCE_CREW_NAME_NOT_EMPTY))
    private String danceCrewName;

    @Pattern(regexp = "^(0[0-9]{9})$")
    @NotBlank
    @ErrorKey({
        @ErrorKey.Mapping(constraint = Pattern.class, error = DANCER_PHONE_PATTERN_NOT_CORRECT),
        @ErrorKey.Mapping(constraint = NotBlank.class, error = ErrorConstant.DANCER_PHONE_NOT_BLANK)
    })
    private String phone;
    @NotEmpty
    @Size(min = 1)
    @ErrorKey({
            @ErrorKey.Mapping(constraint = NotEmpty.class, error = ErrorConstant.DANCER_AREA_NOT_EMPTY),
            @ErrorKey.Mapping(constraint = Size.class, error = ErrorConstant.DANCER_AREA_NOT_EMPTY)
    })
    private List<Long> areaId;

    private String avatar;

    private String about;
    @NotEmpty
    @Size(min = 1)
    @ErrorKey({
            @ErrorKey.Mapping(constraint = NotEmpty.class, error = ErrorConstant.DANCE_TYPE_NOT_EMPTY),
            @ErrorKey.Mapping(constraint = Size.class, error = ErrorConstant.DANCE_TYPE_NOT_EMPTY)
    })

    private List<Long> danceType;

    @DecimalMin("300000")
    @NotNull
    @ErrorKey({
            @ErrorKey.Mapping(constraint = DecimalMin.class, error = ErrorConstant.PRICE_VALUE),
            @ErrorKey.Mapping(constraint = NotNull.class, error = ErrorConstant.PRICE_VALUE)
    })
    private BigDecimal price;

    @Min(1)
    @NotNull
    @ErrorKey({
            @ErrorKey.Mapping(constraint = Min.class, error = ErrorConstant.TEAM_SIZE_NOT_EMPTY),
            @ErrorKey.Mapping(constraint = NotNull.class, error = ErrorConstant.TEAM_SIZE_NOT_EMPTY)
    })
    private Integer teamSize;

    private String businessLicense;

    private String bankAccount;

    private String bankAccountName;

    private String bankName;

    @Min(value = 0)
    @NotNull
    @ErrorKey({
            @ErrorKey.Mapping(constraint = Min.class, error = ErrorConstant.YEAR_EXPERIENCE),
            @ErrorKey.Mapping(constraint = NotNull.class, error = ErrorConstant.YEAR_EXPERIENCE)
    })
    private Integer yearExperience;

    private String identificationDocument;
}
