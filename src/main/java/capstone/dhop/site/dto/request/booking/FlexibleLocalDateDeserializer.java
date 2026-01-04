package capstone.dhop.site.dto.request.booking;

import capstone.dhop.site.util.DateTimeUtils;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import java.io.IOException;
import java.time.LocalDate;

/**
 * Custom deserializer cho LocalDate để chấp nhận nhiều format từ request:
 * - yyyy-MM-dd (date only)
 * - yyyy-MM-dd HH:mm:ss (datetime string, lấy phần date)
 *
 * Sử dụng DateTimeUtils.parseDateFromRequest() để parse.
 */
public class FlexibleLocalDateDeserializer extends JsonDeserializer<LocalDate> {

    @Override
    public LocalDate deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        String dateString = p.getText();
        if (dateString == null || dateString.trim().isEmpty()) {
            return null;
        }

        LocalDate result = DateTimeUtils.parseDateFromRequest(dateString);
        if (result == null) {
            // Sử dụng weirdStringException để throw JsonProcessingException đúng cách
            throw ctxt.weirdStringException(
                    dateString, LocalDate.class, "Expected format: yyyy-MM-dd or yyyy-MM-dd HH:mm:ss");
        }
        return result;
    }
}
