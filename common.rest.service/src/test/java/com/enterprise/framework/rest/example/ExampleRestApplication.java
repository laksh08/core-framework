package com.enterprise.framework.rest.example;

import com.enterprise.framework.core.annotation.BaseRestEndpoint;
import com.enterprise.framework.core.exception.ValidationException;
import com.enterprise.framework.rest.exception.GlobalRestExceptionHandler;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@Import(GlobalRestExceptionHandler.class)
public class ExampleRestApplication {

    public static void main(String[] args) {
        SpringApplication.run(ExampleRestApplication.class, args);
    }

    @RestController
    @BaseRestEndpoint
    static class DemoController {

        @GetMapping("/api/demo")
        String demo() {
            return "ok";
        }

        @GetMapping("/api/error")
        void error() {
            throw new ValidationException("demo validation error");
        }
    }
}
