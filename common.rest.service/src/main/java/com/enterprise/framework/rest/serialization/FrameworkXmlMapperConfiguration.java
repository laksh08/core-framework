package com.enterprise.framework.rest.serialization;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FrameworkXmlMapperConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public XmlMapper frameworkXmlMapper() {
        return XmlMapper.builder().build();
    }
}
