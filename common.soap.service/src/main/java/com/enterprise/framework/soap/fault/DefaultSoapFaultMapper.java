package com.enterprise.framework.soap.fault;

import com.enterprise.framework.core.exception.FrameworkException;
import com.enterprise.framework.core.exception.SoapFaultException;
import com.enterprise.framework.core.mapper.UnifiedErrorResponseMapper;
import com.enterprise.framework.core.model.UnifiedErrorResponse;

/**
 * Default {@link SoapFaultMapper} implementation.
 */
public class DefaultSoapFaultMapper implements SoapFaultMapper {

    @Override
    public StandardSoapFault map(Throwable throwable) {
        UnifiedErrorResponse detail = UnifiedErrorResponseMapper.fromException(throwable);
        return new StandardSoapFault(resolveFaultCode(throwable), detail.returnStatus().errorMessage(), detail);
    }

    private String resolveFaultCode(Throwable throwable) {
        if (throwable instanceof SoapFaultException soapFaultException) {
            return soapFaultException.getFaultCode();
        }
        if (throwable instanceof FrameworkException frameworkException) {
            return frameworkException.getErrorCode().code();
        }
        return "SA-500";
    }
}
