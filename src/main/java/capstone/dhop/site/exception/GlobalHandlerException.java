package capstone.dhop.site.exception;

import java.util.Map;
import java.util.Objects;

import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import capstone.dhop.site.constant.ApplicationConstant;
import capstone.dhop.site.dto.ResponseError;
import jakarta.validation.ConstraintViolation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestControllerAdvice
@RequiredArgsConstructor
@Slf4j(topic = "Global Handler Exception")
public class GlobalHandlerException {

    private final ApplicationConstant applicationConstant;

    @Order(value = 1)
    @ExceptionHandler(value = ApplicationException.class)
    public ResponseEntity<ResponseError> handleBusinessException(ApplicationException ex) {
        ErrorConstant errorConstant = ex.getErrorConstant();
        log.error("{}", ex.toString());
        return responseErrorMapping(errorConstant, null);
    }

    @ExceptionHandler(value = MethodArgumentNotValidException.class)
    public ResponseEntity<ResponseError> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex) {
        Map<String, Object> attributes = null;

        String enumKey = Objects.requireNonNull(ex.getFieldError()).getDefaultMessage();

        ErrorConstant errorConstant;
        try {
            errorConstant = ErrorConstant.valueOf(enumKey);

            ConstraintViolation<?> constraintViolation = ex.getBindingResult()
                    .getAllErrors()
                    .get(applicationConstant.getFirstIndex())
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
        if (attributes.containsKey(applicationConstant.getValue())) {
            return message.replace(
                    "{" + applicationConstant.getValue() + "}",
                    String.valueOf(attributes.get(applicationConstant.getValue())));
        }
        if (attributes.containsKey(applicationConstant.getMin())) {
            return message.replace(
                    "{" + applicationConstant.getMin() + "}",
                    String.valueOf(attributes.get(applicationConstant.getMin())));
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
                .body(ResponseError.builder()
                        .code(errorConstant.getCode())
                        .message(message)
                        .build());
    }
}
