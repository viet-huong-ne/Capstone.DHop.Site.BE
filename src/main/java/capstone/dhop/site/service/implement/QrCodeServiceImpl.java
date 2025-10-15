package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.User;
import capstone.dhop.site.repository.UserRepository;
import capstone.dhop.site.service.interfaces.QrCodeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "QR Service")
public class QrCodeServiceImpl implements QrCodeService {
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;
    private String backendUrl;

    @Override
    public String generateSessionQr(Long sessionId) {
        try {
            String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();
            User user = userRepository.findByUserUUID(userUUID)
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

            Map<String, Object> data = new HashMap<>();
            data.put("sessionId", sessionId);
            data.put("userId", user.getId());

            String qrContent = objectMapper.writeValueAsString(data);
            // Sinh QR code
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrCodeWriter.encode(qrContent, BarcodeFormat.QR_CODE, 300, 300);

            ByteArrayOutputStream pngOutput = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", pngOutput);
            byte[] pngData = pngOutput.toByteArray();

            String qrBase64 = "data:image/png;base64," + Base64.getEncoder().encodeToString(pngData);

            return qrBase64;

        } catch (WriterException | IOException e) {
            log.error(e.getMessage());
            throw new ApplicationException(ErrorConstant.GENERATE_QR_FAILED);
        }
    }
}
