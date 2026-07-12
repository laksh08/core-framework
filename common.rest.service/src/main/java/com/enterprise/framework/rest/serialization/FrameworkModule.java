package com.enterprise.framework.rest.serialization;

import com.fasterxml.jackson.databind.Module;
import com.fasterxml.jackson.databind.module.SimpleModule;

/**
 * Framework Jackson module placeholder for shared serializers.
 */
public class FrameworkModule extends SimpleModule {

    public FrameworkModule() {
        super("framework-module");
    }
}
