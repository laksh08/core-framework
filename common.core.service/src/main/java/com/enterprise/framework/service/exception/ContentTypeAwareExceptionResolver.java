package com.enterprise.framework.service.exception;

import com.enterprise.framework.core.exception.FrameworkException;
import com.enterprise.framework.core.exception.SoapFaultException;
import com.enterprise.framework.core.mapper.UnifiedErrorResponseMapper;
import com.enterprise.framework.core.model.UnifiedErrorResponse;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerExceptionResolver;
import org.springframework.web.servlet.ModelAndView;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Routes exceptions to REST JSON/XML or SOAP fault XML based on Content-Type.
 */
@Component
@ConditionalOnClass(HandlerExceptionResolver.class)
public class ContentTypeAwareExceptionResolver implements HandlerExceptionResolver {

    private final TransportTypeResolver transportTypeResolver;
    private final GlobalSoapExceptionHandler soapExceptionHandler;
    private final XmlMapper xmlMapper;

    public ContentTypeAwareExceptionResolver(
            TransportTypeResolver transportTypeResolver,
            GlobalSoapExceptionHandler soapExceptionHandler,
            XmlMapper xmlMapper
    ) {
        this.transportTypeResolver = transportTypeResolver;
        this.soapExceptionHandler = soapExceptionHandler;
        this.xmlMapper = xmlMapper;
    }

    @Override
    public ModelAndView resolveException(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler,
            Exception ex
    ) {
        try {
            TransportTypeResolver.TransportType transport = transportTypeResolver.resolve(request);
            if (transport == TransportTypeResolver.TransportType.SOAP) {
                writeSoapFault(response, ex);
            } else if (transport == TransportTypeResolver.TransportType.REST_XML) {
                writeUnified(response, UnifiedErrorResponseMapper.fromException(ex),
                        MediaType.APPLICATION_XML);
            } else {
                writeUnified(response, UnifiedErrorResponseMapper.fromException(ex),
                        MediaType.APPLICATION_JSON);
            }
            return new ModelAndView();
        } catch (IOException ioException) {
            return null;
        }
    }

    private void writeSoapFault(HttpServletResponse response, Exception ex) throws IOException {
        String faultXml = soapExceptionHandler.toSoapFaultXml(ex);
        response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        response.setContentType("application/soap+xml;charset=UTF-8");
        response.getOutputStream().write(faultXml.getBytes(StandardCharsets.UTF_8));
    }

    private void writeUnified(HttpServletResponse response, UnifiedErrorResponse body, MediaType mediaType)
            throws IOException {
        int status = exStatus(body);
        response.setStatus(status);
        response.setContentType(mediaType.toString());
        if (mediaType.includes(MediaType.APPLICATION_XML)) {
            response.getWriter().write(xmlMapper.writeValueAsString(body));
        } else {
            response.getWriter().write(new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(body));
        }
    }

    private int exStatus(UnifiedErrorResponse body) {
        if (body.returnStatus().errorCode() != null && body.returnStatus().errorCode().startsWith("SA-4")) {
            return switch (body.returnStatus().errorCode()) {
                case "SA-401" -> 401;
                case "SA-403" -> 403;
                default -> 400;
            };
        }
        return 500;
    }
}
