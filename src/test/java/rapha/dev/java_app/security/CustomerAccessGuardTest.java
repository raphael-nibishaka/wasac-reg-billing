package rapha.dev.java_app.security;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import rapha.dev.java_app.domain.repository.CustomerRepository;
import rapha.dev.java_app.domain.repository.UserRepository;
import rapha.dev.java_app.support.TestFixtures;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerAccessGuardTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerAccessGuard customerAccessGuard;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void verifyCustomerOwnership_adminBypassesCheck() {
        authenticateWithRole("ADMIN");

        assertThatCode(() -> customerAccessGuard.verifyCustomerOwnership(10L))
                .doesNotThrowAnyException();
    }

    @Test
    void verifyCustomerOwnership_customerOwnRecord() {
        authenticateAsCustomer();
        when(userRepository.findByEmail(TestFixtures.customerUser().getEmail()))
                .thenReturn(Optional.of(TestFixtures.customerUser()));
        when(customerRepository.findByUserId(2L)).thenReturn(Optional.of(TestFixtures.activeCustomer()));

        assertThatCode(() -> customerAccessGuard.verifyCustomerOwnership(10L))
                .doesNotThrowAnyException();
    }

    @Test
    void verifyCustomerOwnership_customerOtherRecordDenied() {
        authenticateAsCustomer();
        when(userRepository.findByEmail(TestFixtures.customerUser().getEmail()))
                .thenReturn(Optional.of(TestFixtures.customerUser()));
        when(customerRepository.findByUserId(2L)).thenReturn(Optional.of(TestFixtures.activeCustomer()));

        assertThatThrownBy(() -> customerAccessGuard.verifyCustomerOwnership(99L))
                .isInstanceOf(AuthorizationDeniedException.class);
    }

    private void authenticateWithRole(String role) {
        UserDetails principal = org.springframework.security.core.userdetails.User
                .withUsername("admin@test.wasac.rw").password("pwd").roles(role).build();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities())
        );
    }

    private void authenticateAsCustomer() {
        UserDetails principal = org.springframework.security.core.userdetails.User
                .withUsername(TestFixtures.customerUser().getEmail())
                .password("pwd").roles("CUSTOMER").build();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities())
        );
    }
}
