package rapha.dev.java_app.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import rapha.dev.java_app.dto.response.UserResponse;
import rapha.dev.java_app.service.UserService;
import rapha.dev.java_app.support.TestFixtures;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    @Test
    void getAllUsers() {
        when(userService.getAllUsers()).thenReturn(List.of(
                new UserResponse(1L, "Admin", "User", "admin@test.wasac.rw", "+250780000001",
                        TestFixtures.adminUser().getStatus(), List.of("ROLE_ADMIN"), null)
        ));

        assertThat(userController.getAllUsers().getFirst().email()).isEqualTo("admin@test.wasac.rw");
    }
}
