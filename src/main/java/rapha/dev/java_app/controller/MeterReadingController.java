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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import rapha.dev.java_app.dto.request.MeterReadingRequest;
import rapha.dev.java_app.dto.response.MeterReadingResponse;
import rapha.dev.java_app.service.MeterReadingService;

import java.util.List;

// Field readings captured by operators; unbilled readings feed bill generation.
@RestController
@RequestMapping("/api/meter-readings")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Meter Reading Management")
@PreAuthorize("isAuthenticated()")
public class MeterReadingController {

    private final MeterReadingService meterReadingService;

    // Operator records current index; must be >= previous reading on the same meter.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('OPERATOR')")
    @Operation(summary = "Capture meter reading")
    public MeterReadingResponse captureReading(@Valid @RequestBody MeterReadingRequest request) {
        return meterReadingService.captureReading(request);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR', 'FINANCE')")
    @Operation(summary = "List all meter readings")
    public List<MeterReadingResponse> getAllReadings() {
        return meterReadingService.getAllReadings();
    }

    @GetMapping("/unbilled")
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
    @Operation(summary = "List unbilled readings")
    public List<MeterReadingResponse> getUnbilledReadings() {
        return meterReadingService.getUnbilledReadings();
    }

    @GetMapping("/meter/{meterId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR', 'FINANCE')")
    @Operation(summary = "Get readings by meter")
    public List<MeterReadingResponse> getReadingsByMeter(@PathVariable Long meterId) {
        return meterReadingService.getReadingsByMeter(meterId);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR', 'FINANCE')")
    @Operation(summary = "Get reading by ID")
    public MeterReadingResponse getReadingById(@PathVariable Long id) {
        return meterReadingService.getReadingById(id);
    }
}
