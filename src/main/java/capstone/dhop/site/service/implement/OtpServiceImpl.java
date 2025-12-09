package capstone.dhop.site.service.implement;

import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.nosql.OTP;
import capstone.dhop.site.repository.nosql.OtpRepository;
import capstone.dhop.site.service.interfaces.MailService;
import capstone.dhop.site.service.interfaces.OtpService;
import capstone.dhop.site.util.DateTimeUtils;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
        ZonedDateTime vnTime = expiredAt.atZone(DateTimeUtils.VN_ZONE);
        log.info("OTP hết hạn lúc (VN): {}", vnTime);

        return otpCode;
    }

    @Override
    @Transactional
    public void validateOtp(String email, String OTP_code) {
        OTP otp = otpRepository
                .findByEmail(email)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.EMAIL_NOT_FOUND));

        // 1. Nếu OTP đã dùng
        if (otp.isUsed()) {
            throw new ApplicationException(ErrorConstant.OTP_ALREADY_USED);
        }

        // 2. Nếu OTP hết hạn
        if (otp.getExpiredAt().isBefore(Instant.now())) {
            otpRepository.delete(otp); // Xóa OTP cũ
            throw new ApplicationException(ErrorConstant.EXPIRED_OTP);
        }

        boolean matches = passwordEncoder.matches(OTP_code, otp.getOtpCode());
        if (!matches) {
            throw new ApplicationException(ErrorConstant.OTP_NOT_MATCHES);
        }

        otp.setUsed(true);
        otpRepository.save(otp);
    }

    @Override
    public void deleteOtp(String email) {
        otpRepository.findByEmail(email).ifPresent(otpRepository::delete);
    }
}
