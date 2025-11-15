package capstone.dhop.site.service.interfaces;

public interface QrCodeService {
    String generateSessionQr(Long sessionId);
    
    String generateBookingQr(Long bookingId);
    
    boolean validateBookingQr(String qrCodeData, Long bookingId);
}
