package rapha.dev.java_app.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import rapha.dev.java_app.domain.entity.User;
import rapha.dev.java_app.domain.repository.CustomerRepository;
import rapha.dev.java_app.domain.repository.UserRepository;

@Component
@RequiredArgsConstructor
public class CustomerAccessGuard {

    private static final String ROLE_CUSTOMER = "ROLE_CUSTOMER";

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;

    public void verifyCustomerOwnership(Long customerId) {
        if (!isCustomerRole()) {
            return;
        }

        Long authenticatedCustomerId = resolveAuthenticatedCustomerId();
        if (!authenticatedCustomerId.equals(customerId)) {
            throw new AuthorizationDeniedException("Access denied");
        }
    }

    public void verifyAuthenticatedUserId(Long userId) {
        if (!isCustomerRole()) {
            return;
        }

        User authenticatedUser = resolveAuthenticatedUser();
        if (!authenticatedUser.getId().equals(userId)) {
            throw new AuthorizationDeniedException("Access denied");
        }
    }

    private boolean isCustomerRole() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> ROLE_CUSTOMER.equals(authority.getAuthority()));
    }

    private Long resolveAuthenticatedCustomerId() {
        return customerRepository.findByUserId(resolveAuthenticatedUser().getId())
                .orElseThrow(() -> new AuthorizationDeniedException("Access denied"))
                .getId();
    }

    private User resolveAuthenticatedUser() {
        String email = SecurityUtils.getCurrentUserEmail();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new AuthorizationDeniedException("Access denied"));
    }
}
