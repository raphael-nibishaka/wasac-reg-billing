package rapha.dev.java_app.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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
import rapha.dev.java_app.util.EntityMapper;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MeterService {

    private final MeterRepository meterRepository;
    private final CustomerRepository customerRepository;
    private final CustomerAccessGuard customerAccessGuard;

    @Transactional
    public MeterResponse createMeter(MeterRequest request) {
        if (meterRepository.existsByMeterNumber(request.meterNumber())) {
            throw new DuplicateResourceException("Meter number already exists");
        }

        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + request.customerId()));

        Meter meter = Meter.builder()
                .meterNumber(request.meterNumber())
                .meterType(request.meterType())
                .installationDate(request.installationDate())
                .status(request.status() != null ? request.status() : MeterStatus.ACTIVE)
                .customer(customer)
                .build();

        return EntityMapper.toMeterResponse(meterRepository.save(meter));
    }

    @Transactional
    public MeterResponse updateMeter(Long id, MeterRequest request) {
        Meter meter = meterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Meter not found: " + id));

        if (!meter.getMeterNumber().equals(request.meterNumber())
                && meterRepository.existsByMeterNumber(request.meterNumber())) {
            throw new DuplicateResourceException("Meter number already exists");
        }

        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + request.customerId()));

        meter.setMeterNumber(request.meterNumber());
        meter.setMeterType(request.meterType());
        meter.setInstallationDate(request.installationDate());
        if (request.status() != null) {
            meter.setStatus(request.status());
        }
        meter.setCustomer(customer);

        return EntityMapper.toMeterResponse(meterRepository.save(meter));
    }

    @Transactional(readOnly = true)
    public MeterResponse getMeterById(Long id) {
        Meter meter = meterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Meter not found: " + id));
        customerAccessGuard.verifyCustomerOwnership(meter.getCustomer().getId());
        return EntityMapper.toMeterResponse(meter);
    }

    @Transactional(readOnly = true)
    public MeterResponse getMeterByNumber(String meterNumber) {
        Meter meter = meterRepository.findByMeterNumber(meterNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Meter not found: " + meterNumber));
        customerAccessGuard.verifyCustomerOwnership(meter.getCustomer().getId());
        return EntityMapper.toMeterResponse(meter);
    }

    @Transactional(readOnly = true)
    public List<MeterResponse> getMetersByCustomer(Long customerId) {
        customerAccessGuard.verifyCustomerOwnership(customerId);
        return meterRepository.findByCustomerId(customerId).stream()
                .map(EntityMapper::toMeterResponse)
                .toList();
    }

    @Transactional
    public MeterResponse updateMeterStatus(Long id, MeterStatus status) {
        Meter meter = meterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Meter not found: " + id));
        meter.setStatus(status);
        return EntityMapper.toMeterResponse(meterRepository.save(meter));
    }

    @Transactional(readOnly = true)
    public List<MeterResponse> getAllMeters() {
        return meterRepository.findAll().stream()
                .map(EntityMapper::toMeterResponse)
                .toList();
    }
}
