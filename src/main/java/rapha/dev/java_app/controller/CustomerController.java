package rapha.dev.java_app.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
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
import rapha.dev.java_app.domain.enums.CustomerStatus;
import rapha.dev.java_app.dto.request.CustomerOnboardRequest;
import rapha.dev.java_app.dto.request.CustomerRequest;
import rapha.dev.java_app.dto.response.CustomerResponse;
import rapha.dev.java_app.service.CustomerService;
import rapha.dev.java_app.validation.ValidationPatterns;

import java.util.List;

// Billing customer records (national ID, address). Separate from User accounts — see /onboard for self-service.
@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Customer Management")
@PreAuthorize("isAuthenticated()")
@Validated
public class CustomerController {

    private final CustomerService customerService;

    // Admin walk-in: creates Customer without login (userId optional). Customers cannot use /api/users.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
    @Operation(summary = "Create customer (admin)")
    public CustomerResponse createCustomer(@Valid @RequestBody CustomerRequest request) {
        return customerService.createCustomer(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
    @Operation(summary = "Update customer")
    public CustomerResponse updateCustomer(@PathVariable Long id, @Valid @RequestBody CustomerRequest request) {
        return customerService.updateCustomer(id, request);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCE', 'OPERATOR')")
    @Operation(summary = "List all customers")
    public List<CustomerResponse> getAllCustomers() {
        return customerService.getAllCustomers();
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Get my customer profile")
    public CustomerResponse getCurrentCustomer() {
        return customerService.getCurrentCustomer();
    }

    // Step 3 of self-signup — links Customer profile to the authenticated user (national ID + address).
    @PostMapping("/onboard")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Onboard customer profile")
    public CustomerResponse onboardCustomer(@Valid @RequestBody CustomerOnboardRequest request) {
        return customerService.onboardCustomer(request);
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCE', 'OPERATOR')")
    @Operation(summary = "Search customer by national ID")
    public CustomerResponse searchByNationalId(
            @RequestParam
            @Size(min = 16, max = 16)
            @Pattern(regexp = ValidationPatterns.NATIONAL_ID, message = "National ID must be exactly 16 digits")
            String nationalId
    ) {
        return customerService.findByNationalId(nationalId);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
    @Operation(summary = "Update customer status")
    public CustomerResponse updateCustomerStatus(@PathVariable Long id, @RequestParam CustomerStatus status) {
        return customerService.updateCustomerStatus(id, status);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCE', 'OPERATOR', 'CUSTOMER')")
    @Operation(summary = "Get customer by ID")
    public CustomerResponse getCustomerById(@PathVariable Long id) {
        return customerService.getCustomerById(id);
    }

    @GetMapping("/profile/{userId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Get customer profile by user ID")
    public CustomerResponse getCustomerProfile(@PathVariable Long userId) {
        return customerService.getCustomerByUserId(userId);
    }
}
