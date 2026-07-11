package com.enterprise.framework.service.example;

import com.enterprise.framework.core.annotation.BaseRestEndpoint;
import com.enterprise.framework.core.annotation.BaseService;
import com.enterprise.framework.core.exception.BusinessException;
import com.enterprise.framework.core.model.ServiceResult;
import com.enterprise.framework.core.validation.AllowedValues;
import com.enterprise.framework.core.validation.NoHtml;
import com.enterprise.framework.core.validation.NoScript;
import com.enterprise.framework.service.base.AbstractDomainService;
import com.enterprise.framework.service.validation.RequestValidator;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.stereotype.Service;

@SpringBootApplication(scanBasePackages = "com.enterprise.framework")
public class ExampleApplication {

    public static void main(String[] args) {
        SpringApplication.run(ExampleApplication.class, args);
    }
}

@BaseRestEndpoint
@RequestMapping("/api/v1/examples")
@RestController
class ExampleController {

    private final ExampleService exampleService;

    ExampleController(ExampleService exampleService) {
        this.exampleService = exampleService;
    }

    @PostMapping
    public ServiceResult<ExampleResponse> create(@RequestBody ExampleRequest request) {
        return exampleService.create(request);
    }

    @GetMapping("/{id}/error")
    public void triggerError(@PathVariable String id) {
        throw new BusinessException("Example not found: " + id);
    }
}

record ExampleRequest(
        @NoScript @NoHtml String name,
        @AllowedValues({"STANDARD", "PREMIUM"}) String tier
) {
}

record ExampleResponse(String id, String name, String tier) {
}

@BaseService
@Service
class ExampleService extends AbstractDomainService {

    private final RequestValidator requestValidator;

    ExampleService(RequestValidator requestValidator) {
        this.requestValidator = requestValidator;
    }

    ServiceResult<ExampleResponse> create(ExampleRequest request) {
        requestValidator.validate(request);
        return execute(() -> new ExampleResponse("EX-001", request.name(), request.tier()));
    }
}
