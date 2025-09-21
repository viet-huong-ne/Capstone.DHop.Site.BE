package capstone.dhop.site.configuration.security;

import capstone.dhop.site.dto.ResponseError;
import capstone.dhop.site.exception.ErrorConstant;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@Slf4j(topic = "Application Jwt Entrypoint")
public class ApplicationJwtEntrypoint implements AuthenticationEntryPoint {
    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException)
            throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        response.setStatus(ErrorConstant.UNAUTHORIZED.getStatus().value());
        response.setContentType("application/json");

        ResponseEntity<ResponseError> responseEntity =
                ResponseEntity.status(ErrorConstant.UNAUTHORIZED.getStatus())
                        .body(
                                ResponseError.builder()
                                        .code(ErrorConstant.UNAUTHORIZED.getCode())
                                        .message(ErrorConstant.UNAUTHORIZED.getMessage())
                                        .build());
        log.error("Unauthorized request: {}", request.getRequestURI(), authException);

        response.getWriter().write(mapper.writeValueAsString(responseEntity));

        response.flushBuffer();
    }
}
