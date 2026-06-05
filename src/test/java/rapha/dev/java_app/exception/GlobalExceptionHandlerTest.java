package rapha.dev.java_app.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest {

    @Mock
    private HttpServletRequest request;

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
        lenient().when(request.getMethod()).thenReturn("GET");
        when(request.getRequestURI()).thenReturn("/api/test?token=secret");
    }

    @Test
    void handleNotFound_returnsGenericMessage() {
        ResponseEntity<ErrorResponse> response = handler.handleNotFound(
                new ResourceNotFoundException("Customer not found: 99"), request
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody().message()).isEqualTo(SafeErrorMessages.NOT_FOUND);
        assertThat(response.getBody().message()).doesNotContain("99");
        assertThat(response.getBody().path()).isEqualTo("/api/test");
    }

    @Test
    void handleBusinessRule_returnsSafeMessage() {
        ResponseEntity<ErrorResponse> response = handler.handleBusinessRule(
                new BusinessRuleException("Bill already exists for this reading"), request
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().message()).isEqualTo("Bill already exists for this reading");
    }

    @Test
    void handleBusinessRule_suppressesSqlLeakage() {
        ResponseEntity<ErrorResponse> response = handler.handleBusinessRule(
                new BusinessRuleException("duplicate key value violates unique constraint"), request
        );

        assertThat(response.getBody().message()).isEqualTo(SafeErrorMessages.BAD_REQUEST);
    }

    @Test
    void handleBadCredentials_returnsGenericMessage() {
        ResponseEntity<ErrorResponse> response = handler.handleAuthenticationFailure(
                new BadCredentialsException("Current password is incorrect"), request
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(response.getBody().message()).isEqualTo(SafeErrorMessages.INVALID_CREDENTIALS);
    }

    @Test
    void handleUsernameNotFound_returnsGenericMessage() {
        ResponseEntity<ErrorResponse> response = handler.handleAuthenticationFailure(
                new UsernameNotFoundException("User not found: admin@test.wasac.rw"), request
        );

        assertThat(response.getBody().message()).isEqualTo(SafeErrorMessages.INVALID_CREDENTIALS);
        assertThat(response.getBody().message()).doesNotContain("admin@test.wasac.rw");
    }

    @Test
    void handleAccessDenied_returnsGenericMessage() {
        ResponseEntity<ErrorResponse> response = handler.handleAccessDenied(
                new AccessDeniedException("denied"), request
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(response.getBody().message()).isEqualTo(SafeErrorMessages.ACCESS_DENIED);
    }

    @Test
    void handleDataAccess_hidesDatabaseDetails() {
        ResponseEntity<ErrorResponse> response = handler.handleDataAccess(
                new DataIntegrityViolationException("ERROR: duplicate key value violates unique constraint"),
                request
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().message()).isEqualTo(SafeErrorMessages.DATA_INTEGRITY);
        assertThat(response.getBody().message()).doesNotContain("duplicate key");
    }

    @Test
    void handleGeneral_hidesInternalDetails() {
        ResponseEntity<ErrorResponse> response = handler.handleGeneral(
                new RuntimeException("Connection refused: localhost:5432"), request
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody().message()).isEqualTo(SafeErrorMessages.INTERNAL_ERROR);
        assertThat(response.getBody().message()).doesNotContain("localhost");
    }

    @Test
    void handleUnreadableBody_returnsGenericMessage() {
        ResponseEntity<ErrorResponse> response = handler.handleUnreadableBody(
                new HttpMessageNotReadableException("Malformed JSON", null, null), request
        );

        assertThat(response.getBody().message()).isEqualTo(SafeErrorMessages.MALFORMED_REQUEST);
    }
}
