package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.AuthRequest;
import capstone.dhop.site.dto.request.TokenRequest;
import capstone.dhop.site.dto.response.AuthResponse;
import com.nimbusds.jose.JOSEException;

import java.text.ParseException;

public interface IAuthService {
    AuthResponse login(AuthRequest request);

    AuthResponse refreshToken(TokenRequest request) throws ParseException, JOSEException;

    AuthResponse register(AuthRequest request);
}
