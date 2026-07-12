package com.enterprise.framework.soap.client;

import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import org.springframework.ws.client.core.WebServiceTemplate;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Factory for outbound SOAP clients.
 */
public class SoapClientFactory {

    private final Jaxb2Marshaller marshaller;
    private final SoapClientProperties properties;
    private final Map<String, WebServiceTemplate> clients = new ConcurrentHashMap<>();

    public SoapClientFactory(Jaxb2Marshaller marshaller, SoapClientProperties properties) {
        this.marshaller = marshaller;
        this.properties = properties;
    }

    public WebServiceTemplate create(String serviceId) {
        return clients.computeIfAbsent(serviceId, id -> buildTemplate(properties.getDefaultUri()));
    }

    public WebServiceTemplate create(String serviceId, String endpointUri) {
        return clients.computeIfAbsent(serviceId, id -> buildTemplate(endpointUri));
    }

    private WebServiceTemplate buildTemplate(String endpointUri) {
        WebServiceTemplate template = new WebServiceTemplate();
        template.setMarshaller(marshaller);
        template.setUnmarshaller(marshaller);
        if (endpointUri != null) {
            template.setDefaultUri(endpointUri);
        }
        return template;
    }
}
