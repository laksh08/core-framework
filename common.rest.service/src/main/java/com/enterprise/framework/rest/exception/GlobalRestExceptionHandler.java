package com.enterprise.framework.rest.exception;

import com.enterprise.framework.core.exception.AuthenticationException;
import com.enterprise.framework.core.exception.AuthorizationException;
import com.enterprise.framework.core.exception.BusinessException;
import com.enterprise.framework.core.exception.FrameworkException;
import com.enterprise.framework.core.exception.ProviderException;
import com.enterprise.framework.core.exception.SoapFaultException;
import com.enterprise.framework.core.exception.TechnicalException;
import com.enterprise.framework.core.exception.ValidationException;
import com.enterprise.framework.core.mapper.UnifiedErrorResponseMapper;
import com.enterprise.framework.core.model.UnifiedErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

/**
 * Global REST exception handler producing the unified error response envelope.
 */
@RestControllerAdvice
public class GlobalRestExceptionHandler {

  private final List<RestExceptionHandlerContributor> contributors;

  public GlobalRestExceptionHandler(List<RestExceptionHandlerContributor> contributors) {
    this.contributors = contributors;
  }

  @ExceptionHandler(ValidationException.class)
  public ResponseEntity<UnifiedErrorResponse> handleValidation(ValidationException ex) {
    return buildResponse(ex, HttpStatus.BAD_REQUEST);
  }

  @ExceptionHandler(AuthenticationException.class)
  public ResponseEntity<UnifiedErrorResponse> handleAuthentication(AuthenticationException ex) {
    return buildResponse(ex, HttpStatus.UNAUTHORIZED);
  }

  @ExceptionHandler(AuthorizationException.class)
  public ResponseEntity<UnifiedErrorResponse> handleAuthorization(AuthorizationException ex) {
    return buildResponse(ex, HttpStatus.FORBIDDEN);
  }

  @ExceptionHandler(BusinessException.class)
  public ResponseEntity<UnifiedErrorResponse> handleBusiness(BusinessException ex) {
    return buildResponse(ex, HttpStatus.UNPROCESSABLE_CONTENT);
  }

  @ExceptionHandler({ProviderException.class, TechnicalException.class})
  public ResponseEntity<UnifiedErrorResponse> handleTechnical(FrameworkException ex) {
    return buildResponse(ex, HttpStatus.INTERNAL_SERVER_ERROR);
  }

  @ExceptionHandler(SoapFaultException.class)
  public ResponseEntity<UnifiedErrorResponse> handleSoapFault(SoapFaultException ex) {
    return buildResponse(ex, HttpStatus.INTERNAL_SERVER_ERROR);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<UnifiedErrorResponse> handleGeneral(Exception ex) {
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(UnifiedErrorResponseMapper.fromException(ex));
  }

  private ResponseEntity<UnifiedErrorResponse> buildResponse(FrameworkException ex, HttpStatus status) {
    return ResponseEntity.status(status).body(UnifiedErrorResponseMapper.fromException(ex));
  }
}
