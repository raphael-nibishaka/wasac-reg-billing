package rapha.dev.java_app.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rapha.dev.java_app.domain.entity.Role;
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
import rapha.dev.java_app.util.EntityMapper;
import rapha.dev.java_app.util.PasswordGenerator;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    // Staff provisioning only — customers must self-register via AuthService.register().
    @Transactional
    public UserResponse createUser(AdminCreateUserRequest request) {
        if (request.role() == RoleName.ROLE_CUSTOMER) {
            throw new BusinessRuleException("Customers must register via /api/auth/register");
        }

        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Email already registered");
        }
        if (userRepository.existsByPhoneNumber(request.phoneNumber())) {
            throw new DuplicateResourceException("Phone number already registered");
        }

        Role role = roleRepository.findByName(request.role())
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + request.role()));

        String initialPassword = request.password() != null && !request.password().isBlank()
                ? request.password()
                : PasswordGenerator.generateTemporaryPassword();

        User user = User.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .phoneNumber(request.phoneNumber())
                .passwordHash(passwordEncoder.encode(initialPassword))
                .status(request.status() != null ? request.status() : UserStatus.ACTIVE)
                .emailVerified(true)
                .mustChangePassword(true)
                .roles(Set.of(role))
                .build();

        User saved = userRepository.save(user);
        emailService.sendAdminCredentials(saved.getEmail(), initialPassword, role.getName().name());

        return EntityMapper.toUserResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(EntityMapper::toUserResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        return userRepository.findById(id)
                .map(EntityMapper::toUserResponse)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    }

    @Transactional
    public UserResponse updateUserStatus(Long id, UserStatus status) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
        user.setStatus(status);
        return EntityMapper.toUserResponse(userRepository.save(user));
    }
}
