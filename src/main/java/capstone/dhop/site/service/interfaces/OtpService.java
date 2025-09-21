package capstone.dhop.site.service.interfaces;

public interface OtpService {

    String generateOTP(String email);

    void validateOtpThenDelete(String email, String OTP);
}
