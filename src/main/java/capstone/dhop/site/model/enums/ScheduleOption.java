package capstone.dhop.site.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ScheduleOption {
    PACKAGE_FIXED("PACKAGE_FIXED", "Theo package cố định"),
    FLEXIBLE_WEEK("FLEXIBLE_WEEK", "Chọn lịch linh hoạt (1 tuần)"),
    URGENT("URGENT", "Urgent Booking");

    private final String code;
    private final String description;

    public static ScheduleOption fromCode(String code) {
        for (ScheduleOption option : values()) {
            if (option.code.equals(code)) {
                return option;
            }
        }
        return null;
    }
}

