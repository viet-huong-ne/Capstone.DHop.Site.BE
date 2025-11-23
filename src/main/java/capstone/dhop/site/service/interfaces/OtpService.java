package capstone.dhop.site.service.interfaces;

public interface OtpService {

    String generateOTP(String email);

    void validateOtp(String email, String OTP);

    void deleteOtp(String email);
}
