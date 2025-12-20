package capstone.dhop.site.dto.request.auth;

import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.exception.ErrorKey;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChoreographerRegisterRequest {

    @NotBlank
    @ErrorKey({@ErrorKey.Mapping(constraint = NotBlank.class, error = ErrorConstant.NICK_NAME_NOT_NULL)})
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

    @NotBlank
    @ErrorKey({@ErrorKey.Mapping(constraint = NotBlank.class, error = ErrorConstant.AVATAR_NOT_NULL)})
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

    @NotBlank
    @ErrorKey({@ErrorKey.Mapping(constraint = NotBlank.class, error = ErrorConstant.BUSINESS_LICENSE_NOT_BLANK)})
    private String businessLicense;

    @NotBlank
    @ErrorKey({@ErrorKey.Mapping(constraint = NotBlank.class, error = ErrorConstant.BANK_ACCOUNT_REQUIRED)})
    private String bankAccount;

    @NotBlank
    @ErrorKey({@ErrorKey.Mapping(constraint = NotBlank.class, error = ErrorConstant.IDENTIFICATION_DOCUMENT_NOT_BLANK)})
    private String identificationDocument;

    @NotNull
    @Min(0)
    @ErrorKey({
            @ErrorKey.Mapping(constraint = Min.class, error = ErrorConstant.YEAR_EXPERIENCE),
            @ErrorKey.Mapping(constraint = NotNull.class, error = ErrorConstant.YEAR_EXPERIENCE)
    })
    private Integer yearExperience;

    @NotBlank
    @ErrorKey({@ErrorKey.Mapping(constraint = NotBlank.class, error = ErrorConstant.ADDRESS_NOT_BLANK)})
    private String address;

    @NotBlank
    @Size(min = 12, max = 12)
    @Pattern(regexp = "\\d{12}")
    @ErrorKey({
            @ErrorKey.Mapping(constraint = NotBlank.class, error = ErrorConstant.IDENTIFICATION_CODE_NOT_BLANK),
            @ErrorKey.Mapping(constraint = Size.class, error = ErrorConstant.IDENTIFICATION_CODE_SIZE_NOT_RIGHT),
            @ErrorKey.Mapping(constraint = Pattern.class, error = ErrorConstant.IDENTIFICATION_CODE_SIZE_NOT_RIGHT)
    })
    private String identificationCode;

}
