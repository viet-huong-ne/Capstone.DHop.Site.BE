package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.request.auth.EmailRequest;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.nosql.OTP;
import capstone.dhop.site.repository.nosql.OtpRepository;
import capstone.dhop.site.service.interfaces.MailService;
import capstone.dhop.site.service.interfaces.OtpService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "OTP Service")
class OtpServiceImpl implements OtpService {

    private static final Long OTP_EXPIRATION_MINUTES = 5L;
    private static final SecureRandom secureRandom = new SecureRandom();
    private final OtpRepository otpRepository;
    private final PasswordEncoder passwordEncoder;
    private final MailService mailService;

    @Override
    public String generateOTP(String email) {
        // Tạo mã OTP 6 chữ số
        String otpCode = String.valueOf(100000 + secureRandom.nextInt(900000));

        otpRepository.deleteByEmail(email);

        Instant expiredAt = Instant.now().plus(OTP_EXPIRATION_MINUTES, ChronoUnit.MINUTES);

        otpRepository.save(OTP.builder()
                .email(email)
                .otpCode(passwordEncoder.encode(otpCode))
                .expiredAt(expiredAt)
                .used(false)
                .build());
        ZonedDateTime vnTime = expiredAt.atZone(ZoneId.of("Asia/Ho_Chi_Minh"));
        log.info("OTP hết hạn lúc (VN): {}", vnTime);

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
