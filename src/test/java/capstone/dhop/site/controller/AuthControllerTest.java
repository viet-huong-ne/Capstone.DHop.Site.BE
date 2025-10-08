package capstone.dhop.site.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import capstone.dhop.site.dto.request.auth.AuthRequest;
import capstone.dhop.site.dto.response.auth.AuthResponse;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.exception.GlobalHandlerException;
import capstone.dhop.site.service.interfaces.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

@Import(GlobalHandlerException.class)
@AutoConfigureMockMvc(addFilters = false)
@WebMvcTest(controllers = AuthController.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testLoginSuccess() throws Exception {
        AuthRequest authRequest = new AuthRequest("admin@gmail.com", "admin");
        AuthResponse authResponse = new AuthResponse("accessToken", "refreshToken");

        when(authService.login(any(AuthRequest.class))).thenReturn(authResponse);
        mockMvc.perform(MockMvcRequestBuilders.post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(authRequest)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.accessToken").value("accessToken"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.refreshToken").value("refreshToken"));
    }

    @Test
    void testLoginEmailBlank() throws Exception {
        AuthRequest authRequest = new AuthRequest("", "admin");

        mockMvc.perform(MockMvcRequestBuilders.post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(authRequest)))
                .andExpect(MockMvcResultMatchers.status().isForbidden())
                .andExpect(MockMvcResultMatchers.jsonPath("$.code").value(ErrorConstant.EMAIL_NOT_NULL.getCode()))
                .andExpect(
                        MockMvcResultMatchers.jsonPath("$.message").value(ErrorConstant.EMAIL_NOT_NULL.getMessage()));
    }

    @Test
    void testLoginEmailNull() throws Exception {
        AuthRequest authRequest = new AuthRequest(null, "admin");

        mockMvc.perform(MockMvcRequestBuilders.post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(authRequest)))
                .andExpect(MockMvcResultMatchers.status().isForbidden())
                .andExpect(MockMvcResultMatchers.jsonPath("$.code").value(ErrorConstant.EMAIL_NOT_NULL.getCode()))
                .andExpect(
                        MockMvcResultMatchers.jsonPath("$.message").value(ErrorConstant.EMAIL_NOT_NULL.getMessage()));
    }
}
