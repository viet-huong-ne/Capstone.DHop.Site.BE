package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.auth.*;
import capstone.dhop.site.dto.request.auth.ChoreographerRegisterRequest;
import capstone.dhop.site.dto.response.auth.AuthResponse;
import capstone.dhop.site.dto.response.auth.ForgotPasswordResponse;
import com.nimbusds.jose.JOSEException;
import java.text.ParseException;

public interface AuthService {
    AuthResponse login(AuthRequest request);

    AuthResponse refreshToken(TokenRequest request) throws ParseException, JOSEException;

    ResponseData register(RegisterRequest request);

    AuthResponse verifyOtpThenActiveUser(OtpRequest request);

    AuthResponse resetPassword(ResetPasswordRequest request) throws ParseException, JOSEException;

    ForgotPasswordResponse verifyForgotPasswordOtp(OtpRequest request);

    ResponseData forgotPassword(ForgotPasswordRequest request);

    ResponseData resendOtp(ForgotPasswordRequest request);

    ResponseData dancerFillInformation(DancerRegisterRequest request);

    ResponseData choreographerFillInformation(ChoreographerRegisterRequest request);
}
