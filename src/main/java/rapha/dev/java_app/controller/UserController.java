package rapha.dev.java_app.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import rapha.dev.java_app.domain.enums.UserStatus;
import rapha.dev.java_app.dto.request.AdminCreateUserRequest;
import rapha.dev.java_app.dto.response.UserResponse;
import rapha.dev.java_app.service.UserService;

import java.util.List;

// Staff account management only. ROLE_CUSTOMER is rejected — customers use POST /api/auth/register.
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "User Management", description = "Admin user management endpoints")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    private final UserService userService;

    // Creates OPERATOR/FINANCE/ADMIN user; emails temporary password if none supplied.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create staff user")
    public UserResponse createUser(@Valid @RequestBody AdminCreateUserRequest request) {
        return userService.createUser(request);
    }

    @GetMapping
    @Operation(summary = "List all users")
    public List<UserResponse> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user by ID")
    public UserResponse getUserById(@PathVariable Long id) {
        return userService.getUserById(id);
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Update user status")
    public UserResponse updateUserStatus(@PathVariable Long id, @RequestParam UserStatus status) {
        return userService.updateUserStatus(id, status);
    }
}
