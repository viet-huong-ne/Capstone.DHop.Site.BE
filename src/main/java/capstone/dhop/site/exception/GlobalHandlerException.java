package capstone.dhop.site.exception;

import capstone.dhop.site.dto.ResponseError;
import jakarta.validation.ConstraintViolation;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

@RestControllerAdvice
@RequiredArgsConstructor
@Slf4j(topic = "Global Handler Exception")
public class GlobalHandlerException {

    @Order(value = 1)
    @ExceptionHandler(value = ApplicationException.class)
    ResponseEntity<ResponseError> handleBusinessException(ApplicationException ex) {
        ErrorConstant errorConstant = ex.getErrorConstant();
        log.error("{}", ex.toString());
        // Sử dụng message từ exception (có thể đã được override với thông tin chi tiết)
        String message = ex.getMessage() != null ? ex.getMessage() : errorConstant.getMessage();
        return ResponseEntity.status(errorConstant.getStatus())
                .body(ResponseError.builder()
                        .code(errorConstant.getCode())
                        .message(message)
                        .build());
    }

    @ExceptionHandler(value = AccessDeniedException.class)
    ResponseEntity<ResponseError> handleAccessDeniedException(AccessDeniedException ex, WebRequest request) {
        log.error("{}", ex.toString());

        ResponseError error = ResponseError.builder()
                .code(HttpStatus.FORBIDDEN.value())
                .message("Bạn không có quyền thực hiện hành động này")
                .path(request.getDescription(false).replace("uri=", ""))
                .build();

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ResponseError> handleDataIntegrityViolation(
            DataIntegrityViolationException ex, WebRequest request) {
        ResponseError fallback = ResponseError.builder()
                .code(HttpStatus.BAD_REQUEST.value())
                .message(ex.getMessage())
                .path(request.getDescription(false).replace("uri=", ""))
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(fallback);
    }

    @ExceptionHandler(InsufficientAuthenticationException.class)
    ResponseEntity<ResponseError> handleInsufficientAuthenticationException(
            InsufficientAuthenticationException ex, WebRequest request) {
        log.warn("Insufficient authentication: {}", ex.getMessage());

        ResponseError error = ResponseError.builder()
                .code(HttpStatus.UNAUTHORIZED.value())
                .message("Vui lòng đăng nhập để tiếp tục")
                .path(request.getDescription(false).replace("uri=", ""))
                .build();
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
    }

    @ExceptionHandler(AuthenticationException.class)
    ResponseEntity<ResponseError> handleAuthenticationException(AuthenticationException ex, WebRequest request) {
        log.error("Authentication error: {}", ex.getMessage());

        ResponseError error = ResponseError.builder()
                .code(HttpStatus.UNAUTHORIZED.value())
                .message("Xác thực thất bại")
                .path(request.getDescription(false).replace("uri=", ""))
                .build();

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
    }

    @ExceptionHandler(value = MethodArgumentNotValidException.class)
    ResponseEntity<ResponseError> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex) {
        FieldError fieldError = ex.getBindingResult().getFieldError();

        if (fieldError == null) {
            return ResponseEntity.badRequest()
                    .body(ResponseError.builder()
                            .code(400)
                            .message("Invalid request")
                            .build());
        }

        ErrorConstant errorConstant = getErrorConstant(ex, fieldError);

        Map<String, Object> attributes = Collections.emptyMap();
        try {
            ConstraintViolation<?> violation =
                    ex.getBindingResult().getAllErrors().get(0).unwrap(ConstraintViolation.class);
            attributes = violation.getConstraintDescriptor().getAttributes();
        } catch (Exception e) {
            log.warn("Could not unwrap ConstraintViolation for field {}: {}", fieldError.getField(), e.getMessage());
        }

        String message = replacePlaceholders(errorConstant.getMessage(), attributes);

        return ResponseEntity.status(errorConstant.getStatus())
                .body(ResponseError.builder()
                        .code(errorConstant.getCode())
                        .message(message)
                        .build());
    }

    @ExceptionHandler(value = IllegalStateException.class)
    ResponseEntity<ResponseError> handleIllegalStateException(IllegalStateException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ResponseError.builder()
                        .code(HttpStatus.FORBIDDEN.value())
                        .message(e.getMessage())
                        .build());
    }

    private String replacePlaceholders(String message, Map<String, Object> attributes) {
        for (Map.Entry<String, Object> entry : attributes.entrySet()) {
            message = message.replace("{" + entry.getKey() + "}", String.valueOf(entry.getValue()));
        }
        return message;
    }

    private ErrorConstant getErrorConstant(MethodArgumentNotValidException ex, FieldError fieldError) {
        String fieldName = fieldError.getField();
        Class<?> targetClass =
                Objects.requireNonNull(ex.getBindingResult().getTarget()).getClass();

        try {
            Field field = targetClass.getDeclaredField(fieldName);
            ErrorKey errorKey = field.getAnnotation(ErrorKey.class);

            if (errorKey != null) {
                ConstraintViolation<?> violation =
                        ex.getBindingResult().getAllErrors().get(0).unwrap(ConstraintViolation.class);

                Class<? extends Annotation> failedConstraint =
                        violation.getConstraintDescriptor().getAnnotation().annotationType();

                for (ErrorKey.Mapping mapping : errorKey.value()) {
                    if (mapping.constraint().equals(failedConstraint)) {
                        return mapping.error();
                    }
                }
            }
        } catch (NoSuchFieldException ignored) {
            log.warn("Field {} not found in {}", fieldName, targetClass.getSimpleName());
        }

        return ErrorConstant.INVALID_KEY;
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ResponseError> handleGenericException(Exception ex, WebRequest request) {
        log.error("Unexpected error occurred", ex);

        ResponseError error = ResponseError.builder()
                .code(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .message(ex.getMessage())
                .path(request.getDescription(false).replace("uri=", ""))
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
