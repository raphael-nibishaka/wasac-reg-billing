package rapha.dev.java_app.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.Instant;
import java.util.List;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex, HttpServletRequest request) {
        log.warn("Resource not found on {} {}: {}", request.getMethod(), safePath(request), ex.getMessage());
        return buildResponse(HttpStatus.NOT_FOUND, SafeErrorMessages.NOT_FOUND, request, null);
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ErrorResponse> handleDuplicate(DuplicateResourceException ex, HttpServletRequest request) {
        String message = resolveBusinessMessage(ex.getMessage(), SafeErrorMessages.DATA_CONFLICT);
        return buildResponse(HttpStatus.BAD_REQUEST, message, request, null);
    }

    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<ErrorResponse> handleBusinessRule(BusinessRuleException ex, HttpServletRequest request) {
        String message = resolveBusinessMessage(ex.getMessage(), SafeErrorMessages.BAD_REQUEST);
        return buildResponse(HttpStatus.BAD_REQUEST, message, request, null);
    }

    @ExceptionHandler({
            BadCredentialsException.class,
            UsernameNotFoundException.class
    })
    public ResponseEntity<ErrorResponse> handleAuthenticationFailure(
            Exception ex,
            HttpServletRequest request
    ) {
        log.warn("Authentication failure on {} {}", request.getMethod(), safePath(request));
        return buildResponse(HttpStatus.UNAUTHORIZED, SafeErrorMessages.INVALID_CREDENTIALS, request, null);
    }

    @ExceptionHandler({
            InsufficientAuthenticationException.class,
            AuthenticationException.class
    })
    public ResponseEntity<ErrorResponse> handleAuthenticationRequired(
            Exception ex,
            HttpServletRequest request
    ) {
        return buildResponse(HttpStatus.UNAUTHORIZED, SafeErrorMessages.AUTHENTICATION_REQUIRED, request, null);
    }

    @ExceptionHandler({AuthorizationDeniedException.class, AccessDeniedException.class})
    public ResponseEntity<ErrorResponse> handleAccessDenied(Exception ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.FORBIDDEN, SafeErrorMessages.ACCESS_DENIED, request, null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<String> details = ex.getBindingResult().getFieldErrors().stream()
                .map(this::formatFieldError)
                .toList();
        return buildResponse(HttpStatus.BAD_REQUEST, SafeErrorMessages.VALIDATION_FAILED, request, details);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(
            ConstraintViolationException ex,
            HttpServletRequest request
    ) {
        List<String> details = ex.getConstraintViolations().stream()
                .map(violation -> violation.getPropertyPath() + ": " + ErrorMessageSanitizer.forClient(violation.getMessage()))
                .toList();
        return buildResponse(HttpStatus.BAD_REQUEST, SafeErrorMessages.VALIDATION_FAILED, request, details);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadableBody(
            HttpMessageNotReadableException ex,
            HttpServletRequest request
    ) {
        log.warn("Malformed request body on {} {}", request.getMethod(), safePath(request));
        return buildResponse(HttpStatus.BAD_REQUEST, SafeErrorMessages.MALFORMED_REQUEST, request, null);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingParameter(
            MissingServletRequestParameterException ex,
            HttpServletRequest request
    ) {
        return buildResponse(HttpStatus.BAD_REQUEST, SafeErrorMessages.INVALID_PARAMETER, request, null);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex,
            HttpServletRequest request
    ) {
        return buildResponse(HttpStatus.BAD_REQUEST, SafeErrorMessages.INVALID_PARAMETER, request, null);
    }

    @ExceptionHandler({DataIntegrityViolationException.class, DataAccessException.class})
    public ResponseEntity<ErrorResponse> handleDataAccess(Exception ex, HttpServletRequest request) {
        log.error("Data access error on {} {}", request.getMethod(), safePath(request), ex);
        return buildResponse(HttpStatus.BAD_REQUEST, SafeErrorMessages.DATA_INTEGRITY, request, null);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(Exception ex, HttpServletRequest request) {
        log.error("Unhandled exception on {} {}", request.getMethod(), safePath(request), ex);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, SafeErrorMessages.INTERNAL_ERROR, request, null);
    }

    private String resolveBusinessMessage(String rawMessage, String fallback) {
        if (!ErrorMessageSanitizer.isSafeBusinessMessage(rawMessage)) {
            log.warn("Unsafe business error message suppressed: {}", rawMessage);
            return fallback;
        }
        return ErrorMessageSanitizer.forClient(rawMessage);
    }

    private String formatFieldError(FieldError error) {
        String field = error.getField();
        String message = ErrorMessageSanitizer.forClient(error.getDefaultMessage());
        return field + ": " + message;
    }

    private String safePath(HttpServletRequest request) {
        String uri = request.getRequestURI();
        if (uri == null) {
            return "/";
        }
        int queryIndex = uri.indexOf('?');
        return queryIndex >= 0 ? uri.substring(0, queryIndex) : uri;
    }

    private ResponseEntity<ErrorResponse> buildResponse(
            HttpStatus status,
            String message,
            HttpServletRequest request,
            List<String> details
    ) {
        ErrorResponse body = ErrorResponse.builder()
                .timestamp(Instant.now())
                .status(status.value())
                .error(status.getReasonPhrase())
                .message(message)
                .path(safePath(request))
                .details(details)
                .build();
        return ResponseEntity.status(status).body(body);
    }
}
