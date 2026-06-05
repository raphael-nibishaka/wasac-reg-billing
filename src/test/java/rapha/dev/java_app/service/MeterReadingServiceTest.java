package rapha.dev.java_app.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import rapha.dev.java_app.domain.entity.Customer;
import rapha.dev.java_app.domain.entity.Meter;
import rapha.dev.java_app.domain.entity.MeterReading;
import rapha.dev.java_app.domain.enums.MeterStatus;
import rapha.dev.java_app.domain.repository.MeterReadingRepository;
import rapha.dev.java_app.domain.repository.MeterRepository;
import rapha.dev.java_app.domain.repository.UserRepository;
import rapha.dev.java_app.dto.request.MeterReadingRequest;
import rapha.dev.java_app.dto.response.MeterReadingResponse;
import rapha.dev.java_app.exception.BusinessRuleException;
import rapha.dev.java_app.exception.ResourceNotFoundException;
import rapha.dev.java_app.support.TestFixtures;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MeterReadingServiceTest {

    @Mock
    private MeterReadingRepository meterReadingRepository;
    @Mock
    private MeterRepository meterRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private MeterReadingService meterReadingService;

    private Meter meter;

    @BeforeEach
    void setUp() {
        Customer customer = TestFixtures.activeCustomer();
        meter = TestFixtures.activeMeter(customer);
        authenticateAs(TestFixtures.adminUser().getEmail());
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void captureReading_success() {
        MeterReadingRequest request = new MeterReadingRequest(20L, BigDecimal.valueOf(200), LocalDate.of(2025, 6, 1));
        when(meterRepository.findById(20L)).thenReturn(Optional.of(meter));
        when(meterReadingRepository.existsByMeterIdAndReadingMonthAndReadingYear(20L, 6, 2025)).thenReturn(false);
        when(meterReadingRepository.findTopByMeterIdOrderByReadingYearDescReadingMonthDesc(20L)).thenReturn(Optional.empty());
        when(userRepository.findByEmail(TestFixtures.adminUser().getEmail())).thenReturn(Optional.of(TestFixtures.adminUser()));
        when(meterReadingRepository.save(any(MeterReading.class))).thenAnswer(invocation -> {
            MeterReading saved = invocation.getArgument(0);
            saved.setId(30L);
            return saved;
        });

        MeterReadingResponse response = meterReadingService.captureReading(request);

        assertThat(response.currentReading()).isEqualByComparingTo("200");
        assertThat(response.previousReading()).isEqualByComparingTo("0");
    }

    @Test
    void captureReading_inactiveMeter() {
        meter.setStatus(MeterStatus.INACTIVE);
        when(meterRepository.findById(20L)).thenReturn(Optional.of(meter));

        MeterReadingRequest request = new MeterReadingRequest(20L, BigDecimal.TEN, LocalDate.now());

        assertThatThrownBy(() -> meterReadingService.captureReading(request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("active meters");
    }

    @Test
    void captureReading_duplicatePeriod() {
        when(meterRepository.findById(20L)).thenReturn(Optional.of(meter));
        when(meterReadingRepository.existsByMeterIdAndReadingMonthAndReadingYear(20L, 6, 2025)).thenReturn(true);

        MeterReadingRequest request = new MeterReadingRequest(20L, BigDecimal.valueOf(200), LocalDate.of(2025, 6, 1));

        assertThatThrownBy(() -> meterReadingService.captureReading(request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("one reading");
    }

    @Test
    void captureReading_currentNotGreaterThanPrevious() {
        MeterReading previous = TestFixtures.sampleReading(meter, TestFixtures.adminUser());
        when(meterRepository.findById(20L)).thenReturn(Optional.of(meter));
        when(meterReadingRepository.existsByMeterIdAndReadingMonthAndReadingYear(20L, 6, 2025)).thenReturn(false);
        when(meterReadingRepository.findTopByMeterIdOrderByReadingYearDescReadingMonthDesc(20L))
                .thenReturn(Optional.of(previous));

        MeterReadingRequest request = new MeterReadingRequest(20L, BigDecimal.valueOf(100), LocalDate.of(2025, 6, 1));

        assertThatThrownBy(() -> meterReadingService.captureReading(request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("greater than previous");
    }

    @Test
    void getReadingsByMeter_meterNotFound() {
        when(meterRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> meterReadingService.getReadingsByMeter(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getUnbilledReadings() {
        when(meterReadingRepository.findUnbilledReadings())
                .thenReturn(List.of(TestFixtures.sampleReading(meter, TestFixtures.adminUser())));

        assertThat(meterReadingService.getUnbilledReadings()).hasSize(1);
    }

    private void authenticateAs(String email) {
        UserDetails principal = org.springframework.security.core.userdetails.User
                .withUsername(email).password("pwd").roles("OPERATOR").build();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities())
        );
    }
}
