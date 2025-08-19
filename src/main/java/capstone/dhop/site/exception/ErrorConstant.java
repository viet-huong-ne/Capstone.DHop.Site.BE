package capstone.dhop.site.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public enum ErrorConstant {
    INVALID_KEY(1, "Invalid error", HttpStatus.BAD_REQUEST),
    EMAIL_NOT_FOUND(2, "Email not found", HttpStatus.NOT_FOUND),
    UNAUTHENTICATED(3, "Unauthenticated", HttpStatus.FORBIDDEN),
    PASSWORD_NOT_MATCH(4, "Email or password not correct", HttpStatus.FORBIDDEN),
    INVALID_TOKEN(5, "Invalid token", HttpStatus.UNAUTHORIZED),;
    private final int code;
    private final String message;
    private final HttpStatus status;
}
