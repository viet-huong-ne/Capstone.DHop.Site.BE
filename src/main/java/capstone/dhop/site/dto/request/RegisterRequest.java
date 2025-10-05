package capstone.dhop.site.dto.request;

import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.exception.ErrorKey;
import capstone.dhop.site.model.enums.RoleEnum;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class RegisterRequest {

    private String email;

    private String name;


    @NotBlank
    @Size(min = 3)
    @ErrorKey({@ErrorKey.Mapping(constraint = NotBlank.class, error = ErrorConstant.PASSWORD_NOT_BLANK),
            @ErrorKey.Mapping(constraint = Size.class, error = ErrorConstant.PASSWORD_LENGTH)})
    private String password;

    private RoleEnum role;
}
