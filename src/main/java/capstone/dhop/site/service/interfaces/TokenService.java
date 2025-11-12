package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.auth.IntrospectRequest;
import capstone.dhop.site.dto.response.auth.IntrospectResponse;
import capstone.dhop.site.dto.response.auth.TokenPairResponse;
import capstone.dhop.site.model.User;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jwt.JWTClaimsSet;

import java.text.ParseException;

public interface TokenService {

    JWTClaimsSet verifyToken(String token, Long durationInSeconds, boolean isRefresh)
            throws ParseException, JOSEException;

    IntrospectResponse introspectToken(IntrospectRequest request);

    TokenPairResponse generateTokenPair(User user);

    String generateResetToken(User user);

    JWTClaimsSet extractClaims(String token);
}
