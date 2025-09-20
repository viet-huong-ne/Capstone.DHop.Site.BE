package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.model.User;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jwt.JWTClaimsSet;

import java.text.ParseException;

public interface ITokenService {

    String generateToken(User user, Long expireIn, Boolean isRefreshToken);

    JWTClaimsSet verifyToken(String token, Long durationInSeconds, boolean isRefresh) throws ParseException, JOSEException;
}
