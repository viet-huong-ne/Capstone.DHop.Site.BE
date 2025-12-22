package capstone.dhop.site.util;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Utility class for string manipulation operations
 * Provides reusable methods for common string operations
 * 
 * @author DHop Development Team
 * @version 1.0
 * @since 2024
 */
public final class StringUtils {

    // Private constructor to prevent instantiation
    private StringUtils() {
        throw new AssertionError("Utility class cannot be instantiated");
    }

    /**
     * Check if string is null or empty after trimming
     * @param str String to check
     * @return true if string is null or empty
     */
    public static boolean isEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }

    /**
     * Check if string is not null and not empty after trimming
     * @param str String to check
     * @return true if string is not null and not empty
     */
    public static boolean isNotEmpty(String str) {
        return !isEmpty(str);
    }

    /**
     * Check if string is null or blank (only whitespace)
     * @param str String to check
     * @return true if string is null or blank
     */
    public static boolean isBlank(String str) {
        return str == null || str.isBlank();
    }

    /**
     * Check if string is not blank
     * @param str String to check
     * @return true if string is not blank
     */
    public static boolean isNotBlank(String str) {
        return !isBlank(str);
    }

    /**
     * Capitalize first letter of string
     * @param str String to capitalize
     * @return Capitalized string or null if input is null
     */
    public static String capitalize(String str) {
        if (isEmpty(str)) return str;
        return Character.toUpperCase(str.charAt(0)) + str.substring(1).toLowerCase();
    }

    /**
     * Capitalize first letter of each word
     * @param str String to capitalize
     * @return String with each word capitalized
     */
    public static String capitalizeWords(String str) {
        if (isEmpty(str)) return str;
        
        String[] words = str.split("\\s+");
        return Arrays.stream(words)
            .map(StringUtils::capitalize)
            .collect(Collectors.joining(" "));
    }

    /**
     * Convert string to snake_case
     * @param str String to convert
     * @return snake_case string
     */
    public static String toSnakeCase(String str) {
        if (isEmpty(str)) return str;
        
        return str.replaceAll("([a-z])([A-Z])", "$1_$2")
                  .replaceAll("([A-Z])([A-Z][a-z])", "$1_$2")
                  .toLowerCase();
    }

    /**
     * Convert string to camelCase
     * @param str String to convert
     * @return camelCase string
     */
    public static String toCamelCase(String str) {
        if (isEmpty(str)) return str;
        
        String[] words = str.split("[_\\s-]+");
        if (words.length == 0) return str;
        
        StringBuilder result = new StringBuilder(words[0].toLowerCase());
        for (int i = 1; i < words.length; i++) {
            result.append(capitalize(words[i]));
        }
        return result.toString();
    }

    /**
     * Convert string to PascalCase
     * @param str String to convert
     * @return PascalCase string
     */
    public static String toPascalCase(String str) {
        if (isEmpty(str)) return str;
        
        String camelCase = toCamelCase(str);
        return Character.toUpperCase(camelCase.charAt(0)) + camelCase.substring(1);
    }

    /**
     * Remove Vietnamese diacritics from string
     * @param str String with diacritics
     * @return String without diacritics
     */
    public static String removeDiacritics(String str) {
        if (isEmpty(str)) return str;
        
        String normalized = Normalizer.normalize(str, Normalizer.Form.NFD);
        return normalized.replaceAll("\\p{M}", "")
                        .replace('đ', 'd')
                        .replace('Đ', 'D');
    }

    /**
     * Truncate string to specified length with ellipsis
     * @param str String to truncate
     * @param maxLength Maximum length (including ellipsis)
     * @return Truncated string
     */
    public static String truncate(String str, int maxLength) {
        if (isEmpty(str) || str.length() <= maxLength) return str;
        
        if (maxLength <= 3) return str.substring(0, maxLength);
        return str.substring(0, maxLength - 3) + "...";
    }

    /**
     * Truncate string to specified length with custom suffix
     * @param str String to truncate
     * @param maxLength Maximum length (including suffix)
     * @param suffix Suffix to append
     * @return Truncated string
     */
    public static String truncate(String str, int maxLength, String suffix) {
        if (isEmpty(str) || str.length() <= maxLength) return str;
        
        int suffixLength = suffix != null ? suffix.length() : 0;
        if (maxLength <= suffixLength) return str.substring(0, maxLength);
        return str.substring(0, maxLength - suffixLength) + suffix;
    }

    /**
     * Pad string to the left with specified character
     * @param str String to pad
     * @param length Total length after padding
     * @param padChar Character to use for padding
     * @return Padded string
     */
    public static String padLeft(String str, int length, char padChar) {
        if (str == null) str = "";
        if (str.length() >= length) return str;
        
        return String.valueOf(padChar).repeat(length - str.length()) + str;
    }

    /**
     * Pad string to the right with specified character
     * @param str String to pad
     * @param length Total length after padding
     * @param padChar Character to use for padding
     * @return Padded string
     */
    public static String padRight(String str, int length, char padChar) {
        if (str == null) str = "";
        if (str.length() >= length) return str;
        
        return str + String.valueOf(padChar).repeat(length - str.length());
    }

    /**
     * Reverse string
     * @param str String to reverse
     * @return Reversed string
     */
    public static String reverse(String str) {
        if (isEmpty(str)) return str;
        return new StringBuilder(str).reverse().toString();
    }

    /**
     * Count occurrences of substring in string
     * @param str String to search in
     * @param substring Substring to count
     * @return Number of occurrences
     */
    public static int countOccurrences(String str, String substring) {
        if (isEmpty(str) || isEmpty(substring)) return 0;
        
        int count = 0;
        int index = 0;
        while ((index = str.indexOf(substring, index)) != -1) {
            count++;
            index += substring.length();
        }
        return count;
    }

    /**
     * Replace multiple spaces with single space
     * @param str String to normalize
     * @return Normalized string
     */
    public static String normalizeSpaces(String str) {
        if (isEmpty(str)) return str;
        return str.trim().replaceAll("\\s+", " ");
    }

    /**
     * Remove all whitespace from string
     * @param str String to process
     * @return String without whitespace
     */
    public static String removeWhitespace(String str) {
        if (isEmpty(str)) return str;
        return str.replaceAll("\\s+", "");
    }

    /**
     * Join collection of strings with delimiter
     * @param collection Collection of strings
     * @param delimiter Delimiter to use
     * @return Joined string
     */
    public static String join(Collection<String> collection, String delimiter) {
        if (collection == null || collection.isEmpty()) return "";
        return String.join(delimiter != null ? delimiter : "", collection);
    }

    /**
     * Join array of strings with delimiter
     * @param array Array of strings
     * @param delimiter Delimiter to use
     * @return Joined string
     */
    public static String join(String[] array, String delimiter) {
        if (array == null || array.length == 0) return "";
        return String.join(delimiter != null ? delimiter : "", array);
    }

    /**
     * Split string and trim each part
     * @param str String to split
     * @param delimiter Delimiter regex
     * @return List of trimmed parts
     */
    public static List<String> splitAndTrim(String str, String delimiter) {
        if (isEmpty(str)) return List.of();
        
        return Arrays.stream(str.split(delimiter))
            .map(String::trim)
            .filter(s -> !s.isEmpty())
            .collect(Collectors.toList());
    }

    /**
     * Check if string contains substring (case insensitive)
     * @param str String to search in
     * @param substring Substring to find
     * @return true if substring is found
     */
    public static boolean containsIgnoreCase(String str, String substring) {
        if (str == null || substring == null) return false;
        return str.toLowerCase().contains(substring.toLowerCase());
    }

    /**
     * Check if string starts with prefix (case insensitive)
     * @param str String to check
     * @param prefix Prefix to find
     * @return true if string starts with prefix
     */
    public static boolean startsWithIgnoreCase(String str, String prefix) {
        if (str == null || prefix == null) return false;
        return str.toLowerCase().startsWith(prefix.toLowerCase());
    }

    /**
     * Check if string ends with suffix (case insensitive)
     * @param str String to check
     * @param suffix Suffix to find
     * @return true if string ends with suffix
     */
    public static boolean endsWithIgnoreCase(String str, String suffix) {
        if (str == null || suffix == null) return false;
        return str.toLowerCase().endsWith(suffix.toLowerCase());
    }

    /**
     * Get default value if string is null or empty
     * @param str String to check
     * @param defaultValue Default value to return
     * @return Original string or default value
     */
    public static String defaultIfEmpty(String str, String defaultValue) {
        return isEmpty(str) ? defaultValue : str;
    }

    /**
     * Get default value if string is null
     * @param str String to check
     * @param defaultValue Default value to return
     * @return Original string or default value
     */
    public static String defaultIfNull(String str, String defaultValue) {
        return str == null ? defaultValue : str;
    }

    /**
     * Mask sensitive information (show only first and last n characters)
     * @param str String to mask
     * @param visibleChars Number of visible characters at start and end
     * @param maskChar Character to use for masking
     * @return Masked string
     */
    public static String mask(String str, int visibleChars, char maskChar) {
        if (isEmpty(str) || str.length() <= visibleChars * 2) return str;
        
        int maskLength = str.length() - (visibleChars * 2);
        return str.substring(0, visibleChars) 
             + String.valueOf(maskChar).repeat(maskLength)
             + str.substring(str.length() - visibleChars);
    }

    /**
     * Mask email address (show first char and domain)
     * Example: john.doe@example.com -> j******@example.com
     * @param email Email to mask
     * @return Masked email
     */
    public static String maskEmail(String email) {
        if (isEmpty(email) || !email.contains("@")) return email;
        
        String[] parts = email.split("@");
        if (parts[0].length() <= 1) return email;
        
        return parts[0].charAt(0) + "******@" + parts[1];
    }

    /**
     * Mask phone number (show only last 4 digits)
     * Example: +84901234567 -> *******4567
     * @param phone Phone to mask
     * @return Masked phone
     */
    public static String maskPhone(String phone) {
        if (isEmpty(phone) || phone.length() <= 4) return phone;
        
        int maskLength = phone.length() - 4;
        return "*".repeat(maskLength) + phone.substring(phone.length() - 4);
    }

    /**
     * Generate random alphanumeric string
     * @param length Length of string to generate
     * @return Random alphanumeric string
     */
    public static String randomAlphanumeric(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder sb = new StringBuilder(length);
        java.util.Random random = new java.util.Random();
        
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    /**
     * Generate random numeric string
     * @param length Length of string to generate
     * @return Random numeric string
     */
    public static String randomNumeric(int length) {
        StringBuilder sb = new StringBuilder(length);
        java.util.Random random = new java.util.Random();
        
        for (int i = 0; i < length; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }

    /**
     * Check if string is palindrome
     * @param str String to check
     * @return true if string is palindrome
     */
    public static boolean isPalindrome(String str) {
        if (isEmpty(str)) return false;
        String cleaned = str.replaceAll("\\s+", "").toLowerCase();
        return cleaned.equals(reverse(cleaned));
    }

    /**
     * Convert string to slug (URL-friendly format)
     * Example: "Hello World!" -> "hello-world"
     * @param str String to convert
     * @return URL-friendly slug
     */
    public static String toSlug(String str) {
        if (isEmpty(str)) return str;
        
        return removeDiacritics(str)
            .toLowerCase()
            .replaceAll("[^a-z0-9\\s-]", "")
            .trim()
            .replaceAll("\\s+", "-")
            .replaceAll("-+", "-");
    }

    /**
     * Wrap text to specified line width
     * @param text Text to wrap
     * @param lineWidth Maximum line width
     * @return Wrapped text with line breaks
     */
    public static String wrapText(String text, int lineWidth) {
        if (isEmpty(text) || lineWidth <= 0) return text;
        
        StringBuilder wrapped = new StringBuilder();
        String[] words = text.split("\\s+");
        int currentLineLength = 0;
        
        for (String word : words) {
            if (currentLineLength + word.length() > lineWidth && currentLineLength > 0) {
                wrapped.append("\n");
                currentLineLength = 0;
            }
            if (currentLineLength > 0) {
                wrapped.append(" ");
                currentLineLength++;
            }
            wrapped.append(word);
            currentLineLength += word.length();
        }
        
        return wrapped.toString();
    }
}

