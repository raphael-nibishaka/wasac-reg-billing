package rapha.dev.java_app.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rapha.dev.java_app.domain.entity.Customer;
import rapha.dev.java_app.domain.entity.User;
import rapha.dev.java_app.domain.enums.CustomerStatus;
import rapha.dev.java_app.domain.repository.CustomerRepository;
import rapha.dev.java_app.domain.repository.UserRepository;
import rapha.dev.java_app.dto.request.CustomerOnboardRequest;
import rapha.dev.java_app.dto.request.CustomerRequest;
import rapha.dev.java_app.dto.response.CustomerResponse;
import rapha.dev.java_app.exception.BusinessRuleException;
import rapha.dev.java_app.exception.DuplicateResourceException;
import rapha.dev.java_app.exception.ResourceNotFoundException;
import rapha.dev.java_app.security.CustomerAccessGuard;
import rapha.dev.java_app.security.SecurityUtils;
import rapha.dev.java_app.util.EntityMapper;

import java.util.List;

// Customer billing profiles. User (login) and Customer (billing) are separate entities linked by user_id.
@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final CustomerAccessGuard customerAccessGuard;

    @Transactional
    public CustomerResponse createCustomer(CustomerRequest request) {
        assertUniqueCustomerFields(request, null);

        Customer customer = Customer.builder()
                .fullName(request.fullName())
                .nationalId(request.nationalId())
                .email(request.email())
                .phoneNumber(request.phoneNumber())
                .address(request.address())
                .status(request.status() != null ? request.status() : CustomerStatus.ACTIVE)
                .user(resolveLinkedUser(request.userId()))
                .build();

        return EntityMapper.toCustomerResponse(customerRepository.save(customer));
    }

    @Transactional
    public CustomerResponse updateCustomer(Long id, CustomerRequest request) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + id));

        assertUniqueCustomerFields(request, id);

        customer.setFullName(request.fullName());
        customer.setNationalId(request.nationalId());
        customer.setEmail(request.email());
        customer.setPhoneNumber(request.phoneNumber());
        customer.setAddress(request.address());
        if (request.status() != null) {
            customer.setStatus(request.status());
        }
        customer.setUser(resolveLinkedUser(request.userId()));

        return EntityMapper.toCustomerResponse(customerRepository.save(customer));
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long id) {
        customerAccessGuard.verifyCustomerOwnership(id);
        return customerRepository.findById(id)
                .map(EntityMapper::toCustomerResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + id));
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomerByUserId(Long userId) {
        customerAccessGuard.verifyAuthenticatedUserId(userId);
        return customerRepository.findByUserId(userId)
                .map(EntityMapper::toCustomerResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found for user: " + userId));
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> getAllCustomers() {
        return customerRepository.findAll().stream()
                .map(EntityMapper::toCustomerResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCurrentCustomer() {
        User user = userRepository.findByEmail(SecurityUtils.getCurrentUserEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return customerRepository.findByUserId(user.getId())
                .map(EntityMapper::toCustomerResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found. Complete onboarding first."));
    }

    // Self-service: copies email/phone from User; fullName could be derived from first+last in future.
    @Transactional
    public CustomerResponse onboardCustomer(CustomerOnboardRequest request) {
        User user = userRepository.findByEmail(SecurityUtils.getCurrentUserEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (customerRepository.findByUserId(user.getId()).isPresent()) {
            throw new BusinessRuleException("Customer profile already exists");
        }

        if (customerRepository.existsByNationalId(request.nationalId())) {
            throw new DuplicateResourceException("National ID already registered");
        }
        if (customerRepository.existsByEmail(user.getEmail())) {
            throw new DuplicateResourceException("Customer email already registered");
        }
        if (customerRepository.existsByPhoneNumber(user.getPhoneNumber())) {
            throw new DuplicateResourceException("Customer phone number already registered");
        }

        Customer customer = Customer.builder()
                .fullName(request.fullName())
                .nationalId(request.nationalId())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .address(request.address())
                .status(CustomerStatus.ACTIVE)
                .user(user)
                .build();

        return EntityMapper.toCustomerResponse(customerRepository.save(customer));
    }

    @Transactional
    public CustomerResponse updateCustomerStatus(Long id, CustomerStatus status) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + id));
        customer.setStatus(status);
        return EntityMapper.toCustomerResponse(customerRepository.save(customer));
    }

    @Transactional(readOnly = true)
    public CustomerResponse findByNationalId(String nationalId) {
        return customerRepository.findByNationalId(nationalId)
                .map(EntityMapper::toCustomerResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found for national ID: " + nationalId));
    }

    private void assertUniqueCustomerFields(CustomerRequest request, Long excludeId) {
        if (excludeId == null) {
            if (customerRepository.existsByNationalId(request.nationalId())) {
                throw new DuplicateResourceException("National ID already registered");
            }
            if (customerRepository.existsByEmail(request.email())) {
                throw new DuplicateResourceException("Customer email already registered");
            }
            if (customerRepository.existsByPhoneNumber(request.phoneNumber())) {
                throw new DuplicateResourceException("Customer phone number already registered");
            }
            return;
        }

        if (customerRepository.existsByNationalIdAndIdNot(request.nationalId(), excludeId)) {
            throw new DuplicateResourceException("National ID already registered");
        }
        if (customerRepository.existsByEmailIgnoreCaseAndIdNot(request.email(), excludeId)) {
            throw new DuplicateResourceException("Customer email already registered");
        }
        if (customerRepository.existsByPhoneNumberAndIdNot(request.phoneNumber(), excludeId)) {
            throw new DuplicateResourceException("Customer phone number already registered");
        }
    }

    private User resolveLinkedUser(Long userId) {
        if (userId == null) {
            return null;
        }
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Linked user not found: " + userId));
    }
}
