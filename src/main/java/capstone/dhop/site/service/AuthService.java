package capstone.dhop.site.service;

import java.text.ParseException;
import java.time.Instant;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jwt.SignedJWT;

import capstone.dhop.site.constant.ApplicationConstant;
import capstone.dhop.site.constant.ApplicationProperties;
import capstone.dhop.site.dto.request.AuthRequest;
import capstone.dhop.site.dto.request.IntrospectRequest;
import capstone.dhop.site.dto.request.RefreshTokenRequest;
import capstone.dhop.site.dto.response.AuthResponse;
import capstone.dhop.site.dto.response.IntrospectResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.RefreshToken;
import capstone.dhop.site.model.User;
import capstone.dhop.site.repository.RefreshTokenRepository;
import capstone.dhop.site.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j(topic = "Auth Service")
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final ApplicationProperties applicationProperties;
    private final RefreshTokenRepository refreshTokenRepository;
    private final ApplicationConstant applicationConstant;

    public AuthResponse login(AuthRequest request) {
        User user = userRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.EMAIL_NOT_FOUND));

        boolean matches = passwordEncoder.matches(request.getPassword(), user.getPassword());

        if (!matches) {
            throw new ApplicationException(ErrorConstant.PASSWORD_NOT_MATCH);
        }
        String accessToken;
        String refreshToken;
        String deviceId = request.getDeviceId();
        RefreshToken token =
                refreshTokenRepository.findByDeviceIdAndUser(deviceId, user).orElse(null);

        if (token == null || token.isRevoked()) {
            deviceId = deviceId != null ? deviceId : UUID.randomUUID().toString();
            refreshToken = tokenService.generateToken(
                    user, applicationProperties.getRefreshableDuration(), applicationConstant.getRefresh());
            tokenService.saveRefreshToken(user, refreshToken, deviceId);
        } else {
            refreshToken = token.getToken();
            deviceId = token.getDeviceId();
            tokenService.verifyRefreshToken(refreshToken, deviceId);
        }

        accessToken = tokenService.generateToken(
                user, applicationProperties.getValidDuration(), applicationConstant.getAccess());

        long numberRefreshTokenOfCurrentUser = refreshTokenRepository.countByUser(user);

        if (numberRefreshTokenOfCurrentUser > applicationConstant.getMaxRefreshToken()) {
            refreshTokenRepository.deleteOldestTokenOfUser(user.getId());
        }

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .deviceId(deviceId)
                .build();
    }

    public IntrospectResponse introspect(IntrospectRequest request) {
        boolean isValid = true;
        String userId = null;
        String email = null;
        try {
            SignedJWT signedJWT = tokenService.verifyToken(
                    request.getAccessToken(), request.getDeviceId(), applicationConstant.getAccess());

            userId = signedJWT.getJWTClaimsSet().getSubject();

            User user = userRepository.findById(Long.parseLong(userId))
                    .orElse(null);

            if (user == null) {
                isValid = false;
            } else {
                email = user.getEmail();
            }

        } catch (ApplicationException | JOSEException | ParseException e) {
            isValid = false;
        }
        return IntrospectResponse.builder().valid(isValid).userId(userId).email(email).build();
    }

    public AuthResponse refreshToken(RefreshTokenRequest request) throws ParseException, JOSEException {
        RefreshToken refreshToken = refreshTokenRepository
                .findByTokenAndDeviceId(request.getToken(), request.getDeviceId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.INVALID_TOKEN));

        if (refreshToken.isRevoked()) {
            throw new ApplicationException(ErrorConstant.TOKEN_REVOKED);
        }

        SignedJWT signedJWT = tokenService.verifyToken(
                refreshToken.getToken(), refreshToken.getDeviceId(), applicationConstant.getRefresh());

        Instant expirationFromDb = refreshToken.getExpiryDate();
        if (Instant.now().isAfter(expirationFromDb)) {
            throw new ApplicationException(ErrorConstant.TOKEN_EXPIRED);
        }

        String userId = signedJWT.getJWTClaimsSet().getSubject();
        User user = userRepository
                .findById(Long.parseLong(userId))
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);

        String newAccessToken = tokenService.generateToken(
                user, applicationProperties.getValidDuration(), applicationConstant.getAccess());
        String newRefreshToken = tokenService.generateToken(
                user, applicationProperties.getRefreshableDuration(), applicationConstant.getRefresh());

        RefreshToken saveRefreshToken =
                tokenService.saveRefreshToken(user, newRefreshToken, refreshToken.getDeviceId());

        long numberRefreshTokenOfCurrentUser = refreshTokenRepository.countByUser(user);

        if (numberRefreshTokenOfCurrentUser > applicationConstant.getMaxRefreshToken()) {
            refreshTokenRepository.deleteOldestTokenOfUser(user.getId());
        }

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .deviceId(saveRefreshToken.getDeviceId())
                .build();
    }

    public void logout(String token, String deviceId) {
        RefreshToken refreshToken = refreshTokenRepository
                .findByTokenAndDeviceId(token, deviceId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.INVALID_TOKEN));
        if (refreshToken.isRevoked()) {
            throw new ApplicationException(ErrorConstant.TOKEN_REVOKED);
        }
        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);
        // Xóa access Token bên cả client, không xóa deviceId
        log.info(
                "User {} logged out, refresh token revoked, deviceID: {}",
                refreshToken.getUser().getId(),
                refreshToken.getDeviceId());
    }

    public AuthResponse register(AuthRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ApplicationException(ErrorConstant.EMAIL_ALREADY_EXISTS);
        }

        User newUser = userRepository.save(User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .build());

        String deviceId = request.getDeviceId() != null
                ? request.getDeviceId()
                : UUID.randomUUID().toString();

        String refreshToken = tokenService.generateToken(
                newUser, applicationProperties.getRefreshableDuration(), applicationConstant.getRefresh());
        String accessToken = tokenService.generateToken(
                newUser, applicationProperties.getValidDuration(), applicationConstant.getAccess());

        tokenService.saveRefreshToken(newUser, refreshToken, deviceId);

        long numberRefreshTokenOfCurrentUser = refreshTokenRepository.countByUser(newUser);
        if (numberRefreshTokenOfCurrentUser > applicationConstant.getMaxRefreshToken()) {
            refreshTokenRepository.deleteOldestTokenOfUser(newUser.getId());
        }

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .deviceId(deviceId)
                .build();
    }
}
