package capstone.dhop.site.exception;

import capstone.dhop.site.dto.ResponseError;
import jakarta.validation.ConstraintViolation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.Objects;

@RestControllerAdvice
@RequiredArgsConstructor
@Slf4j(topic = "Global Handler Exception")
public class GlobalHandlerException {

    @Order(value = 1)
    @ExceptionHandler(value = ApplicationException.class)
    public ResponseEntity<ResponseError> handleBusinessException(ApplicationException ex) {
        ErrorConstant errorConstant = ex.getErrorConstant();
        log.error("{}", ex.toString());
        return responseErrorMapping(errorConstant, null);
    }

    @ExceptionHandler(value = MethodArgumentNotValidException.class)
    public ResponseEntity<ResponseError> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException ex) {
        Map<String, Object> attributes = null;

        String enumKey = Objects.requireNonNull(ex.getFieldError()).getDefaultMessage();

        ErrorConstant errorConstant;
        try {
            errorConstant = ErrorConstant.valueOf(enumKey);

            ConstraintViolation<?> constraintViolation =
                    ex.getBindingResult().getAllErrors().get(0).unwrap(ConstraintViolation.class);

            attributes = constraintViolation.getConstraintDescriptor().getAttributes();

            log.error("constraint violation: {}, exception:", attributes, ex);
        } catch (IllegalArgumentException exception) {
            log.error("invalid enum key: {}, exception: ", enumKey, ex);
            errorConstant = ErrorConstant.INVALID_KEY;
        }
        return responseErrorMapping(errorConstant, attributes);
    }

    @ExceptionHandler(value = IllegalStateException.class)
    public ResponseEntity<ResponseError> handleIllegalStateException(IllegalStateException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(
                        ResponseError.builder()
                                .code(HttpStatus.FORBIDDEN.value())
                                .message(e.getMessage())
                                .build());
    }

    private String mapAttribute(String message, Map<String, Object> attributes) {
        String valueAttribute = "value";
        if (attributes.containsKey(valueAttribute)) {
            return message.replace(
                    "{" + valueAttribute + "}", String.valueOf(attributes.get(valueAttribute)));
        }
        String minAttribute = "min";
        if (attributes.containsKey(minAttribute)) {
            return message.replace(
                    "{" + minAttribute + "}", String.valueOf(attributes.get(minAttribute)));
        }
        return message;
    }

    private ResponseEntity<ResponseError> responseErrorMapping(
            ErrorConstant errorConstant, Map<String, Object> attributes) {
        String message = errorConstant.getMessage();
        if (attributes != null) {
            message = mapAttribute(message, attributes);
        }
        return ResponseEntity.status(errorConstant.getStatus())
                .body(ResponseError.builder().code(errorConstant.getCode()).message(message).build());
    }
}
