package com.enterprise.framework.soap.jaxb;

import com.enterprise.framework.soap.config.SoapProperties;
import jakarta.xml.bind.JAXBException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;

/**
 * Provides JaxbConfiguration capabilities for the enterprise framework.
 */
@Configuration
public class JaxbConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public JaxbContextFactory jaxbContextFactory() {
        return new DefaultJaxbContextFactory();
    }

    @Bean
    @ConditionalOnMissingBean
    public Jaxb2Marshaller jaxb2Marshaller(SoapProperties properties) throws JAXBException {
        return DefaultJaxbContextFactory.marshaller(properties);
    }
}
