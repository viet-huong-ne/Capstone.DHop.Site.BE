package capstone.dhop.site.exception;

import capstone.dhop.site.dto.ResponseError;
import jakarta.validation.ConstraintViolation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.Objects;

@RestControllerAdvice
@Slf4j(topic = "Global Handler Exception")
public class GlobalHandlerException {

    private static final String MIN_ATTRIBUTE = "min";
    private static final String VALUE_ATTRIBUTE = "value";
    private static final Integer FIRST_INDEX = 0;

    @Order(value = 1)
    @ExceptionHandler(value = BusinessException.class)
    public ResponseEntity<ResponseError> handleBusinessException(BusinessException ex) {
        ErrorConstant errorConstant = ex.getErrorConstant();
        log.error("Business exception: {}", ex.toString());
        return responseErrorMapping(errorConstant, null);
    }

    @ExceptionHandler(value = MethodArgumentNotValidException.class)
    public ResponseEntity<ResponseError> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex) {
        Map<String, Object> attributes = null;

        String enumKey = Objects.requireNonNull(ex.getFieldError()).getDefaultMessage();

        ErrorConstant errorConstant;
        try {
            errorConstant = ErrorConstant.valueOf(enumKey);

            ConstraintViolation<?> constraintViolation = ex.getBindingResult().getAllErrors()
                    .get(FIRST_INDEX)
                    .unwrap(ConstraintViolation.class);

            attributes = constraintViolation.getConstraintDescriptor().getAttributes();

            log.error("constraint violation: {}, exception:", attributes, ex);
        } catch (IllegalArgumentException exception) {
            log.error("invalid enum key: {}, exception: ", enumKey, ex);
            errorConstant = ErrorConstant.INVALID_KEY;
        }
        return responseErrorMapping(errorConstant, attributes);
    }


    private String mapAttribute(String message, Map<String, Object> attributes) {
        if (attributes.containsKey(VALUE_ATTRIBUTE)) {
            return message.replace("{" + VALUE_ATTRIBUTE + "}", String.valueOf(attributes.get(VALUE_ATTRIBUTE)));
        }
        if (attributes.containsKey(MIN_ATTRIBUTE)) {
            return message.replace("{" + MIN_ATTRIBUTE + "}", String.valueOf(attributes.get(MIN_ATTRIBUTE)));
        }
        return message;
    }

    private ResponseEntity<ResponseError> responseErrorMapping(ErrorConstant errorConstant, Map<String, Object> attributes) {
        String message = errorConstant.getMessage();
        if (attributes != null) {
            message = mapAttribute(message, attributes);
        }
        return ResponseEntity.status(errorConstant.getStatus())
                .body(ResponseError.builder()
                        .code(errorConstant.getCode())
                        .message(message)
                        .build());
    }
}
