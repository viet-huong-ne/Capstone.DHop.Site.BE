package capstone.dhop.site.constant;

import java.util.Map;

public class SystemSettingConstant {
    public static final String KEY_VALID_DURATION = "KEY_VALID_DURATION";
    public static final String KEY_REFRESHABLE_DURATION = "KEY_REFRESHABLE_DURATION";
    public static final String KEY_RESET_DURATION = "KEY_RESET_DURATION";

    public static final Map<String, String> DEFAULT_CONFIGS = Map.of(
            KEY_VALID_DURATION, "86400",
            KEY_REFRESHABLE_DURATION, "604800",
            KEY_RESET_DURATION, "300"
    );
}
