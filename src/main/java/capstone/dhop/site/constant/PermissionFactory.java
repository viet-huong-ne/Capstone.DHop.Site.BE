package capstone.dhop.site.constant;

import java.util.*;
import java.util.stream.Collectors;

public class PermissionFactory {

    public static final String BASE = "BASE";
    public static final String VIP = "VIP";
    public static final String BASE_BOOST = "BASE_BOOST";
    public static final String VIP_BOOST = "VIP_BOOST";

    // Permission types
    public static final String TEAM_SIZE_LIMIT = "TEAM_SIZE_LIMIT";
    public static final String MAX_BOOKING_LIMIT = "MAX_BOOKING_LIMIT";
    public static final String URGENT_BOOKING = "URGENT_BOOKING_FEATURE";
    public static final String VIEW_STATISTICS = "VIEW_STATISTICS_FEATURE";
    public static final String BOOST = "BOOST";


    private static final Map<String, PermissionRule> RULES = new HashMap<>();

    static {
        // BASE
        register(BASE, TEAM_SIZE_LIMIT, 15);
        register(BASE, MAX_BOOKING_LIMIT, 4);
        register(BASE, URGENT_BOOKING, "DENIED");
        register(BASE, VIEW_STATISTICS, "DENIED");

        // VIP
        register(VIP, TEAM_SIZE_LIMIT, "UNLIMITED");
        register(VIP, MAX_BOOKING_LIMIT, "UNLIMITED");
        register(VIP, URGENT_BOOKING, "ALLOWED");
        register(VIP, VIEW_STATISTICS, "ALLOWED");

        //BASE BOOST - lưu theo tin còn ở subscription lưu theo ngày
        register(BASE_BOOST, BOOST, 1);

        //VIP BOOST - lưu theo tin còn ở subscription lưu theo ngày
        register(VIP_BOOST, BOOST, 5);
    }

    private static void register(String type, String name, Object value) {
        String key = type + "_" + name;
        RULES.put(key, new PermissionRule(key, type, name, value));
    }

    public static PermissionRule get(String type, String name) {
        String key = type + "_" + name;
        return Optional.ofNullable(RULES.get(key))
                .orElseThrow(() -> new IllegalArgumentException("Permission rule not found: " + key));
    }

    public static Set<String> keysFor(String type) {
        return RULES.values().stream()
                .filter(rule -> rule.type().equals(type))
                .map(PermissionRule::key)
                .collect(Collectors.toSet());
    }

    public static List<PermissionRule> rulesFor(String type) {
        return RULES.values().stream().filter(r -> r.type().equals(type)).toList();
    }
}
