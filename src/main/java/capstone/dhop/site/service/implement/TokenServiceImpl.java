package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.request.auth.IntrospectRequest;
import capstone.dhop.site.dto.response.auth.IntrospectResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.User;
import capstone.dhop.site.service.interfaces.TokenService;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSVerifier;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.StringJoiner;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Token Service")
public class TokenServiceImpl implements TokenService {

    @Value("${dhop.site.jwtKey}")
    private String KEY;

    @Value("${dhop.site.validDuration}")
    private long VALID_DURATION;

    @Override
    public String generateToken(User user, Long expireIn, Boolean isRefreshToken) {
        JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
                .subject(user.getUserUUID())
                .issuer("dhop.site.io")
                .issueTime(new Date())
                .expirationTime(new Date(
                        Instant.now().plus(expireIn, ChronoUnit.SECONDS).toEpochMilli()))
                .jwtID(UUID.randomUUID().toString())
                .claim("scope", buildScope(user))
                .claim("type", isRefreshToken ? "refresh" : "access")
                .build();

        SignedJWT signedJWT = new SignedJWT(new JWSHeader(JWSAlgorithm.HS512), claimsSet);

        try {
            signedJWT.sign(new MACSigner(KEY.getBytes(StandardCharsets.UTF_8)));
        } catch (JOSEException e) {
            throw new RuntimeException(e);
        }

        return signedJWT.serialize();
    }

    @Override
    public JWTClaimsSet verifyToken(String token, Long durationInSeconds, boolean isRefresh)
            throws ParseException, JOSEException {
        JWSVerifier jwsVerifier = new MACVerifier(KEY.getBytes(StandardCharsets.UTF_8));
        SignedJWT signedJWT = SignedJWT.parse(token);
        if (!signedJWT.verify(jwsVerifier)) {
            throw new ApplicationException(ErrorConstant.UNAUTHENTICATED);
        }

        JWTClaimsSet claims = signedJWT.getJWTClaimsSet();

        Date now = new Date();

        if (isRefresh) {
            Date issueTime = claims.getIssueTime();
            if (issueTime == null) {
                throw new ApplicationException(ErrorConstant.INVALID_TOKEN);
            }
            Date expiryTime = Date.from(issueTime.toInstant().plus(durationInSeconds, ChronoUnit.SECONDS));

            if (now.after(expiryTime)) {
                throw new ApplicationException(ErrorConstant.TOKEN_EXPIRED);
            }

        } else {
            Date expirationTime = claims.getExpirationTime();
            if (expirationTime == null || now.after(expirationTime)) {
                throw new ApplicationException(ErrorConstant.TOKEN_EXPIRED);
            }
        }

        return claims;
    }

    @Override
    public IntrospectResponse introspectToken(IntrospectRequest request) {
        boolean valid = true;
        String userUUID = "";
        try {
            JWTClaimsSet jwtClaimsSet = verifyToken(request.getToken(), VALID_DURATION, false);
            userUUID = jwtClaimsSet.getSubject();
        } catch (ApplicationException | JOSEException | ParseException e) {
            valid = false;
        }
        return IntrospectResponse.builder().userUUID(userUUID).valid(valid).build();
    }

    private String buildScope(User user) {
        StringJoiner joiner = new StringJoiner(" ");
        if (!CollectionUtils.isEmpty(user.getRoles())) {
            user.getRoles().forEach(role -> joiner.add("ROLE_" + role.getName()));
        }
        return joiner.toString();
    }
}
