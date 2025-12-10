package capstone.dhop.site.dto.request.auth;

import java.math.BigDecimal;
import java.util.List;

import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.exception.ErrorKey;
import jakarta.validation.constraints.*;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ChoreographerRegisterRequest {

    private String nickname;
    @NotBlank
    @Pattern(regexp = "^(0[0-9]{9})$")
    @ErrorKey({
            @ErrorKey.Mapping(constraint = Pattern.class, error = ErrorConstant.DANCER_PHONE_PATTERN_NOT_CORRECT),
            @ErrorKey.Mapping(constraint = NotBlank.class, error = ErrorConstant.DANCER_PHONE_NOT_BLANK),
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

    @DecimalMin("1000")
    @NotNull
    @ErrorKey({
            @ErrorKey.Mapping(constraint = DecimalMin.class, error = ErrorConstant.PRICE_VALUE),
            @ErrorKey.Mapping(constraint = NotNull.class, error = ErrorConstant.PRICE_VALUE)
    })
    private BigDecimal price;

    private String businessLicense;

    private String identificationDocument;

    private String bankAccount;

    private String bankAccountName;

    private String bankName;

    @NotNull
    @Min(0)
    @ErrorKey({
            @ErrorKey.Mapping(constraint = Min.class, error = ErrorConstant.YEAR_EXPERIENCE),
            @ErrorKey.Mapping(constraint = NotNull.class, error = ErrorConstant.YEAR_EXPERIENCE)
    })
    private Integer yearExperience;
}
