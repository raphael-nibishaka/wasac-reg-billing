package rapha.dev.java_app.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rapha.dev.java_app.domain.entity.RefreshToken;
import rapha.dev.java_app.domain.entity.Role;
import rapha.dev.java_app.domain.entity.User;
import rapha.dev.java_app.domain.enums.OtpPurpose;
import rapha.dev.java_app.domain.enums.RoleName;
import rapha.dev.java_app.domain.enums.UserStatus;
import rapha.dev.java_app.domain.repository.RefreshTokenRepository;
import rapha.dev.java_app.domain.repository.RoleRepository;
import rapha.dev.java_app.domain.repository.UserRepository;
import rapha.dev.java_app.dto.request.ChangePasswordRequest;
import rapha.dev.java_app.dto.request.CompleteFirstLoginRequest;
import rapha.dev.java_app.dto.request.ForgotPasswordRequest;
import rapha.dev.java_app.dto.request.LoginRequest;
import rapha.dev.java_app.dto.request.LogoutRequest;
import rapha.dev.java_app.dto.request.RefreshTokenRequest;
import rapha.dev.java_app.dto.request.RegisterRequest;
import rapha.dev.java_app.dto.request.ResetPasswordRequest;
import rapha.dev.java_app.dto.request.VerifyAccountRequest;
import rapha.dev.java_app.dto.response.AuthResponse;
import rapha.dev.java_app.dto.response.MessageResponse;
import rapha.dev.java_app.dto.response.RegisterResponse;
import rapha.dev.java_app.dto.response.UserResponse;
import rapha.dev.java_app.util.EntityMapper;
import rapha.dev.java_app.exception.BusinessRuleException;
import rapha.dev.java_app.exception.DuplicateResourceException;
import rapha.dev.java_app.exception.ResourceNotFoundException;
import rapha.dev.java_app.security.CustomUserDetailsService;
import rapha.dev.java_app.security.JwtService;
import rapha.dev.java_app.security.SecurityUtils;

import java.time.Instant;
import java.util.Set;

// Handles JWT issuance, OTP verification, and password lifecycle for all user types.
@Service
@RequiredArgsConstructor
public class AuthService {

    private static final String GENERIC_RESET_MESSAGE =
            "If an account exists for this email, a password reset code has been sent.";
    private static final String VERIFY_EMAIL_MESSAGE =
            "A verification code has been sent to your email. Enter it to activate your account.";
    private static final String CHANGE_PASSWORD_MESSAGE =
            "You must change your password before accessing the system.";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final OtpService otpService;
    private final EmailService emailService;

    // Customer self-registration only — always assigns ROLE_CUSTOMER and sends email verification OTP.
    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Email already registered");
        }
        if (userRepository.existsByPhoneNumber(request.phoneNumber())) {
            throw new DuplicateResourceException("Phone number already registered");
        }

        Role customerRole = roleRepository.findByName(RoleName.ROLE_CUSTOMER)
                .orElseThrow(() -> new IllegalStateException("ROLE_CUSTOMER not found"));

        User user = User.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .phoneNumber(request.phoneNumber())
                .passwordHash(passwordEncoder.encode(request.password()))
                .status(UserStatus.ACTIVE)
                .emailVerified(false)
                .mustChangePassword(false)
                .roles(Set.of(customerRole))
                .build();

        userRepository.save(user);
        otpService.issueOtp(user, OtpPurpose.EMAIL_VERIFICATION);

        return new RegisterResponse(
                user.getEmail(),
                "Registration successful. Check your email for a verification code, then sign in to activate your account."
        );
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found"));

        if (!Boolean.TRUE.equals(user.getEmailVerified())) {
            otpService.issueOtp(user, OtpPurpose.EMAIL_VERIFICATION);
            return AuthResponse.pendingEmailVerification(user.getEmail(), VERIFY_EMAIL_MESSAGE);
        }

        if (Boolean.TRUE.equals(user.getMustChangePassword())) {
            return AuthResponse.pendingPasswordChange(
                    user.getEmail(),
                    user.getFirstName(),
                    user.getLastName(),
                    CHANGE_PASSWORD_MESSAGE
            );
        }

        return buildAuthResponse(user);
    }

    @Transactional
    public AuthResponse verifyAccount(VerifyAccountRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new BusinessRuleException("Invalid email or verification code"));

        if (Boolean.TRUE.equals(user.getEmailVerified())) {
            throw new BusinessRuleException("Account is already verified");
        }

        otpService.validateOtp(user, request.otp(), OtpPurpose.EMAIL_VERIFICATION);

        user.setEmailVerified(true);
        userRepository.save(user);

        if (Boolean.TRUE.equals(user.getMustChangePassword())) {
            return AuthResponse.pendingPasswordChange(
                    user.getEmail(),
                    user.getFirstName(),
                    user.getLastName(),
                    CHANGE_PASSWORD_MESSAGE
            );
        }

        return buildAuthResponse(user);
    }

    @Transactional
    public MessageResponse resendVerificationOtp(ForgotPasswordRequest request) {
        userRepository.findByEmail(request.email()).ifPresent(user -> {
            if (!Boolean.TRUE.equals(user.getEmailVerified())) {
                otpService.issueOtp(user, OtpPurpose.EMAIL_VERIFICATION);
            }
        });
        return new MessageResponse(VERIFY_EMAIL_MESSAGE);
    }

    @Transactional
    public AuthResponse completeFirstLogin(CompleteFirstLoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.currentPassword())
        );

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!Boolean.TRUE.equals(user.getMustChangePassword())) {
            throw new BusinessRuleException("Password change is not required for this account");
        }

        if (passwordEncoder.matches(request.newPassword(), user.getPasswordHash())) {
            throw new BusinessRuleException("New password must be different from the temporary password");
        }

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        user.setMustChangePassword(false);
        userRepository.save(user);
        refreshTokenRepository.revokeAllByUserId(user.getId());

        return buildAuthResponse(user);
    }

    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        if (!jwtService.isRefreshTokenValid(request.refreshToken())) {
            throw new BusinessRuleException("Invalid or expired refresh token");
        }

        RefreshToken storedToken = refreshTokenRepository.findByTokenAndRevokedFalse(request.refreshToken())
                .orElseThrow(() -> new BusinessRuleException("Invalid or expired refresh token"));

        if (storedToken.getExpiresAt().isBefore(Instant.now())) {
            storedToken.setRevoked(true);
            refreshTokenRepository.save(storedToken);
            throw new BusinessRuleException("Invalid or expired refresh token");
        }

        String email = jwtService.extractUsername(request.refreshToken());
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        assertAccountReadyForSession(user);

        storedToken.setRevoked(true);
        refreshTokenRepository.save(storedToken);

        return buildAuthResponse(user);
    }

    @Transactional
    public MessageResponse logout(LogoutRequest request) {
        refreshTokenRepository.findByTokenAndRevokedFalse(request.refreshToken())
                .ifPresent(token -> {
                    token.setRevoked(true);
                    refreshTokenRepository.save(token);
                });
        return new MessageResponse("Logged out successfully");
    }

    @Transactional
    public MessageResponse forgotPassword(ForgotPasswordRequest request) {
        userRepository.findByEmail(request.email()).ifPresent(user -> {
            if (user.getStatus() == UserStatus.ACTIVE && Boolean.TRUE.equals(user.getEmailVerified())) {
                otpService.issueOtp(user, OtpPurpose.PASSWORD_RESET);
            }
        });

        return new MessageResponse(GENERIC_RESET_MESSAGE);
    }

    @Transactional
    public MessageResponse resendOtp(ForgotPasswordRequest request) {
        return forgotPassword(request);
    }

    @Transactional
    public MessageResponse resetPassword(ResetPasswordRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new BusinessRuleException("Invalid email or OTP"));

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new BusinessRuleException("User account is inactive");
        }

        otpService.validateOtp(user, request.otp(), OtpPurpose.PASSWORD_RESET);

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        user.setMustChangePassword(false);
        userRepository.save(user);

        refreshTokenRepository.revokeAllByUserId(user.getId());
        emailService.sendPasswordResetSuccess(user.getEmail(), user.getFirstName());

        return new MessageResponse("Password reset successfully. You can now sign in with your new password.");
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser() {
        String email = SecurityUtils.getCurrentUserEmail();
        if (email == null) {
            throw new BadCredentialsException("Not authenticated");
        }
        return userRepository.findByEmail(email)
                .map(EntityMapper::toUserResponse)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @Transactional
    public MessageResponse changePassword(ChangePasswordRequest request) {
        String email = SecurityUtils.getCurrentUserEmail();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new BusinessRuleException("Current password is incorrect");
        }

        if (passwordEncoder.matches(request.newPassword(), user.getPasswordHash())) {
            throw new BusinessRuleException("New password must be different from current password");
        }

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        user.setMustChangePassword(false);
        userRepository.save(user);
        refreshTokenRepository.revokeAllByUserId(user.getId());

        return new MessageResponse("Password changed successfully. Please sign in again.");
    }

    private void assertAccountReadyForSession(User user) {
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new BusinessRuleException("User account is inactive");
        }
        if (!Boolean.TRUE.equals(user.getEmailVerified())) {
            throw new BusinessRuleException("Email verification required");
        }
        if (Boolean.TRUE.equals(user.getMustChangePassword())) {
            throw new BusinessRuleException("Password change required");
        }
    }

    private AuthResponse buildAuthResponse(User user) {
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String accessToken = jwtService.generateAccessToken(userDetails);
        String refreshToken = persistRefreshToken(user, jwtService.generateRefreshToken(userDetails));

        return new AuthResponse(
                accessToken,
                refreshToken,
                "Bearer",
                jwtService.getAccessTokenExpirationMs(),
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getRoles().stream().map(role -> role.getName().name()).toList(),
                false,
                false,
                null
        );
    }

    private String persistRefreshToken(User user, String jwtRefreshToken) {
        refreshTokenRepository.revokeAllByUserId(user.getId());

        RefreshToken refreshToken = RefreshToken.builder()
                .token(jwtRefreshToken)
                .user(user)
                .expiresAt(Instant.now().plusMillis(jwtService.getRefreshExpirationMs()))
                .revoked(false)
                .build();

        refreshTokenRepository.save(refreshToken);
        return jwtRefreshToken;
    }
}
