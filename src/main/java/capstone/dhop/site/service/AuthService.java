package capstone.dhop.site.service;

import java.text.ParseException;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.nimbusds.jose.JOSEException;

import capstone.dhop.site.constant.PredefineRole;
import capstone.dhop.site.dto.request.AuthRequest;
import capstone.dhop.site.dto.request.TokenRequest;
import capstone.dhop.site.dto.response.AuthResponse;
import capstone.dhop.site.dto.response.IntrospectResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.Role;
import capstone.dhop.site.model.User;
import capstone.dhop.site.repository.RoleRepository;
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
    private final RoleRepository roleRepository;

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

    public IntrospectResponse introspect(TokenRequest request) {
        var token = request.getToken();

        boolean isValid = true;

        try {
            tokenService.verifyToken(token, VALID_DURATION, false);
        } catch (ApplicationException | ParseException | JOSEException e) {
            isValid = false;
        }
        return IntrospectResponse.builder().valid(isValid).build();
    }

    public AuthResponse refreshToken(TokenRequest request) throws ParseException, JOSEException {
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

    public AuthResponse register(AuthRequest request) {
        boolean existsByEmail = userRepository.existsByEmail(request.getEmail());

        if (existsByEmail) {
            throw new ApplicationException(ErrorConstant.EMAIL_ALREADY_EXISTS);
        }

        Role role = roleRepository
                .findByName(PredefineRole.USER)
                .orElse(roleRepository.save(
                        Role.builder().name(PredefineRole.USER).build()));

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .roles(Set.of(role))
                .build();

        User newUser = userRepository.save(user);

        String accessToken = tokenService.generateToken(newUser, VALID_DURATION, false);
        String refreshToken = tokenService.generateToken(newUser, REFRESHABLE_DURATION, true);

        log.info("user {} register", request.getEmail());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }
}
