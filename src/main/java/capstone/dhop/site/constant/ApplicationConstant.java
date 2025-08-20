package capstone.dhop.site.constant;


public class ApplicationConstant {

    public static class TokenConstant {
        public static final String CLAIM_SCOPE = "scope";
        public static final String CLAIM_TYPE = "type";
        public static final String ACCESS_TOKEN_TYPE = "access";
        public static final String REFRESH_TOKEN_TYPE = "refresh";
        public static final String ROLE_PREFIX = "ROLE_";
        public static final int MAX_REFRESH_TOKEN = 3;
    }

    public static class AuthConstant {
        public static final int MAX_AGE = 7 * 24 * 60 * 60; // 7Days
        public static final String ADMIN_EMAIL = "admin@gmail.com";
        public static final String ADMIN_ROLE = "ADMIN";
        public static final String ADMIN_PASSWORD = "admin";

    }
}
