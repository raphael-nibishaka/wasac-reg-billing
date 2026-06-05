package rapha.dev.java_app.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import rapha.dev.java_app.domain.entity.Customer;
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
import rapha.dev.java_app.support.TestFixtures;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private CustomerAccessGuard customerAccessGuard;

    @InjectMocks
    private CustomerService customerService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void createCustomer_success() {
        CustomerRequest request = new CustomerRequest(
                "Jane Customer", "1199887766554433", "jane@test.wasac.rw",
                "+250780000099", "Kigali", CustomerStatus.ACTIVE, null
        );
        when(customerRepository.existsByNationalId(request.nationalId())).thenReturn(false);
        when(customerRepository.existsByEmail(request.email())).thenReturn(false);
        when(customerRepository.existsByPhoneNumber(request.phoneNumber())).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> {
            Customer saved = invocation.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        CustomerResponse response = customerService.createCustomer(request);

        assertThat(response.fullName()).isEqualTo("Jane Customer");
        assertThat(response.status()).isEqualTo(CustomerStatus.ACTIVE);
    }

    @Test
    void createCustomer_duplicateNationalId() {
        CustomerRequest request = new CustomerRequest(
                "Jane", "1199887766554433", "jane@test.wasac.rw",
                "+250780000099", "Kigali", CustomerStatus.ACTIVE, null
        );
        when(customerRepository.existsByNationalId(request.nationalId())).thenReturn(true);

        assertThatThrownBy(() -> customerService.createCustomer(request))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void onboardCustomer_success() {
        authenticateAs(TestFixtures.customerUser().getEmail());
        when(userRepository.findByEmail(TestFixtures.customerUser().getEmail()))
                .thenReturn(Optional.of(TestFixtures.customerUser()));
        when(customerRepository.findByUserId(2L)).thenReturn(Optional.empty());
        when(customerRepository.existsByNationalId("1199887766554433")).thenReturn(false);
        when(customerRepository.existsByEmail(TestFixtures.customerUser().getEmail())).thenReturn(false);
        when(customerRepository.existsByPhoneNumber(TestFixtures.customerUser().getPhoneNumber())).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> {
            Customer saved = invocation.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        CustomerResponse response = customerService.onboardCustomer(
                new CustomerOnboardRequest("Jane Customer", "1199887766554433", "Kigali")
        );

        assertThat(response.nationalId()).isEqualTo("1199887766554433");
    }

    @Test
    void onboardCustomer_alreadyExists() {
        authenticateAs(TestFixtures.customerUser().getEmail());
        when(userRepository.findByEmail(TestFixtures.customerUser().getEmail()))
                .thenReturn(Optional.of(TestFixtures.customerUser()));
        when(customerRepository.findByUserId(2L)).thenReturn(Optional.of(TestFixtures.activeCustomer()));

        assertThatThrownBy(() -> customerService.onboardCustomer(
                new CustomerOnboardRequest("Jane", "1199887766554433", "Kigali")))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    void getCurrentCustomer_success() {
        authenticateAs(TestFixtures.customerUser().getEmail());
        when(userRepository.findByEmail(TestFixtures.customerUser().getEmail()))
                .thenReturn(Optional.of(TestFixtures.customerUser()));
        when(customerRepository.findByUserId(2L)).thenReturn(Optional.of(TestFixtures.activeCustomer()));

        CustomerResponse response = customerService.getCurrentCustomer();

        assertThat(response.id()).isEqualTo(10L);
    }

    @Test
    void getCustomerById_verifiesOwnership() {
        doNothing().when(customerAccessGuard).verifyCustomerOwnership(10L);
        when(customerRepository.findById(10L)).thenReturn(Optional.of(TestFixtures.activeCustomer()));

        customerService.getCustomerById(10L);

        verify(customerAccessGuard).verifyCustomerOwnership(10L);
    }

    @Test
    void findByNationalId_notFound() {
        when(customerRepository.findByNationalId("UNKNOWN")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.findByNationalId("UNKNOWN"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateCustomerStatus() {
        Customer customer = TestFixtures.activeCustomer();
        when(customerRepository.findById(10L)).thenReturn(Optional.of(customer));
        when(customerRepository.save(customer)).thenReturn(customer);

        CustomerResponse response = customerService.updateCustomerStatus(10L, CustomerStatus.INACTIVE);

        assertThat(response.status()).isEqualTo(CustomerStatus.INACTIVE);
    }

    @Test
    void getAllCustomers() {
        when(customerRepository.findAll()).thenReturn(List.of(TestFixtures.activeCustomer()));

        assertThat(customerService.getAllCustomers()).hasSize(1);
    }

    private void authenticateAs(String email) {
        UserDetails principal = org.springframework.security.core.userdetails.User
                .withUsername(email).password("pwd").roles("CUSTOMER").build();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities())
        );
    }
}
