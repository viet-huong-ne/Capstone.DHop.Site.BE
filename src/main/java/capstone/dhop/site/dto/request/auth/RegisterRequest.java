package capstone.dhop.site.dto.request.auth;

import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.exception.ErrorKey;
import capstone.dhop.site.model.enums.RoleEnum;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {

    @NotBlank
    @ErrorKey({
        @ErrorKey.Mapping(constraint = NotBlank.class, error = ErrorConstant.EMAIL_NOT_NULL),
    })
    private String email;

    @Min(18)
    @ErrorKey({
            @ErrorKey.Mapping(constraint = Min.class, error = ErrorConstant.AGE_MIN_SIZE)
    })
    private int age;

    private boolean gender;

    @NotBlank
    @ErrorKey({@ErrorKey.Mapping(constraint = NotBlank.class, error = ErrorConstant.NAME_NOT_NULL)})
    private String name;

    @NotBlank
    @Size(min = 8)
    @ErrorKey({
        @ErrorKey.Mapping(constraint = NotBlank.class, error = ErrorConstant.PASSWORD_NOT_BLANK),
        @ErrorKey.Mapping(constraint = Size.class, error = ErrorConstant.PASSWORD_LENGTH)
    })
    private String password;

    private RoleEnum role;
}
