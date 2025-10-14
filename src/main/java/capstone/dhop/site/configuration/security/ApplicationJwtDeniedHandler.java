package capstone.dhop.site.configuration.security;

import capstone.dhop.site.dto.ResponseError;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@Slf4j(topic = "Application JWT Access Denied Handler")
public class ApplicationJwtDeniedHandler implements AccessDeniedHandler {

    private final ObjectMapper objectMapper;

    @Override
    public void handle(
            HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException)
            throws IOException {
        log.warn(
                "Access denied for user at URL: {} - Reason: {}",
                request.getRequestURI(),
                accessDeniedException.getMessage());

        response.setContentType("application/json");
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setCharacterEncoding("UTF-8");

        ResponseEntity<ResponseError> responseEntity = ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ResponseError.builder()
                        .code(HttpStatus.FORBIDDEN.value())
                        .message("Bạn không có quyền truy cập tài nguyên này")
                        .build());

        response.getWriter().write(objectMapper.writeValueAsString(responseEntity));

        response.flushBuffer();
    }
}
