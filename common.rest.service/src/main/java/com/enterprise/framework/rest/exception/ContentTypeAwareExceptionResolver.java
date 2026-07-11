package com.enterprise.framework.rest.exception;

import com.enterprise.framework.core.mapper.UnifiedErrorResponseMapper;
import com.enterprise.framework.core.model.UnifiedErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerExceptionResolver;
import org.springframework.web.servlet.ModelAndView;

import java.io.IOException;

/**
 * Routes exceptions to REST JSON/XML based on Content-Type when not handled by controller advice.
 */
@Component
public class ContentTypeAwareExceptionResolver implements HandlerExceptionResolver {

    private final TransportTypeResolver transportTypeResolver;
    private final ObjectMapper objectMapper;
    private final XmlMapper xmlMapper;

    public ContentTypeAwareExceptionResolver(
            TransportTypeResolver transportTypeResolver,
            ObjectMapper objectMapper,
            XmlMapper xmlMapper
    ) {
        this.transportTypeResolver = transportTypeResolver;
        this.objectMapper = objectMapper;
        this.xmlMapper = xmlMapper;
    }

    @Override
    public ModelAndView resolveException(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler,
            Exception ex
    ) {
        if (transportTypeResolver.resolve(request) == TransportTypeResolver.TransportType.SOAP) {
            return null;
        }
        try {
            UnifiedErrorResponse body = UnifiedErrorResponseMapper.fromException(ex);
            if (transportTypeResolver.resolve(request) == TransportTypeResolver.TransportType.REST_XML) {
                writeUnified(response, body, MediaType.APPLICATION_XML);
            } else {
                writeUnified(response, body, MediaType.APPLICATION_JSON);
            }
            return new ModelAndView();
        } catch (IOException ioException) {
            return null;
        }
    }

    private void writeUnified(HttpServletResponse response, UnifiedErrorResponse body, MediaType mediaType)
            throws IOException {
        response.setStatus(resolveStatus(body));
        response.setContentType(mediaType.toString());
        if (mediaType.includes(MediaType.APPLICATION_XML)) {
            response.getWriter().write(xmlMapper.writeValueAsString(body));
        } else {
            response.getWriter().write(objectMapper.writeValueAsString(body));
        }
    }

    private int resolveStatus(UnifiedErrorResponse body) {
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
