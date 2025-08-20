package capstone.dhop.site.configuration.security;

import capstone.dhop.site.constant.ApplicationProperties;
import capstone.dhop.site.dto.request.IntrospectRequest;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.service.TokenService;
import com.nimbusds.jose.JOSEException;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Component;

import javax.crypto.spec.SecretKeySpec;
import java.text.ParseException;

@Component
@RequiredArgsConstructor
@Slf4j(topic = "Application JwtDecoder")
public class ApplicationJwtDecoder implements JwtDecoder {

    private final ApplicationProperties applicationProperties;
    private final TokenService tokenService;
    private NimbusJwtDecoder nimbusJwtDecoder;

    @PostConstruct
    public void init() {
        SecretKeySpec secretKeySpec = new SecretKeySpec(applicationProperties.getJwtKey().getBytes(), "HS512");
        nimbusJwtDecoder = NimbusJwtDecoder.withSecretKey(secretKeySpec)
                .macAlgorithm(MacAlgorithm.HS512)
                .build();
    }

    @Override
    public Jwt decode(String token) throws JwtException {
        try {
            var response = tokenService.introspect(IntrospectRequest.builder().accessToken(token).build());
            if (!response.isValid()) {
                throw new ApplicationException(ErrorConstant.INVALID_TOKEN);
            }
        } catch (JOSEException | ParseException e) {
            log.error("Token error {}", e.getMessage());
            throw new ApplicationException(ErrorConstant.INVALID_TOKEN);
        }

        return nimbusJwtDecoder.decode(token);
    }
}

