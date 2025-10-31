package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.response.training.TrainingSessionResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.TrainingSession;
import capstone.dhop.site.model.User;
import capstone.dhop.site.repository.TrainingSessionRepository;
import capstone.dhop.site.repository.UserRepository;
import capstone.dhop.site.service.interfaces.QrCodeService;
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
    private final ObjectMapper objectMapper;

    @Override
    public String generateSessionQr(Long sessionId) {
        try {
            String userUUID =
                    SecurityContextHolder.getContext().getAuthentication().getName();
            User user = userRepository
                    .findByUserUUID(userUUID)
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

            TrainingSession trainingSession = trainingSessionRepository.findById(sessionId)
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.TRAINING_SESSION_NOT_NULL));

            TrainingSessionResponse trainingSessionResponse = TrainingSessionResponse.builder()
                    .id(trainingSession.getId())
                    .scheduledTime(trainingSession.getScheduledTime())
                    .durationMinutes(trainingSession.getDurationMinutes())
                    .endTime(trainingSession.getScheduledTime().plusMinutes(trainingSession.getDurationMinutes()))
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

            // ✅ Set UTF-8 encode hint for QR
            com.google.zxing.qrcode.QRCodeWriter qrCodeWriter = new QRCodeWriter();
            Map<com.google.zxing.EncodeHintType, Object> hints = new HashMap<>();
            hints.put(com.google.zxing.EncodeHintType.CHARACTER_SET, "UTF-8");

            BitMatrix bitMatrix = qrCodeWriter.encode(
                    qrContent,
                    BarcodeFormat.QR_CODE,
                    200,
                    200,
                    hints // ✅ here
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

}
