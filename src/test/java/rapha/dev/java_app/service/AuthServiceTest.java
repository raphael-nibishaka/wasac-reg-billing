package rapha.dev.java_app.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import rapha.dev.java_app.domain.entity.Role;
import rapha.dev.java_app.domain.entity.User;
import rapha.dev.java_app.domain.enums.OtpPurpose;
import rapha.dev.java_app.domain.enums.RoleName;
import rapha.dev.java_app.domain.repository.RefreshTokenRepository;
import rapha.dev.java_app.domain.repository.RoleRepository;
import rapha.dev.java_app.domain.repository.UserRepository;
import rapha.dev.java_app.dto.request.RegisterRequest;
import rapha.dev.java_app.dto.response.AuthResponse;
import rapha.dev.java_app.dto.response.RegisterResponse;
import rapha.dev.java_app.dto.response.UserResponse;
import rapha.dev.java_app.exception.DuplicateResourceException;
import rapha.dev.java_app.security.CustomUserDetailsService;
import rapha.dev.java_app.security.JwtService;
import rapha.dev.java_app.support.TestFixtures;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private RefreshTokenRepository refreshTokenRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private CustomUserDetailsService userDetailsService;
    @Mock
    private OtpService otpService;
    @Mock
    private EmailService emailService;

    @InjectMocks
    private AuthService authService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void register_success() {
        RegisterRequest request = new RegisterRequest(
                "Jane", "Customer", "new@test.wasac.rw", "+250780000010", "Password@123"
        );
        Role customerRole = TestFixtures.customerRole();
        when(userRepository.existsByEmail(request.email())).thenReturn(false);
        when(userRepository.existsByPhoneNumber(request.phoneNumber())).thenReturn(false);
        when(roleRepository.findByName(RoleName.ROLE_CUSTOMER)).thenReturn(Optional.of(customerRole));
        when(passwordEncoder.encode(request.password())).thenReturn("encoded");
        when(userRepository.save(any(rapha.dev.java_app.domain.entity.User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        RegisterResponse response = authService.register(request);

        assertThat(response.email()).isEqualTo("new@test.wasac.rw");
        verify(otpService).issueOtp(any(rapha.dev.java_app.domain.entity.User.class), any());
    }

    @Test
    void register_duplicateEmail() {
        RegisterRequest request = new RegisterRequest(
                "Jane", "Customer", "new@test.wasac.rw", "+250780000010", "Password@123"
        );
        when(userRepository.existsByEmail(request.email())).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void login_unverifiedEmail_returnsPendingVerification() {
        User user = TestFixtures.customerUser();
        user.setEmailVerified(false);
        when(authenticationManager.authenticate(any())).thenReturn(null);
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));

        AuthResponse response = authService.login(
                new rapha.dev.java_app.dto.request.LoginRequest(user.getEmail(), "Password@123")
        );

        assertThat(response.requiresEmailVerification()).isTrue();
        verify(otpService).issueOtp(user, OtpPurpose.EMAIL_VERIFICATION);
    }

    @Test
    void getCurrentUser_success() {
        User user = TestFixtures.adminUser();
        authenticateAs(user.getEmail());
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));

        UserResponse response = authService.getCurrentUser();

        assertThat(response.email()).isEqualTo(user.getEmail());
        assertThat(response.roles()).contains("ROLE_ADMIN");
    }

    private void authenticateAs(String email) {
        var principal = org.springframework.security.core.userdetails.User
                .withUsername(email).password("pwd").roles("ADMIN").build();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities())
        );
    }
}
