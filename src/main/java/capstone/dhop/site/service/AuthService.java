package capstone.dhop.site.service;

import java.text.ParseException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.nimbusds.jose.JOSEException;

import capstone.dhop.site.dto.request.AuthRequest;
import capstone.dhop.site.dto.request.IntrospectRequest;
import capstone.dhop.site.dto.request.RefreshTokenRequest;
import capstone.dhop.site.dto.response.AuthResponse;
import capstone.dhop.site.dto.response.IntrospectResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.User;
import capstone.dhop.site.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Auth Service")
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    @NonFinal
    @Value("${dhop.site.validDuration}")
    private long VALID_DURATION;

    @NonFinal
    @Value("${dhop.site.refreshableDuration}")
    private long REFRESHABLE_DURATION;

    public AuthResponse login(AuthRequest request) {
        User user = userRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.EMAIL_NOT_FOUND));
        boolean authenticated = passwordEncoder.matches(request.getPassword(), user.getPassword());

        if (!authenticated) {
            throw new ApplicationException(ErrorConstant.PASSWORD_NOT_MATCH);
        }

        String accessToken = tokenService.generateToken(user, VALID_DURATION, false);
        String refreshToken = tokenService.generateToken(user, REFRESHABLE_DURATION, true);
        log.info("User {} login successfully", user.getEmail());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    public IntrospectResponse introspect(IntrospectRequest request) {
        var token = request.getToken();

        boolean isValid = true;

        try {
            tokenService.verifyToken(token, VALID_DURATION, false);
        } catch (ApplicationException | ParseException | JOSEException e) {
            isValid = false;
        }
        return IntrospectResponse.builder().valid(isValid).build();
    }

    public AuthResponse refreshToken(RefreshTokenRequest request) throws ParseException, JOSEException {
        var signedJWT = tokenService.verifyToken(request.getToken(), REFRESHABLE_DURATION, true);

        var email = signedJWT.getSubject();

        var user = userRepository
                .findByEmail(email)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.EMAIL_NOT_FOUND));

        var accessToken = tokenService.generateToken(user, VALID_DURATION, false);
        var refreshToken = tokenService.generateToken(user, REFRESHABLE_DURATION, true);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }
}
