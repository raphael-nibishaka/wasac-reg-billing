package rapha.dev.java_app.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import rapha.dev.java_app.domain.entity.User;
import rapha.dev.java_app.domain.enums.RoleName;
import rapha.dev.java_app.domain.enums.UserStatus;
import rapha.dev.java_app.domain.repository.RoleRepository;
import rapha.dev.java_app.domain.repository.UserRepository;
import rapha.dev.java_app.dto.request.AdminCreateUserRequest;
import rapha.dev.java_app.dto.response.UserResponse;
import rapha.dev.java_app.exception.BusinessRuleException;
import rapha.dev.java_app.exception.DuplicateResourceException;
import rapha.dev.java_app.exception.ResourceNotFoundException;
import rapha.dev.java_app.support.TestFixtures;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private EmailService emailService;

    @InjectMocks
    private UserService userService;

    @Test
    void createUser_success() {
        AdminCreateUserRequest request = new AdminCreateUserRequest(
                "Finance", "Officer", "finance@test.wasac.rw", "+250780000003",
                null, RoleName.ROLE_FINANCE, UserStatus.ACTIVE
        );
        when(userRepository.existsByEmail(request.email())).thenReturn(false);
        when(userRepository.existsByPhoneNumber(request.phoneNumber())).thenReturn(false);
        when(roleRepository.findByName(RoleName.ROLE_FINANCE)).thenReturn(Optional.of(TestFixtures.financeRole()));
        when(passwordEncoder.encode(anyString())).thenReturn("encoded");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            saved.setId(5L);
            return saved;
        });

        UserResponse response = userService.createUser(request);

        assertThat(response.email()).isEqualTo("finance@test.wasac.rw");
        verify(emailService).sendAdminCredentials(anyString(), anyString(), anyString());
    }

    @Test
    void createUser_customerRoleRejected() {
        AdminCreateUserRequest request = new AdminCreateUserRequest(
                "Jane", "Customer", "customer@test.wasac.rw", "+250780000002",
                null, RoleName.ROLE_CUSTOMER, UserStatus.ACTIVE
        );

        assertThatThrownBy(() -> userService.createUser(request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("/api/auth/register");
    }

    @Test
    void createUser_duplicateEmail() {
        AdminCreateUserRequest request = new AdminCreateUserRequest(
                "Finance", "Officer", "finance@test.wasac.rw", "+250780000003",
                null, RoleName.ROLE_FINANCE, UserStatus.ACTIVE
        );
        when(userRepository.existsByEmail(request.email())).thenReturn(true);

        assertThatThrownBy(() -> userService.createUser(request))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void getUserById_notFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateUserStatus() {
        User user = TestFixtures.adminUser();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        UserResponse response = userService.updateUserStatus(1L, UserStatus.INACTIVE);

        assertThat(response.status()).isEqualTo(UserStatus.INACTIVE);
    }

    @Test
    void getAllUsers() {
        when(userRepository.findAll()).thenReturn(List.of(TestFixtures.adminUser()));

        assertThat(userService.getAllUsers()).hasSize(1);
    }
}
