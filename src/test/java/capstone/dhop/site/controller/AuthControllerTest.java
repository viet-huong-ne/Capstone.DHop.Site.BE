package capstone.dhop.site.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.auth.*;
import capstone.dhop.site.dto.response.auth.AuthResponse;
import capstone.dhop.site.dto.response.auth.ForgotPasswordResponse;
import capstone.dhop.site.model.enums.RoleEnum;
import capstone.dhop.site.service.interfaces.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.List;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@DisplayName("Auth Controller Unit Test")
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AuthService authService;

    @Test
    @DisplayName("POST /auth/login - Success")
    void login_Success() throws Exception {
        // Arrange
        AuthRequest request = new AuthRequest("test@mail.com", "password");
        AuthResponse response = AuthResponse.builder()
                .accessToken("access-token")
                .refreshToken("refresh-token")
                .build();

        when(authService.login(any(AuthRequest.class))).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("access-token"));
    }

    @Test
    @DisplayName("POST /auth/register - Success (Returns 201)")
    void register_Success() throws Exception {
        // Arrange
        RegisterRequest request = new RegisterRequest("new@mail.com", 12, true,"","", RoleEnum.USER);
        ResponseData response =
                ResponseData.builder().code(200).message("Register success").build();

        when(authService.register(any(RegisterRequest.class))).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Register success"));
    }

    @Test
    @DisplayName("POST /auth/refresh - Success")
    void refreshToken_Success() throws Exception {
        // Arrange
        TokenRequest request = new TokenRequest("old-refresh-token");
        AuthResponse response = AuthResponse.builder().accessToken("new-access").build();

        when(authService.refreshToken(any(TokenRequest.class))).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("new-access"));
    }

    @Test
    @DisplayName("POST /auth/verify-otp - Success")
    void verifyOtp_Success() throws Exception {
        // Arrange
        OtpRequest request = new OtpRequest("test@mail.com", "123456");
        AuthResponse response = AuthResponse.builder().accessToken("access").build();

        when(authService.verifyOtpThenActiveUser(any(OtpRequest.class))).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/auth/verify-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("POST /auth/forgot-password - Success")
    void forgotPassword_Success() throws Exception {
        ForgotPasswordRequest request = new ForgotPasswordRequest("test@mail.com");
        ResponseData response = ResponseData.builder().message("Email sent").build();

        when(authService.forgotPassword(any(ForgotPasswordRequest.class))).thenReturn(response);

        mockMvc.perform(post("/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Email sent"));
    }

    @Test
    @DisplayName("POST /auth/reset-password - Success")
    void resetPassword_Success() throws Exception {
        ResetPasswordRequest request = new ResetPasswordRequest("token", "newPass");
        AuthResponse response = AuthResponse.builder().accessToken("new-access").build();

        when(authService.resetPassword(any(ResetPasswordRequest.class))).thenReturn(response);

        mockMvc.perform(post("/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("POST /auth/verify-reset-password - Success")
    void verifyForgotPasswordOtp_Success() throws Exception {
        OtpRequest request = new OtpRequest("mail", "otp");
        ForgotPasswordResponse response =
                ForgotPasswordResponse.builder().resetToken("reset-token").build();

        when(authService.verifyForgotPasswordOtp(any(OtpRequest.class))).thenReturn(response);

        mockMvc.perform(post("/auth/verify-reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resetToken").value("reset-token"));
    }

    @Test
    @DisplayName("POST /auth/dancer - Success")
    void dancerFillInfo_Success() throws Exception {
        // Arrange
        DancerRegisterRequest request = getDancerRegisterRequest();

        ResponseData response = ResponseData.builder().message("Updated").build();

        when(authService.dancerFillInformation(any(DancerRegisterRequest.class)))
                .thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/auth/dancer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Updated"));
    }

    @NotNull
    private static DancerRegisterRequest getDancerRegisterRequest() {
        DancerRegisterRequest request = new DancerRegisterRequest();
        request.setDanceType(List.of(1L, 2L));
        request.setYearExperience(10);
        request.setDanceGroupName("abc");
        request.setAreaId(List.of(1L, 2L));
        request.setAvatar("https://avatar.com/abc.jpg");
        request.setPrice(new BigDecimal("1000000"));
        request.setTeamSize(10);
        request.setBusinessLicense("business license");
        request.setIdentificationDocument("identification document");
        request.setBankAccount("bank account");
        request.setPhone("0987654321");
        return request;
    }

    @Test
    @DisplayName("POST /auth/choreographer - Success")
    void choreographerFillInfo_Success() throws Exception {
        ChoreographerRegisterRequest request = getChoreographerRegisterRequest();

        ResponseData response = ResponseData.builder().message("Updated").build();

        when(authService.choreographerFillInformation(any(ChoreographerRegisterRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/auth/choreographer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Updated"));
    }

    @NotNull
    private static ChoreographerRegisterRequest getChoreographerRegisterRequest() {
        ChoreographerRegisterRequest request = new ChoreographerRegisterRequest();
        request.setDanceType(List.of(1L, 2L));
        request.setYearExperience(10);
        request.setNickname("abc");
        request.setAreaId(List.of(1L, 2L));
        request.setAvatar("https://avatar.com/abc.jpg");
        request.setPrice(new BigDecimal("1000000"));
        request.setBusinessLicense("business license");
        request.setIdentificationDocument("identification document");
        request.setBankAccount("bank account");
        request.setPhone("0987654321");
        return request;
    }
}
