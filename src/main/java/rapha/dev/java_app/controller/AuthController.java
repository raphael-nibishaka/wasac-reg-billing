package rapha.dev.java_app.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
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
import rapha.dev.java_app.service.AuthService;

// Public auth routes (no JWT) plus /me and /change-password for logged-in users.
// Customer signup: register → verify-account → login. Staff: admin creates user → complete-first-login.
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Public and authenticated auth endpoints")
public class AuthController {

    private final AuthService authService;

    // Step 1 of customer self-signup — creates User with ROLE_CUSTOMER and emails a 6-digit OTP.
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Customer self-registration", description = "Creates ROLE_CUSTOMER and sends email verification OTP")
    public RegisterResponse register(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @Content(examples = @ExampleObject(name = "Customer registration", value = """
                            {
                              "firstName": "Jean",
                              "lastName": "Uwimana",
                              "email": "jean.uwimana@email.com",
                              "phoneNumber": "+250788123456",
                              "password": "SecurePass1"
                            }
                            """))
            )
            @Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    // Returns JWT when ready; otherwise flags requiresEmailVerification or requiresPasswordChange.
    @PostMapping("/login")
    @Operation(summary = "User login", description = "Unverified customers receive an OTP. Admin-created users must change password on first login.")
    public AuthResponse login(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @Content(examples = @ExampleObject(value = """
                            {"email": "raphaelnibishaka@gmail.com", "password": "Admin@12345"}
                            """))
            )
            @Valid @RequestBody LoginRequest request
    ) {
        return authService.login(request);
    }

    // Step 2 of customer signup — confirms email OTP, then issues tokens.
    @PostMapping("/verify-account")
    @Operation(summary = "Verify email with OTP", description = "Activates account on first login using email, password, and OTP")
    public AuthResponse verifyAccount(@Valid @RequestBody VerifyAccountRequest request) {
        return authService.verifyAccount(request);
    }

    @PostMapping("/resend-verification-otp")
    @Operation(summary = "Resend email verification OTP")
    public MessageResponse resendVerificationOtp(@Valid @RequestBody ForgotPasswordRequest request) {
        return authService.resendVerificationOtp(request);
    }

    // Staff only — admin-created users have mustChangePassword=true until they set a new password.
    @PostMapping("/complete-first-login")
    @Operation(summary = "Complete first login", description = "Admin-created users must set a new password before receiving tokens")
    public AuthResponse completeFirstLogin(@Valid @RequestBody CompleteFirstLoginRequest request) {
        return authService.completeFirstLogin(request);
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token")
    public AuthResponse refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return authService.refreshToken(request);
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout")
    public MessageResponse logout(@Valid @RequestBody LogoutRequest request) {
        return authService.logout(request);
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Request password reset OTP")
    public MessageResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        return authService.forgotPassword(request);
    }

    @PostMapping("/resend-otp")
    @Operation(summary = "Resend password reset OTP")
    public MessageResponse resendOtp(@Valid @RequestBody ForgotPasswordRequest request) {
        return authService.resendOtp(request);
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Reset password with OTP")
    public MessageResponse resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        return authService.resetPassword(request);
    }

    @GetMapping("/me")
    @SecurityRequirement(name = "Bearer Authentication")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get current authenticated user profile")
    public UserResponse getCurrentUser() {
        return authService.getCurrentUser();
    }

    @PostMapping("/change-password")
    @SecurityRequirement(name = "Bearer Authentication")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Change password")
    public MessageResponse changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        return authService.changePassword(request);
    }
}
