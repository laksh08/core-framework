package com.enterprise.framework.core.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

/**
 * Provides NoScriptValidator capabilities for the enterprise framework.
 */
public class NoScriptValidator implements ConstraintValidator<NoScript, String> {

    private static final Pattern SCRIPT_PATTERN = Pattern.compile(
            "(?i)<\\s*script|javascript:|on\\w+\\s*=",
            Pattern.CASE_INSENSITIVE
    );

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true;
        }
        return !SCRIPT_PATTERN.matcher(value).find();
    }
}
