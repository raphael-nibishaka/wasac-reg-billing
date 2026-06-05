package rapha.dev.java_app.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import rapha.dev.java_app.domain.entity.Customer;
import rapha.dev.java_app.domain.entity.Meter;
import rapha.dev.java_app.domain.enums.MeterStatus;
import rapha.dev.java_app.domain.repository.CustomerRepository;
import rapha.dev.java_app.domain.repository.MeterRepository;
import rapha.dev.java_app.dto.request.MeterRequest;
import rapha.dev.java_app.dto.response.MeterResponse;
import rapha.dev.java_app.exception.DuplicateResourceException;
import rapha.dev.java_app.exception.ResourceNotFoundException;
import rapha.dev.java_app.security.CustomerAccessGuard;
import rapha.dev.java_app.support.TestFixtures;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MeterServiceTest {

    @Mock
    private MeterRepository meterRepository;
    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private CustomerAccessGuard customerAccessGuard;

    @InjectMocks
    private MeterService meterService;

    private Customer customer;
    private Meter meter;

    @BeforeEach
    void setUp() {
        customer = TestFixtures.activeCustomer();
        meter = TestFixtures.activeMeter(customer);
    }

    @Test
    void createMeter_success() {
        MeterRequest request = new MeterRequest("WM-NEW", meter.getMeterType(),
                LocalDate.now(), MeterStatus.ACTIVE, customer.getId());
        when(meterRepository.existsByMeterNumber("WM-NEW")).thenReturn(false);
        when(customerRepository.findById(customer.getId())).thenReturn(Optional.of(customer));
        when(meterRepository.save(any(Meter.class))).thenAnswer(invocation -> {
            Meter saved = invocation.getArgument(0);
            saved.setId(21L);
            return saved;
        });

        MeterResponse response = meterService.createMeter(request);

        assertThat(response.meterNumber()).isEqualTo("WM-NEW");
    }

    @Test
    void createMeter_duplicateNumber() {
        MeterRequest request = new MeterRequest(meter.getMeterNumber(), meter.getMeterType(),
                LocalDate.now(), MeterStatus.ACTIVE, customer.getId());
        when(meterRepository.existsByMeterNumber(meter.getMeterNumber())).thenReturn(true);

        assertThatThrownBy(() -> meterService.createMeter(request))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void getMeterById_verifiesCustomerOwnership() {
        when(meterRepository.findById(20L)).thenReturn(Optional.of(meter));
        doNothing().when(customerAccessGuard).verifyCustomerOwnership(10L);

        meterService.getMeterById(20L);

        verify(customerAccessGuard).verifyCustomerOwnership(10L);
    }

    @Test
    void getMeterByNumber_notFound() {
        when(meterRepository.findByMeterNumber("UNKNOWN")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> meterService.getMeterByNumber("UNKNOWN"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateMeterStatus() {
        when(meterRepository.findById(20L)).thenReturn(Optional.of(meter));
        when(meterRepository.save(meter)).thenReturn(meter);

        MeterResponse response = meterService.updateMeterStatus(20L, MeterStatus.INACTIVE);

        assertThat(response.status()).isEqualTo(MeterStatus.INACTIVE);
    }

    @Test
    void getMetersByCustomer() {
        doNothing().when(customerAccessGuard).verifyCustomerOwnership(10L);
        when(meterRepository.findByCustomerId(10L)).thenReturn(List.of(meter));

        assertThat(meterService.getMetersByCustomer(10L)).hasSize(1);
    }
}
