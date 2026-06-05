package rapha.dev.java_app.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import rapha.dev.java_app.domain.enums.CustomerStatus;
import rapha.dev.java_app.dto.request.CustomerOnboardRequest;
import rapha.dev.java_app.dto.response.CustomerResponse;
import rapha.dev.java_app.service.CustomerService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerControllerTest {

    @Mock
    private CustomerService customerService;

    @InjectMocks
    private CustomerController customerController;

    @Test
    void getCurrentCustomer() {
        when(customerService.getCurrentCustomer()).thenReturn(sampleCustomer());

        assertThat(customerController.getCurrentCustomer().fullName()).isEqualTo("Jane Customer");
    }

    @Test
    void onboardCustomer() {
        CustomerOnboardRequest request = new CustomerOnboardRequest(
                "Jane Customer", "1199887766554433", "Kigali"
        );
        when(customerService.onboardCustomer(any())).thenReturn(sampleCustomer());

        CustomerResponse response = customerController.onboardCustomer(request);

        assertThat(response.nationalId()).isEqualTo("1199887766554433");
        verify(customerService).onboardCustomer(request);
    }

    @Test
    void searchByNationalId() {
        when(customerService.findByNationalId("1199887766554433")).thenReturn(sampleCustomer());

        assertThat(customerController.searchByNationalId("1199887766554433").id()).isEqualTo(10L);
    }

    private CustomerResponse sampleCustomer() {
        return new CustomerResponse(
                10L, "Jane Customer", "1199887766554433",
                "customer@test.wasac.rw", "+250780000002",
                "Kigali", CustomerStatus.ACTIVE, 2L
        );
    }
}
