package com.enterprise.framework.logging.masking;

import com.enterprise.framework.logging.config.LoggingProperties;
import org.apache.commons.lang3.StringUtils;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Masks sensitive fields in log output using field-name detection, regex patterns,
 * and last-N-visible digit rules for account numbers, cards, SSN, PAN, JWT, API keys, etc.
 */
public class SensitiveFieldMasker implements LogMasker {

    private final LoggingProperties.Masking masking;

    public SensitiveFieldMasker(LoggingProperties properties) {
        this.masking = properties.getMasking();
    }

    @Override
    public String mask(String input) {
        if (!masking.isEnabled() || input == null || input.isBlank()) {
            return input;
        }
        String masked = input;
        for (String pattern : masking.getRegexPatterns()) {
            masked = applyRegexMask(masked, Pattern.compile(pattern));
        }
        for (var entry : masking.getCustomPatterns().entrySet()) {
            masked = applyRegexMask(masked, Pattern.compile(entry.getValue()));
        }
        masked = maskNamedFields(masked);
        return masked;
    }

    public String maskValue(String fieldName, String value) {
        if (!masking.isEnabled() || value == null) {
            return value;
        }
        if (isSensitiveField(fieldName)) {
            return maskLastVisible(value);
        }
        return mask(value);
    }

    private String maskNamedFields(String input) {
        String result = input;
        for (String field : masking.getSensitiveFieldNames()) {
            Pattern fieldPattern = Pattern.compile(
                    "(?i)(\"" + Pattern.quote(field) + "\"\\s*:\\s*\")([^\"]+)(\")");
            result = applyFieldPattern(result, fieldPattern);
            fieldPattern = Pattern.compile(
                    "(?i)(" + Pattern.quote(field) + "\\s*[:=]\\s*)(\\S+)");
            result = applyFieldPattern(result, fieldPattern);
        }
        return result;
    }

    private String applyFieldPattern(String input, Pattern pattern) {
        Matcher matcher = pattern.matcher(input);
        StringBuilder builder = new StringBuilder();
        while (matcher.find()) {
            String prefix = matcher.group(1);
            String value = matcher.group(2);
            String suffix = matcher.groupCount() >= 3 ? matcher.group(3) : "";
            matcher.appendReplacement(builder, Matcher.quoteReplacement(prefix + maskLastVisible(value) + suffix));
        }
        matcher.appendTail(builder);
        return builder.toString();
    }

    private String applyRegexMask(String input, Pattern pattern) {
        Matcher matcher = pattern.matcher(input);
        StringBuilder builder = new StringBuilder();
        while (matcher.find()) {
            if (matcher.groupCount() >= 2) {
                String prefix = matcher.group(1);
                String value = matcher.group(matcher.groupCount());
                matcher.appendReplacement(builder,
                        Matcher.quoteReplacement(prefix + maskLastVisible(value)));
            } else {
                matcher.appendReplacement(builder, Matcher.quoteReplacement(maskLastVisible(matcher.group())));
            }
        }
        matcher.appendTail(builder);
        return builder.toString();
    }

    private boolean isSensitiveField(String fieldName) {
        if (fieldName == null) {
            return false;
        }
        String normalized = fieldName.toLowerCase(Locale.ROOT);
        return masking.getSensitiveFieldNames().stream()
                .anyMatch(name -> normalized.contains(name.toLowerCase(Locale.ROOT)));
    }

    public String maskLastVisible(String value) {
        if (value == null || value.isBlank()) {
            return value;
        }
        String token = value;
        String bearerPrefix = "";
        if (token.regionMatches(true, 0, "Bearer ", 0, 7)) {
            bearerPrefix = token.substring(0, 7);
            token = token.substring(7);
        }
        int visible = Math.max(0, masking.getVisibleSuffixLength());
        if (token.length() <= visible) {
            return bearerPrefix + repeatMask(token.length());
        }
        String suffix = token.substring(token.length() - visible);
        return bearerPrefix + repeatMask(token.length() - visible) + suffix;
    }

    private String repeatMask(int count) {
        if (count <= 0) {
            return "";
        }
        return StringUtils.repeat(masking.getMaskCharacter(), count);
    }
}
