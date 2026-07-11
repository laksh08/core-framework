package com.enterprise.framework.core.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

/**
 * Provides NoSqlInjectionValidator capabilities for the enterprise framework.
 */
public class NoSqlInjectionValidator implements ConstraintValidator<NoSqlInjection, String> {

    private static final Pattern SQL_INJECTION_PATTERN = Pattern.compile(
            "(?i)(\\b(select|insert|update|delete|drop|union|exec|execute)\\b|--|;|/\\*|\\*/)"
    );

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true;
        }
        return !SQL_INJECTION_PATTERN.matcher(value).find();
    }
}
