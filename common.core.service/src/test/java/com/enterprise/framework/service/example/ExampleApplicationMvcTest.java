package com.enterprise.framework.service.example;

import com.enterprise.framework.service.exception.GlobalRestExceptionHandler;
import com.enterprise.framework.service.validation.RequestValidator;
import com.enterprise.framework.service.config.ServiceProperties;
import jakarta.validation.Validation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Standalone MVC integration test without full Spring Boot context.
 */
@ExtendWith(MockitoExtension.class)
class ExampleApplicationMvcTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        ServiceProperties properties = new ServiceProperties();
        RequestValidator requestValidator = new RequestValidator(
                Validation.buildDefaultValidatorFactory().getValidator(),
                properties
        );
        ExampleController controller = new ExampleController(new ExampleService(requestValidator));
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalRestExceptionHandler())
                .build();
    }

    @Test
    void createsExampleSuccessfully() throws Exception {
        mockMvc.perform(post("/api/v1/examples")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Demo","tier":"STANDARD"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("EX-001"));
    }

    @Test
    void returnsUnifiedErrorResponseForBusinessError() throws Exception {
        mockMvc.perform(get("/api/v1/examples/404/error")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.returnStatus.returnCode").value("F"))
                .andExpect(jsonPath("$.returnStatus.errorCode").value("SA-422"));
    }

    @Test
    void rejectsInvalidRequestPayload() throws Exception {
        mockMvc.perform(post("/api/v1/examples")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"<script>","tier":"STANDARD"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.returnStatus.errorCode").value("SA-400"));
    }
}
