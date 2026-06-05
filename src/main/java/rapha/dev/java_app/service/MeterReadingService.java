package rapha.dev.java_app.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rapha.dev.java_app.domain.entity.Meter;
import rapha.dev.java_app.domain.entity.MeterReading;
import rapha.dev.java_app.domain.entity.User;
import rapha.dev.java_app.domain.enums.MeterStatus;
import rapha.dev.java_app.domain.repository.MeterReadingRepository;
import rapha.dev.java_app.domain.repository.MeterRepository;
import rapha.dev.java_app.domain.repository.UserRepository;
import rapha.dev.java_app.dto.request.MeterReadingRequest;
import rapha.dev.java_app.dto.response.MeterReadingResponse;
import rapha.dev.java_app.exception.BusinessRuleException;
import rapha.dev.java_app.exception.ResourceNotFoundException;
import rapha.dev.java_app.security.SecurityUtils;
import rapha.dev.java_app.util.EntityMapper;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MeterReadingService {

    private final MeterReadingRepository meterReadingRepository;
    private final MeterRepository meterRepository;
    private final UserRepository userRepository;

    @Transactional
    public MeterReadingResponse captureReading(MeterReadingRequest request) {
        Meter meter = meterRepository.findById(request.meterId())
                .orElseThrow(() -> new ResourceNotFoundException("Meter not found: " + request.meterId()));

        if (meter.getStatus() != MeterStatus.ACTIVE) {
            throw new BusinessRuleException("Only active meters can receive readings");
        }

        int month = request.readingDate().getMonthValue();
        int year = request.readingDate().getYear();

        if (meterReadingRepository.existsByMeterIdAndReadingMonthAndReadingYear(meter.getId(), month, year)) {
            throw new BusinessRuleException("Only one reading is allowed per meter per month/year");
        }

        BigDecimal previousReading = meterReadingRepository
                .findTopByMeterIdOrderByReadingYearDescReadingMonthDesc(meter.getId())
                .map(MeterReading::getCurrentReading)
                .orElse(BigDecimal.ZERO);

        if (request.currentReading().compareTo(previousReading) <= 0) {
            throw new BusinessRuleException("Current reading must be greater than previous reading");
        }

        User operator = userRepository.findByEmail(SecurityUtils.getCurrentUserEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Operator user not found"));

        MeterReading reading = MeterReading.builder()
                .meter(meter)
                .capturedBy(operator)
                .previousReading(previousReading)
                .currentReading(request.currentReading())
                .readingDate(request.readingDate())
                .readingMonth(month)
                .readingYear(year)
                .build();

        return EntityMapper.toMeterReadingResponse(meterReadingRepository.save(reading));
    }

    @Transactional(readOnly = true)
    public MeterReadingResponse getReadingById(Long id) {
        return meterReadingRepository.findById(id)
                .map(EntityMapper::toMeterReadingResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Meter reading not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<MeterReadingResponse> getAllReadings() {
        return meterReadingRepository.findAll().stream()
                .map(EntityMapper::toMeterReadingResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MeterReadingResponse> getReadingsByMeter(Long meterId) {
        if (!meterRepository.existsById(meterId)) {
            throw new ResourceNotFoundException("Meter not found: " + meterId);
        }
        return meterReadingRepository.findByMeterIdOrderByReadingYearDescReadingMonthDesc(meterId).stream()
                .map(EntityMapper::toMeterReadingResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MeterReadingResponse> getUnbilledReadings() {
        return meterReadingRepository.findUnbilledReadings().stream()
                .map(EntityMapper::toMeterReadingResponse)
                .toList();
    }
}
