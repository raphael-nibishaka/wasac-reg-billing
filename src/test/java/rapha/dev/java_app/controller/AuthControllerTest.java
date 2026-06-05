package rapha.dev.java_app.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import rapha.dev.java_app.dto.request.LoginRequest;
import rapha.dev.java_app.dto.request.RegisterRequest;
import rapha.dev.java_app.dto.response.AuthResponse;
import rapha.dev.java_app.dto.response.RegisterResponse;
import rapha.dev.java_app.dto.response.UserResponse;
import rapha.dev.java_app.service.AuthService;
import rapha.dev.java_app.support.TestFixtures;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    @Test
    void register_delegatesToService() {
        RegisterRequest request = new RegisterRequest(
                "Jane", "Customer", "new@test.wasac.rw", "+250780000010", "Password@123"
        );
        when(authService.register(any())).thenReturn(
                new RegisterResponse("new@test.wasac.rw", "Registration successful")
        );

        RegisterResponse response = authController.register(request);

        assertThat(response.email()).isEqualTo("new@test.wasac.rw");
        verify(authService).register(request);
    }

    @Test
    void login_delegatesToService() {
        LoginRequest request = new LoginRequest("admin@test.wasac.rw", "Password@123");
        when(authService.login(any())).thenReturn(
                new AuthResponse("token", "refresh", "Bearer", 3600L,
                        1L, "admin@test.wasac.rw", "Admin", "User",
                        List.of("ROLE_ADMIN"), false, false, null)
        );

        AuthResponse response = authController.login(request);

        assertThat(response.accessToken()).isEqualTo("token");
    }

    @Test
    void getCurrentUser_delegatesToService() {
        when(authService.getCurrentUser()).thenReturn(
                new UserResponse(1L, "Admin", "User", "admin@test.wasac.rw",
                        "+250780000001", TestFixtures.adminUser().getStatus(),
                        List.of("ROLE_ADMIN"), null)
        );

        UserResponse response = authController.getCurrentUser();

        assertThat(response.email()).isEqualTo("admin@test.wasac.rw");
    }
}
