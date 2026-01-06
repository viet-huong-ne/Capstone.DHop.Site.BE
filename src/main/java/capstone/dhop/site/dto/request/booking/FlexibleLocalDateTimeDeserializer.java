package capstone.dhop.site.dto.request.booking;

import capstone.dhop.site.util.DateTimeUtils;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import java.io.IOException;
import java.time.LocalDateTime;

/**
 * Custom deserializer cho LocalDateTime để chấp nhận format từ request:
 * - yyyy-MM-dd HH:mm:ss (space separated with seconds)
 * - yyyy-MM-dd HH:mm (space separated without seconds)
 * - yyyy-MM-dd HH:mm:ss.SSS (space separated with milliseconds)
 * - yyyy-MM-ddTHH:mm:ss (ISO format with seconds)
 * - yyyy-MM-ddTHH:mm (ISO format without seconds)
 * - yyyy-MM-ddTHH:mm:ss.SSS (ISO format with milliseconds)
 *
 * Sử dụng DateTimeUtils.parseDateTimeFromRequest() để parse.
 */
public class FlexibleLocalDateTimeDeserializer extends JsonDeserializer<LocalDateTime> {

    @Override
    public LocalDateTime deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        String dateTimeString = p.getText();
        if (dateTimeString == null || dateTimeString.trim().isEmpty()) {
            return null;
        }

        LocalDateTime result = DateTimeUtils.parseDateTimeFromRequest(dateTimeString);
        if (result == null) {
            // Sử dụng weirdStringException để throw JsonProcessingException đúng cách
            throw ctxt.weirdStringException(
                    dateTimeString,
                    LocalDateTime.class,
                    "Expected format: yyyy-MM-dd HH:mm:ss, yyyy-MM-dd HH:mm, yyyy-MM-ddTHH:mm:ss, or yyyy-MM-ddTHH:mm (ISO format)");
        }
        return result;
    }
}
