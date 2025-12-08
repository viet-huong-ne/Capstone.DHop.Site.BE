package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.response.training.TrainingSessionResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.Booking;
import capstone.dhop.site.model.TrainingSession;
import capstone.dhop.site.model.User;
import capstone.dhop.site.repository.BookingRepository;
import capstone.dhop.site.repository.TrainingSessionRepository;
import capstone.dhop.site.repository.UserRepository;
import capstone.dhop.site.service.interfaces.QrCodeService;
import capstone.dhop.site.util.DateTimeUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "QR Service")
class QrCodeServiceImpl implements QrCodeService {
    private final UserRepository userRepository;
    private final TrainingSessionRepository trainingSessionRepository;
    private final BookingRepository bookingRepository;
    private final ObjectMapper objectMapper;

    @Override
    public String generateSessionQr(Long sessionId) {
        try {
            String userUUID =
                    SecurityContextHolder.getContext().getAuthentication().getName();
            User user = userRepository
                    .findByUserUUID(userUUID)
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

            TrainingSession trainingSession = trainingSessionRepository
                    .findTrainingSessionById(sessionId)
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.TRAINING_SESSION_NOT_NULL));

            TrainingSessionResponse trainingSessionResponse = TrainingSessionResponse.builder()
                    .id(trainingSession.getId())
                    .scheduledTime(DateTimeUtils.format(trainingSession.getScheduledTime()))
                    .durationMinutes(trainingSession.getDurationMinutes())
                    .endTime(DateTimeUtils.format(
                            trainingSession.getScheduledTime().plusMinutes(trainingSession.getDurationMinutes())))
                    .sessionNo(trainingSession.getSessionNo())
                    .statusName(trainingSession.getStatus().getStatusName())
                    .build();

            Map<String, Object> data = new HashMap<>();
            data.put("userId", user.getId());
            data.put("address", trainingSession.getBooking().getAddress());
            data.put("customerName", user.getName());
            data.put("trainingSession", trainingSessionResponse);

            String json = objectMapper.writeValueAsString(data);

            byte[] utf8Json = json.getBytes(java.nio.charset.StandardCharsets.UTF_8);
            String qrContent = new String(utf8Json, java.nio.charset.StandardCharsets.UTF_8);

            // Set UTF-8 encode hint for QR
            com.google.zxing.qrcode.QRCodeWriter qrCodeWriter = new QRCodeWriter();
            Map<com.google.zxing.EncodeHintType, Object> hints = new HashMap<>();
            hints.put(com.google.zxing.EncodeHintType.CHARACTER_SET, "UTF-8");

            BitMatrix bitMatrix = qrCodeWriter.encode(
                    qrContent, BarcodeFormat.QR_CODE, 200, 200, hints // ✅ here
                    );

            ByteArrayOutputStream pngOutput = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", pngOutput);
            byte[] pngData = pngOutput.toByteArray();

            return "data:image/png;base64," + Base64.getEncoder().encodeToString(pngData);

        } catch (WriterException | IOException e) {
            log.error(e.getMessage());
            throw new ApplicationException(ErrorConstant.GENERATE_QR_FAILED);
        }
    }

    @Override
    public String generateBookingQr(Long bookingId) {
        try {
            String userUUID =
                    SecurityContextHolder.getContext().getAuthentication().getName();
            User user = userRepository
                    .findByUserUUID(userUUID)
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

            Booking booking = bookingRepository
                    .findBookingById(bookingId)
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

            // Kiểm tra quyền sở hữu booking
            if (!booking.getCustomer().getId().equals(user.getId())) {
                throw new ApplicationException(ErrorConstant.UNAUTHORIZED);
            }

            Map<String, Object> data = new HashMap<>();
            data.put("bookingId", booking.getId());
            data.put("customerId", user.getId());
            data.put("customerName", user.getName());
            data.put("address", booking.getAddress());
            data.put("startTime", booking.getStartTime());
            data.put("endTime", booking.getEndTime());
            data.put("bookingDate", booking.getBookingDate());
            data.put("timestamp", System.currentTimeMillis()); // Thêm timestamp để đảm bảo tính duy nhất

            String json = objectMapper.writeValueAsString(data);

            byte[] utf8Json = json.getBytes(java.nio.charset.StandardCharsets.UTF_8);
            String qrContent = new String(utf8Json, java.nio.charset.StandardCharsets.UTF_8);

            // Set UTF-8 encode hint for QR
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            Map<com.google.zxing.EncodeHintType, Object> hints = new HashMap<>();
            hints.put(com.google.zxing.EncodeHintType.CHARACTER_SET, "UTF-8");

            BitMatrix bitMatrix = qrCodeWriter.encode(qrContent, BarcodeFormat.QR_CODE, 200, 200, hints);

            ByteArrayOutputStream pngOutput = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", pngOutput);
            byte[] pngData = pngOutput.toByteArray();

            return "data:image/png;base64," + Base64.getEncoder().encodeToString(pngData);

        } catch (WriterException | IOException e) {
            log.error("Error generating booking QR code: {}", e.getMessage());
            throw new ApplicationException(ErrorConstant.GENERATE_QR_FAILED);
        }
    }

    @Override
    public boolean validateBookingQr(String qrCodeData, Long bookingId) {
        try {
            // Decode base64 nếu là image
            String jsonData;
            if (qrCodeData.startsWith("data:image/png;base64,")) {
                // Nếu là base64 image, cần decode và đọc QR code
                // Tạm thời giả sử qrCodeData là JSON string trực tiếp
                // Trong thực tế có thể cần thêm logic decode QR code image
                throw new ApplicationException(ErrorConstant.INVALID_QR_CODE);
            } else {
                jsonData = qrCodeData;
            }

            // Parse JSON
            Map<String, Object> data = objectMapper.readValue(jsonData, Map.class);

            // Validate bookingId
            Long qrBookingId = Long.valueOf(data.get("bookingId").toString());
            if (!qrBookingId.equals(bookingId)) {
                log.warn("QR code booking ID mismatch: expected {}, got {}", bookingId, qrBookingId);
                return false;
            }

            // Validate booking exists
            Booking booking = bookingRepository
                    .findBookingById(bookingId)
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

            // Validate customer ID
            Long qrCustomerId = Long.valueOf(data.get("customerId").toString());
            if (!booking.getCustomer().getId().equals(qrCustomerId)) {
                log.warn(
                        "QR code customer ID mismatch: expected {}, got {}",
                        booking.getCustomer().getId(),
                        qrCustomerId);
                return false;
            }

            return true;

        } catch (Exception e) {
            log.error("Error validating booking QR code: {}", e.getMessage());
            return false;
        }
    }
}
