package capstone.dhop.site.service;

import capstone.dhop.site.dto.request.AuthRequest;
import capstone.dhop.site.dto.request.IntrospectRequest;
import capstone.dhop.site.dto.response.AuthResponse;
import capstone.dhop.site.dto.response.IntrospectResponse;
import capstone.dhop.site.exception.BusinessException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.User;
import capstone.dhop.site.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j(topic = "Auth Service")
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthResponse login(AuthRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BusinessException(ErrorConstant.EMAIL_NOT_FOUND));

        boolean matches = passwordEncoder.matches(request.getPassword(), user.getPassword());

        if (!matches) {
            throw new BusinessException(ErrorConstant.PASSWORD_NOT_MATCH);
        }

        String token = jwtService.generateToken(user);

        return AuthResponse.builder().token(token).build();
    }

    public IntrospectResponse introspect(IntrospectRequest request){
        return null;
    }

}
