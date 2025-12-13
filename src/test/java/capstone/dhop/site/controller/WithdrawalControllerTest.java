package capstone.dhop.site.controller;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.withdrawal.WithdrawalNoteRequest;
import capstone.dhop.site.dto.request.withdrawal.WithdrawalRequest;
import capstone.dhop.site.dto.response.withdrawal.WithdrawalResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.service.interfaces.WithdrawalService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(WithdrawalController.class)
@Import(WithdrawalControllerTest.TestSecurityConfig.class)
@DisplayName("WithdrawalController Unit Tests")
class WithdrawalControllerTest {


    @TestConfiguration
    @EnableMethodSecurity
    static class TestSecurityConfig {
        @Bean
        public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
            http
                    .csrf(AbstractHttpConfigurer::disable)
                    .authorizeHttpRequests(auth -> auth
                            .anyRequest().authenticated()
                    )
                    .exceptionHandling(e -> e
                            .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                    );
            return http.build();
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WithdrawalService withdrawalService;

    @Autowired
    private ObjectMapper objectMapper;

    private WithdrawalRequest validWithdrawalRequest;
    private WithdrawalNoteRequest validNoteRequest;
    private WithdrawalResponse withdrawalResponse;

    @BeforeEach
    void setUp() {
        validWithdrawalRequest = WithdrawalRequest.builder()
                .amount(new BigDecimal("500000"))
                .bankAccount("1234567890")
                .description("My Request")
                .build();

        validNoteRequest = WithdrawalNoteRequest.builder()
                .note("Withdrawal request denied due to insufficient funds")
                .build();

        withdrawalResponse = WithdrawalResponse.builder()
                .withdrawalId(1L)
                .avatar("avatar.jpg")
                .name("Dancer User")
                .email("dancer@example.com")
                .amount(new BigDecimal("500000"))
                .description("Withdrawal request")
                .status("PENDING")
                .processedBy(null)
                .processedAt(null)
                .note(null)
                .bankAccount("1234567890")
                .build();
    }

    @Test
    @DisplayName("submitWithdrawalRequest: 201 Created (DANCER)")
    @WithMockUser(username = "dancer", roles = "DANCER")
    void testSubmitWithdrawalRequest_DancerRole_Success() throws Exception {
        ResponseData responseData = ResponseData.builder()
                .message("Success")
                .result(withdrawalResponse)
                .build();

        when(withdrawalService.submitWithdrawalRequest(any(WithdrawalRequest.class)))
                .thenReturn(responseData);

        mockMvc.perform(post("/withdrawals")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validWithdrawalRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Success"));
    }

    @Test
    @DisplayName("submitWithdrawalRequest: 403 Forbidden (USER role)")
    @WithMockUser(username = "user", roles = "USER")
    void testSubmitWithdrawalRequest_UnauthorizedRole_Forbidden() throws Exception {
        mockMvc.perform(post("/withdrawals")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validWithdrawalRequest)))
                .andExpect(status().isForbidden());
        verify(withdrawalService, never()).submitWithdrawalRequest(any());
    }

    @Test
    @DisplayName("submitWithdrawalRequest: 401 Unauthorized (No User)")
    void testSubmitWithdrawalRequest_Unauthenticated_Unauthorized() throws Exception {
        mockMvc.perform(post("/withdrawals")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validWithdrawalRequest)))
                .andExpect(status().isUnauthorized());

        verify(withdrawalService, never()).submitWithdrawalRequest(any());
    }

    @Test
    @DisplayName("submitWithdrawalRequest: 400 Bad Request (Invalid Input)")
    @WithMockUser(roles = "DANCER")
    void testSubmitWithdrawalRequest_InvalidInput_BadRequest() throws Exception {
        WithdrawalRequest invalidRequest = WithdrawalRequest.builder()
                .amount(new BigDecimal("100"))
                .bankAccount("")
                .build();

        mockMvc.perform(post("/withdrawals")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verify(withdrawalService, never()).submitWithdrawalRequest(any());
    }


    @Test
    @DisplayName("getAllWithdrawals: 200 OK")
    @WithMockUser(roles = "STAFF")
    void testGetAllWithdrawals_Success() throws Exception {
        when(withdrawalService.getAllPendingWithdrawals()).thenReturn(List.of(withdrawalResponse));

        mockMvc.perform(get("/withdrawals")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].withdrawalId").value(1L));
    }

    @Test
    @DisplayName("approveWithdrawal: 200 OK (STAFF)")
    @WithMockUser(roles = "STAFF")
    void testApproveWithdrawal_Success() throws Exception {
        when(withdrawalService.approveWithdrawal(1L)).thenReturn(withdrawalResponse);

        mockMvc.perform(patch("/withdrawals/approve/{id}", 1L)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.withdrawalId").value(1L));
    }

    @Test
    @DisplayName("approveWithdrawal: 404 Not Found (Service throws Exception)")
    @WithMockUser(roles = "STAFF")
    void testApproveWithdrawal_NotFound() throws Exception {
        when(withdrawalService.approveWithdrawal(999L))
                .thenThrow(new ApplicationException(ErrorConstant.WITHDRAWAL_NOT_FOUND));

        mockMvc.perform(patch("/withdrawals/approve/{id}", 999L)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("approveWithdrawal: 403 Forbidden (DANCER)")
    @WithMockUser(roles = "DANCER")
    void testApproveWithdrawal_Forbidden() throws Exception {
        mockMvc.perform(patch("/withdrawals/approve/{id}", 1L)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("denyWithdrawal: 200 OK (STAFF)")
    @WithMockUser(roles = "STAFF")
    void testDenyWithdrawal_Success() throws Exception {
        when(withdrawalService.denyWithdrawal(eq(1L), any(WithdrawalNoteRequest.class)))
                .thenReturn(withdrawalResponse);

        mockMvc.perform(patch("/withdrawals/deny/{id}", 1L)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validNoteRequest)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("denyWithdrawal: 400 Bad Request (Null Note)")
    @WithMockUser(roles = "STAFF")
    void testDenyWithdrawal_InvalidInput() throws Exception {
        WithdrawalNoteRequest invalidNote = WithdrawalNoteRequest.builder().note(null).build();

        mockMvc.perform(patch("/withdrawals/deny/{id}", 1L)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidNote)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("denyWithdrawal: 404 Not Found")
    @WithMockUser(roles = "STAFF")
    void testDenyWithdrawal_NotFound() throws Exception {
        when(withdrawalService.denyWithdrawal(eq(999L), any()))
                .thenThrow(new ApplicationException(ErrorConstant.WITHDRAWAL_NOT_FOUND));

        mockMvc.perform(patch("/withdrawals/deny/{id}", 999L)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validNoteRequest)))
                .andExpect(status().isNotFound());
    }


    @Test
    @DisplayName("getCurrentWithdrawals: 200 OK (Authenticated User)")
    @WithMockUser(roles = "DANCER")
    void testGetCurrentWithdrawals_Success() throws Exception {
        when(withdrawalService.getCurrentUserWithdrawal()).thenReturn(List.of(withdrawalResponse));

        mockMvc.perform(get("/withdrawals/list")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    @DisplayName("getCurrentWithdrawals: 401 Unauthorized")
    void testGetCurrentWithdrawals_Unauthorized() throws Exception {
        mockMvc.perform(get("/withdrawals/list")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }
}
