package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.request.auth.IntrospectRequest;
import capstone.dhop.site.dto.response.auth.IntrospectResponse;
import capstone.dhop.site.dto.response.auth.TokenPairResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.Permission;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.enums.PermissionEnum;
import capstone.dhop.site.service.interfaces.TokenService;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Token Service")
class TokenServiceImpl implements TokenService {

    @Value("${dhop.site.jwtKey}")
    private String KEY;

    @Value("${dhop.site.validDuration}")
    private long VALID_DURATION;

    @Value("${dhop.site.refreshableDuration}")
    private long REFRESHABLE_DURATION;

    @Value("${dhop.site.resetDuration}")
    private long RESET_DURATION;

    private MACSigner signer;
    private MACVerifier verifier;

    @PostConstruct
    public void init() throws JOSEException {
        byte[] keyBytes = KEY.getBytes(StandardCharsets.UTF_8);
        this.signer = new MACSigner(keyBytes);
        this.verifier = new MACVerifier(keyBytes);
    }

    @Override
    public TokenPairResponse generateTokenPair(User user) {
        String accessToken = generateToken(user, VALID_DURATION, false);
        String refreshToken = generateToken(user, REFRESHABLE_DURATION, true);

        return new TokenPairResponse(accessToken, refreshToken);
    }

    @Override
    public JWTClaimsSet verifyToken(String token, Long durationInSeconds, boolean isRefresh)
            throws ParseException, JOSEException {

        SignedJWT signedJWT = SignedJWT.parse(token);

        if (!signedJWT.verify(verifier)) {
            log.error("Failed to verify token: {}", token);
            throw new ApplicationException(ErrorConstant.INVALID_TOKEN);
        }

        JWTClaimsSet claimsSet = signedJWT.getJWTClaimsSet();
        Date now = new Date();

        String tokeType = claimsSet.getStringClaim("type");
        String expectedType = isRefresh ? "refresh" : "access";

        if (!expectedType.equals(tokeType)) {
            log.warn("Token type mismatch: Expected {}, Got: {}", tokeType, expectedType);
            throw new ApplicationException(ErrorConstant.INVALID_TOKEN);
        }

        // Verify expiration
        Date expirationTime = claimsSet.getExpirationTime();
        if (expirationTime == null) {
            log.warn("Token missing expiration time");
            throw new ApplicationException(ErrorConstant.INVALID_TOKEN);
        }

        if (now.after(expirationTime)) {
            log.debug("Token expired: {}", expirationTime);
            throw new ApplicationException(ErrorConstant.TOKEN_EXPIRED);
        }

        if (isRefresh) {
            Date issueTime = claimsSet.getIssueTime();
            if (issueTime == null) {
                throw new ApplicationException(ErrorConstant.INVALID_TOKEN);
            }

            // Verify refresh token
            Date maxExpiryTime = Date.from(issueTime.toInstant().plus(durationInSeconds, ChronoUnit.SECONDS));

            if (now.after(maxExpiryTime)) {
                log.debug("Refresh token exceed maximum duration");
                throw new ApplicationException(ErrorConstant.TOKEN_EXPIRED);
            }
        }
        return claimsSet;
    }

    @Override
    public IntrospectResponse introspectToken(IntrospectRequest request) {
        try {
            JWTClaimsSet claims = verifyToken(request.getToken(), VALID_DURATION, false);

            return IntrospectResponse.builder()
                    .userUUID(claims.getSubject())
                    .valid(true)
                    .build();

        } catch (ApplicationException e) {
            log.debug("Token introspection failed: {}", e.getMessage());
            return IntrospectResponse.builder().valid(false).build();

        } catch (JOSEException | ParseException e) {
            log.error("Token introspection error", e);
            return IntrospectResponse.builder().valid(false).build();
        }
    }

    @Override
    public String generateResetToken(User user) {
        return generateToken(user, RESET_DURATION, false);
    }

    @Override
    public JWTClaimsSet extractClaims(String token) {
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);
            return signedJWT.getJWTClaimsSet();
        } catch (ParseException e) {
            throw new ApplicationException(ErrorConstant.INVALID_TOKEN);
        }
    }

    private String generateToken(User user, Long expireIn, Boolean isRefreshToken) {
        try {
            Instant now = Instant.now();
            Instant expireTime = now.plus(expireIn, ChronoUnit.SECONDS);

            // Build claims
            JWTClaimsSet.Builder claimsBuilder = new JWTClaimsSet.Builder()
                    .subject(user.getUserUUID())
                    .issuer("dhop.site")
                    .issueTime(Date.from(now))
                    .expirationTime(Date.from(expireTime))
                    .jwtID(UUID.randomUUID().toString())
                    .claim("type", isRefreshToken ? "refresh" : "access");

            String scope = buildRole(user);

            if (!scope.isEmpty()) {
                claimsBuilder.claim("scope", scope);
            }

            // Add permission only for accessToken
            if (!isRefreshToken) {
                List<PermissionEnum> permissions = buildPermissions(user);
                claimsBuilder.claim("permissions", permissions);
                claimsBuilder.claim("subscriptions", buildPermissionSubscription(user));
            }

            JWTClaimsSet jwtClaimsSet = claimsBuilder.build();
            SignedJWT signedJWT = new SignedJWT(new JWSHeader(JWSAlgorithm.HS512), jwtClaimsSet);
            signedJWT.sign(signer);

            log.debug("Generated {} token for user: {}", isRefreshToken ? "refresh" : "access", user.getEmail());

            return signedJWT.serialize();
        } catch (JOSEException e) {
            log.error("Failed to generate token for user: {}", user.getEmail(), e);
            throw new ApplicationException(ErrorConstant.TOKEN_GENERATION_FAILED);
        }
    }

    private String buildRole(User user) {
        StringJoiner joiner = new StringJoiner(" ");
        if (!CollectionUtils.isEmpty(user.getRoles())) {
            user.getRoles().forEach(role -> joiner.add("ROLE_" + role.getName()));
        }
        return joiner.toString();
    }

    private List<PermissionEnum> buildPermissions(User user) {
        if (CollectionUtils.isEmpty(user.getRoles())) {
            return Collections.emptyList();
        }

        return user.getRoles().stream()
                .flatMap(role ->
                        role.getPermissions().stream().map(Permission::getName).distinct())
                .toList();
    }

    private Set<String> buildPermissionSubscription(User user) {
        if (CollectionUtils.isEmpty(user.getCurrentUserSubscriptionsPermissions())) {
            return Collections.emptySet();
        }

        return user.getCurrentUserSubscriptionsPermissions();
    }
}
