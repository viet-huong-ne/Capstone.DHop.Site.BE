package capstone.dhop.site.mapper;

import capstone.dhop.site.dto.response.auth.AuthResponse;
import capstone.dhop.site.dto.response.auth.ForgotPasswordResponse;
import capstone.dhop.site.dto.response.auth.TokenPairResponse;
import org.springframework.stereotype.Component;

@Component
public class AuthMapper {

    public static AuthResponse from(TokenPairResponse tokenPairResponse) {
        return AuthResponse.builder()
                .accessToken(tokenPairResponse.getAccessToken())
                .refreshToken(tokenPairResponse.getRefreshToken())
                .build();
    }

    public static ForgotPasswordResponse build(String resetToken) {
        return ForgotPasswordResponse.builder()
                .resetToken(resetToken)
                .build();
    }
}
