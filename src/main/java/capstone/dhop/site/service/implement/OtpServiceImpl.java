package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.request.auth.EmailRequest;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.nosql.OTP;
import capstone.dhop.site.repository.nosql.OtpRepository;
import capstone.dhop.site.service.interfaces.MailService;
import capstone.dhop.site.service.interfaces.OtpService;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "OTP Service")
public class OtpServiceImpl implements OtpService {

    private static final Long OTP_EXPIRATION_MINUTES = 5L;
    private static final SecureRandom secureRandom = new SecureRandom();
    private final OtpRepository otpRepository;
    private final PasswordEncoder passwordEncoder;
    private final MailService mailService;

    @Override
    public String generateOTP(String email) {
        String otpCode = String.valueOf(100000 + secureRandom.nextInt(900000));

        otpRepository.deleteByEmail(email);

        otpRepository.save(OTP.builder()
                .email(email)
                .otpCode(passwordEncoder.encode(otpCode))
                .expiredAt(Instant.now().plus(OTP_EXPIRATION_MINUTES, ChronoUnit.MINUTES))
                .used(false)
                .build());

        return otpCode;
    }

    @Override
    @Transactional
    public void validateOtp(String email, String OTP) {
        OTP otp = otpRepository
                .findByEmail(email)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.EMAIL_NOT_FOUND));

        // Nếu OTP đã dùng
        if (otp.isUsed()) {
            throw new ApplicationException(ErrorConstant.OTP_ALREADY_USED);
        }

        // Nếu OTP hết hạn
        if (otp.getExpiredAt().isBefore(Instant.now())) {
            otpRepository.delete(otp); // xoá OTP cũ

            EmailRequest emailRequest = EmailRequest.builder()
                    .to(email)
                    .subject("Xác nhận tài khoản")
                    .template("email")
                    .variables(Map.of("name", email, "OTP", generateOTP(email), "OTP_EXPIRATION_MINUTES", 5))
                    .build();

            mailService.sendEmail(emailRequest);

            throw new ApplicationException(ErrorConstant.EXPIRED_OTP_GENERATE_NEW);
        }

        boolean matches = passwordEncoder.matches(OTP, otp.getOtpCode());
        if (!matches) {
            throw new ApplicationException(ErrorConstant.OTP_NOT_MATCHES);
        }

        otp.setUsed(true);
        otpRepository.save(otp);
    }
}
