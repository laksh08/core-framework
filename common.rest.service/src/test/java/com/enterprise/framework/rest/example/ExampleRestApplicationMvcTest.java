package com.enterprise.framework.rest.example;

import com.enterprise.framework.rest.exception.GlobalRestExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ExampleRestApplicationMvcTest {

    @Test
    void returnsUnifiedErrorResponse() throws Exception {
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new ExampleRestApplication.DemoController())
                .setControllerAdvice(new GlobalRestExceptionHandler(java.util.List.of()))
                .build();

        mockMvc.perform(get("/api/error").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.returnStatus.returnCode").value("F"));
    }

    @Test
    void returnsSuccessPayload() throws Exception {
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new ExampleRestApplication.DemoController()).build();
        mockMvc.perform(get("/api/demo"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content().string("ok"));
    }
}
