package com.enterprise.framework.soap.interceptor;

import com.enterprise.framework.soap.config.SoapProperties;
import org.springframework.ws.context.MessageContext;
import org.springframework.ws.server.EndpointInterceptor;
import org.springframework.ws.soap.saaj.SaajSoapMessage;

import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.StringWriter;
import java.util.regex.Pattern;

/**
 * Applies payload prefix and strips namespaces from SOAP responses.
 */
public class PayloadPrefixInterceptor implements EndpointInterceptor {

    private static final Pattern NAMESPACE_PATTERN = Pattern.compile("\\sxmlns(:\\w+)?=\"[^\"]*\"");

    private final SoapProperties.Response responseProperties;

    public PayloadPrefixInterceptor(SoapProperties properties) {
        this.responseProperties = properties.getResponse();
    }

    @Override
    public boolean handleRequest(MessageContext messageContext, Object endpoint) {
        return true;
    }

    @Override
    public boolean handleResponse(MessageContext messageContext, Object endpoint) {
        if (!(messageContext.getResponse() instanceof SaajSoapMessage soapMessage)) {
            return true;
        }
        try {
            StringWriter writer = new StringWriter();
            Transformer transformer = TransformerFactory.newInstance().newTransformer();
            transformer.transform(new DOMSource(soapMessage.getDocument()), new StreamResult(writer));
            String payload = writer.toString();
            if (responseProperties.isStripNamespaces()) {
                payload = NAMESPACE_PATTERN.matcher(payload).replaceAll("");
            }
            if (responseProperties.getPayloadPrefix() != null && !responseProperties.getPayloadPrefix().isBlank()) {
                payload = responseProperties.getPayloadPrefix() + payload;
            }
            messageContext.setProperty("framework.soap.normalizedPayload", payload);
        } catch (Exception ex) {
            // Non-fatal — response still delivered
        }
        return true;
    }

    @Override
    public boolean handleFault(MessageContext messageContext, Object endpoint) {
        return handleResponse(messageContext, endpoint);
    }

    @Override
    public void afterCompletion(MessageContext messageContext, Object endpoint, Exception ex) {
        // no-op
    }
}
