package capstone.dhop.site.service.implement;

import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.nosql.OTP;
import capstone.dhop.site.repository.nosql.OtpRepository;
import capstone.dhop.site.service.interfaces.OtpService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "OTP Service")
public class OtpServiceImpl implements OtpService {

    private static final Long OTP_EXPIRATION_MINUTES = 5L;
    private static final SecureRandom secureRandom = new SecureRandom();
    private final OtpRepository otpRepository;
    private final TemplateEngine templateEngine;
    private final JavaMailSender javaMailSender;
    private final PasswordEncoder passwordEncoder;

    @Override
    public String generateOTP(String email) {
        String otpCode = String.valueOf(100000 + secureRandom.nextInt(900000));

        otpRepository.deleteByEmail(email);

        otpRepository.save(
                OTP.builder()
                        .email(email)
                        .otpCode(passwordEncoder.encode(otpCode))
                        .expiredAt(Instant.now().plus(OTP_EXPIRATION_MINUTES, ChronoUnit.MINUTES))
                        .build());

        return otpCode;
    }

    @Override
    public void validateOtpThenDelete(String email, String OTP) {
        OTP otp =
                otpRepository
                        .findByEmail(email)
                        .orElseThrow(() -> new ApplicationException(ErrorConstant.EMAIL_NOT_FOUND));
        boolean matches = passwordEncoder.matches(OTP, otp.getOtpCode());

        if (!matches) {
            throw new ApplicationException(ErrorConstant.OTP_NOT_MATCHES);
        }

        if (otp.getExpiredAt().isBefore(Instant.now())) {
            otpRepository.delete(otp); // remove trash OTP
            throw new ApplicationException(ErrorConstant.EXPIRED_OTP);
        }

        // Delete correct OTP after verify
        otpRepository.delete(otp);
    }
}
