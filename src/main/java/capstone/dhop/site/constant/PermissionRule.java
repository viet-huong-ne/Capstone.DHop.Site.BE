package capstone.dhop.site.constant;

public record PermissionRule(String key, String type, String name, Object value) {

    public int asInt() {
        if (value instanceof Integer integer) {
            return integer;
        }
        if ("UNLIMITED".equals(value)) {
            return Integer.MAX_VALUE;
        }
        return Integer.parseInt(value.toString());
    }

    public boolean asBoolean() {
        return "ALLOWED".equals(value);
    }

    public String asString() {
        return value.toString();
    }

}
