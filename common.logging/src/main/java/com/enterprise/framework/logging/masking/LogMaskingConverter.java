package com.enterprise.framework.logging.masking;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.pattern.CompositeConverter;

/**
 * Logback converter that masks sensitive data in log messages.
 */
public class LogMaskingConverter extends CompositeConverter<ILoggingEvent> {

    private static volatile LogMasker masker = input -> input;

    public static void registerMasker(LogMasker logMasker) {
        masker = logMasker != null ? logMasker : input -> input;
    }

    @Override
    protected String transform(ILoggingEvent event, String in) {
        return masker.mask(in);
    }
}
