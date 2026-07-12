package com.enterprise.framework.logging.masking;

/**
 * Masks sensitive values in log messages.
 */
public interface LogMasker {

    String mask(String input);
}
