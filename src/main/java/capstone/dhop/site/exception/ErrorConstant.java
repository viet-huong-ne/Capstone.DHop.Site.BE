package capstone.dhop.site.exception;

import org.springframework.http.HttpStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ErrorConstant {
    INVALID_KEY(1, "Invalid error", HttpStatus.BAD_REQUEST),
    EMAIL_NOT_FOUND(2, "Email not found", HttpStatus.NOT_FOUND),
    UNAUTHENTICATED(3, "Unauthenticated", HttpStatus.FORBIDDEN),
    PASSWORD_NOT_MATCH(4, "Email or password not correct", HttpStatus.FORBIDDEN),
    INVALID_TOKEN(5, "Invalid token", HttpStatus.UNAUTHORIZED),
    UNAUTHORIZED(6, "Unauthorized", HttpStatus.FORBIDDEN),
    USER_NOT_FOUND(7, "User not found", HttpStatus.NOT_FOUND),
    VERIFY_TOKEN_FAILED(8, "Verify token failed", HttpStatus.FORBIDDEN),
    TOKEN_TYPE_MISMATCH(9, "Token type not match", HttpStatus.CONFLICT),
    TOKEN_EXPIRED(10, "Token expired", HttpStatus.FORBIDDEN),
    TOKEN_REVOKED(11, "Token already revoked", HttpStatus.FORBIDDEN),
    ALREADY_LOGGED_OUT(12, "Already logged out", HttpStatus.FORBIDDEN),
    EMAIL_ALREADY_EXISTS(13, "Email already exist, try another email", HttpStatus.FORBIDDEN),
    PASSWORD_LENGTH(14, "Password length {min}", HttpStatus.FORBIDDEN),
    USER_NOT_ACTIVE(15, "User not active account", HttpStatus.UNAUTHORIZED);
    private final int code;
    private final String message;
    private final HttpStatus status;
}
