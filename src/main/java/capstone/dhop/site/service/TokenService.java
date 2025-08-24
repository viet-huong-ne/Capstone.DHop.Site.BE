package capstone.dhop.site.service;

import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.StringJoiner;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

import capstone.dhop.site.constant.ApplicationConstant;
import capstone.dhop.site.constant.ApplicationProperties;
import capstone.dhop.site.dto.request.IntrospectRequest;
import capstone.dhop.site.dto.response.IntrospectResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.RefreshToken;
import capstone.dhop.site.model.User;
import capstone.dhop.site.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Token Service")
public class TokenService {

    private final ApplicationProperties applicationProperties;
    private final ApplicationConstant applicationConstant;
    private final RefreshTokenRepository refreshTokenRepository;

    public String generateToken(User user, Long duration, String tokenType) {
        long expiryEpochMillis =
                Instant.now().plus(duration, ChronoUnit.SECONDS).toEpochMilli();

        JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder()
                .subject(String.valueOf(user.getId()))
                .issuer(applicationProperties.getIssuer())
                .issueTime(new Date())
                .expirationTime(new Date(expiryEpochMillis))
                .jwtID(UUID.randomUUID().toString())
                .claim(applicationConstant.getScope(), buildScope(user))
                .claim(applicationConstant.getType(), tokenType)
                .build();

        return signJWT(jwtClaimsSet);
    }

    public IntrospectResponse introspect(IntrospectRequest request) {
        boolean isValid = true;
        try {
            verifyToken(request.getAccessToken(), request.getDeviceId(), applicationConstant.getAccess());
        } catch (ApplicationException | JOSEException | ParseException e) {
            isValid = false;
        }
        return IntrospectResponse.builder().valid(isValid).build();
    }

    public void verifyRefreshToken(String refreshToken, String deviceId) {
        try {
            verifyToken(refreshToken, deviceId, applicationConstant.getRefresh());
        } catch (ApplicationException | JOSEException | ParseException e) {
            log.error("{}", e.toString());
        }
    }

    public RefreshToken saveRefreshToken(User user, String token, String deviceId) {
        if (deviceId == null || deviceId.isBlank()) {
            deviceId = UUID.randomUUID().toString();
        }
        long refreshableDuration = applicationProperties.getRefreshableDuration();
        return refreshTokenRepository.save(RefreshToken.builder()
                .token(token)
                .expiryDate(Instant.now().plus(refreshableDuration, ChronoUnit.SECONDS))
                .user(user)
                .revoked(false)
                .deviceId(deviceId)
                .build());
    }

    public SignedJWT verifyToken(String token, String deviceId, String tokenType) throws JOSEException, ParseException {
        JWSVerifier jwsVerifier =
                new MACVerifier(applicationProperties.getJwtKey().getBytes());
        SignedJWT signedJWT = SignedJWT.parse(token);

        if (!signedJWT.verify(jwsVerifier)) {
            throw new ApplicationException(ErrorConstant.VERIFY_TOKEN_FAILED);
        }

        Date expiryTime = signedJWT.getJWTClaimsSet().getExpirationTime();
        if (expiryTime.before(new Date())) {
            log.warn(
                    "Token expired for user={}, jti={}",
                    signedJWT.getJWTClaimsSet().getSubject(),
                    signedJWT.getJWTClaimsSet().getJWTID());
            throw new ApplicationException(ErrorConstant.TOKEN_EXPIRED);
        }

        String type = signedJWT.getJWTClaimsSet().getStringClaim(applicationConstant.getType());
        if (!tokenType.equals(type)) {
            throw new ApplicationException(ErrorConstant.TOKEN_TYPE_MISMATCH);
        }

        if (applicationConstant.getRefresh().equals(type)) {
            refreshTokenRepository
                    .findByTokenAndDeviceId(token, deviceId)
                    .filter(refreshToken -> !refreshToken.isRevoked())
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.TOKEN_REVOKED));
        }

        return signedJWT;
    }

    private String signJWT(JWTClaimsSet claimsSet) {

        JWSHeader header = new JWSHeader(JWSAlgorithm.HS512);

        Payload payload = new Payload(claimsSet.toJSONObject());

        JWSObject jwsObject = new JWSObject(header, payload);

        try {
            jwsObject.sign(new MACSigner(applicationProperties.getJwtKey().getBytes()));
            return jwsObject.serialize();
        } catch (JOSEException e) {
            log.error("Cannot create token", e);
            throw new ApplicationException(ErrorConstant.INVALID_TOKEN);
        }
    }

    private String buildScope(User user) {
        StringJoiner stringJoiner = new StringJoiner(" ");
        if (!CollectionUtils.isEmpty(user.getRoles())) {
            user.getRoles().forEach(role -> stringJoiner.add(applicationConstant.getRole() + role.getName()));
            // For future extends feature RBAC
        }
        return stringJoiner.toString();
    }
}
