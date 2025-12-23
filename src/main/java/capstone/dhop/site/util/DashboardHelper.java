package capstone.dhop.site.util;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;

public class DashboardHelper {

    private static final NumberFormat VND_FORMAT = NumberFormat.getNumberInstance(new Locale("vi", "VN"));
    // Luôn hiển thị 2 chữ số thập phân và làm tròn (ví dụ: 66.6666 -> 66.67)
    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("0.00");

    static {
        VND_FORMAT.setMaximumFractionDigits(0);
    }

    /**
     * Format số tiền VND
     */
    public static String formatVND(BigDecimal amount) {
        if (amount == null) return "0 VND";
        return VND_FORMAT.format(amount) + " VND";
    }

    /**
     * Format số tiền VND (Double)
     */
    public static String formatVND(Double amount) {
        if (amount == null) return "0 VND";
        return formatVND(BigDecimal.valueOf(amount));
    }

    /**
     * Format số giờ
     */
    public static String formatHours(Double hours) {
        if (hours == null) return "0 giờ";
        return DECIMAL_FORMAT.format(hours) + " giờ";
    }

    /**
     * Format số với dấu phẩy
     */
    public static String formatNumber(Number number) {
        if (number == null) return "0";
        return VND_FORMAT.format(number).replace(" VND", "");
    }

    /**
     * Format số lớn (K, M)
     */
    public static String formatLargeNumber(Number number) {
        if (number == null) return "0";
        double value = number.doubleValue();
        if (value >= 1_000_000) {
            return DECIMAL_FORMAT.format(value / 1_000_000) + "M";
        } else if (value >= 1_000) {
            return DECIMAL_FORMAT.format(value / 1_000) + "K";
        }
        return formatNumber(number);
    }

    /**
     * Format date label cho chart
     * Sử dụng DateTimeUtils để đồng bộ với timezone của server (VN zone)
     */
    public static String formatDateLabel(LocalDate date, String type) {
        if (date == null) return "";
        if ("month".equalsIgnoreCase(type)) {
            return DateTimeUtils.formatMonth(date);
        }
        return DateTimeUtils.format(date);
    }

    /**
     * Tính phần trăm thay đổi
     */
    public static Double calculatePercentChange(Number current, Number previous) {
        if (previous == null || previous.doubleValue() == 0) {
            return current != null && current.doubleValue() > 0 ? 100.0 : 0.0;
        }
        if (current == null) return 0.0;
        double change = ((current.doubleValue() - previous.doubleValue()) / previous.doubleValue()) * 100;
        return Math.round(change * 100.0) / 100.0;
    }

    /**
     * Xác định trend (up, down, stable)
     */
    public static String determineTrend(Double percentChange) {
        if (percentChange == null) return "stable";
        if (Math.abs(percentChange) < 0.1) return "stable";
        return percentChange > 0 ? "up" : "down";
    }

    /**
     * Format rating với sao
     */
    public static String formatRating(Double rating) {
        if (rating == null) return "0 ⭐";
        return DECIMAL_FORMAT.format(rating) + " ⭐";
    }

    /**
     * Format rating distribution
     */
    public static String formatRatingDistribution(
            java.util.Map<Integer, Long> ratingCount, java.util.Map<Integer, Double> percentages) {
        if (ratingCount == null || percentages == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 5; i >= 1; i--) {
            if (ratingCount.containsKey(i) && percentages.containsKey(i)) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(i)
                        .append("⭐: ")
                        .append(DECIMAL_FORMAT.format(percentages.get(i)))
                        .append("%");
            }
        }
        return sb.toString();
    }

    /**
     * Làm tròn về 2 chữ số thập phân, trả về 0 nếu null.
     */
    public static double roundTwoDecimals(Double value) {
        if (value == null) return 0.0;
        return Math.round(value * 100.0) / 100.0;
    }
}
