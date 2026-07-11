package com.enterprise.framework.service.aspect;

import com.enterprise.framework.core.annotation.BaseService;
import com.enterprise.framework.service.validation.RequestValidator;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Validates the first method argument before {@link BaseService} execution.
 */
@Aspect
@Component
@Order(0)
public class BaseServiceValidationAspect {

    private final RequestValidator requestValidator;

    public BaseServiceValidationAspect(RequestValidator requestValidator) {
        this.requestValidator = requestValidator;
    }

    @Around("@within(com.enterprise.framework.core.annotation.BaseService) || "
            + "@within(com.enterprise.framework.core.annotation.BaseProviderService)")
    public Object validateBeforeExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        Object[] args = joinPoint.getArgs();
        if (args.length > 0 && args[0] != null && !isPrimitiveOrWrapper(args[0].getClass())) {
            requestValidator.validate(args[0]);
        }
        return joinPoint.proceed();
    }

    private boolean isPrimitiveOrWrapper(Class<?> type) {
        return type.isPrimitive()
                || type.equals(String.class)
                || Number.class.isAssignableFrom(type)
                || type.equals(Boolean.class)
                || type.equals(Character.class);
    }
}
