package capstone.dhop.site.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum BookingNature {
    STANDARD("STANDARD", "Standard Booking - Đặt trước ngày diễn > 24h"),
    URGENT("URGENT", "Urgent Booking");

    private final String code;
    private final String description;

    public static BookingNature fromCode(String code) {
        for (BookingNature nature : values()) {
            if (nature.code.equals(code)) {
                return nature;
            }
        }
        return null;
    }
}

