package capstone.dhop.site.configuration.security;

import capstone.dhop.site.dto.ResponseError;
import capstone.dhop.site.exception.ErrorConstant;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@Slf4j(topic = "Application Jwt Entrypoint")
public class ApplicationJwtEntrypoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    @Override
    public void commence(
            HttpServletRequest request, HttpServletResponse response, AuthenticationException authException)
            throws IOException {
        response.setStatus(ErrorConstant.UNAUTHORIZED.getStatus().value());
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        log.warn("Authentication failed for URL: {} - Reason: {}", request.getRequestURI(), authException.getMessage());

        String message = "Vui lòng đăng nhập để truy cập";
        int statusCode = HttpStatus.UNAUTHORIZED.value();

        if (authException instanceof InvalidBearerTokenException) {
            message = "Token không hợp lệ hoặc đã hết hạn";
        } else if (authException.getMessage().contains("expired")) {
            message = "Token đã hết hạn, vui lòng đăng nhập lại";
        } else if (authException.getMessage().contains("invalid")) {
            message = "Token không hợp lệ";
        }
        ResponseEntity<ResponseError> responseEntity = ResponseEntity.status(ErrorConstant.UNAUTHORIZED.getStatus())
                .body(ResponseError.builder().code(statusCode).message(message).build());

        response.getWriter().write(objectMapper.writeValueAsString(responseEntity));

        response.flushBuffer();
    }
}
