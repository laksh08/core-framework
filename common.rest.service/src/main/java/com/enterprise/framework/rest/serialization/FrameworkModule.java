package com.enterprise.framework.rest.serialization;

import com.fasterxml.jackson.databind.Module;
import com.fasterxml.jackson.databind.module.SimpleModule;

/**
 * Framework Jackson module registering shared serializers and deserializers for REST payloads.
 */
public class FrameworkModule extends SimpleModule {

    /**
     * Creates the framework module with the standard module name.
     */
    public FrameworkModule() {
        super("framework-module");
    }
}
