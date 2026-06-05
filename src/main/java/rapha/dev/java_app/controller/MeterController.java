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
import rapha.dev.java_app.domain.enums.MeterStatus;
import rapha.dev.java_app.dto.request.MeterRequest;
import rapha.dev.java_app.dto.response.MeterResponse;
import rapha.dev.java_app.service.MeterService;

import java.util.List;

// Physical meters assigned to customers. Types: WATER or ELECTRICITY.
@RestController
@RequestMapping("/api/meters")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Meter Management")
@PreAuthorize("isAuthenticated()")
public class MeterController {

    private final MeterService meterService;

    // Admin registers a new meter and links it to an existing customer.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create meter")
    public MeterResponse createMeter(@Valid @RequestBody MeterRequest request) {
        return meterService.createMeter(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update meter")
    public MeterResponse updateMeter(@PathVariable Long id, @Valid @RequestBody MeterRequest request) {
        return meterService.updateMeter(id, request);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR', 'FINANCE')")
    @Operation(summary = "List all meters")
    public List<MeterResponse> getAllMeters() {
        return meterService.getAllMeters();
    }

    @GetMapping("/number/{meterNumber}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR', 'FINANCE', 'CUSTOMER')")
    @Operation(summary = "Get meter by number")
    public MeterResponse getMeterByNumber(@PathVariable String meterNumber) {
        return meterService.getMeterByNumber(meterNumber);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update meter status")
    public MeterResponse updateMeterStatus(@PathVariable Long id, @RequestParam MeterStatus status) {
        return meterService.updateMeterStatus(id, status);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR', 'FINANCE', 'CUSTOMER')")
    @Operation(summary = "Get meter by ID")
    public MeterResponse getMeterById(@PathVariable Long id) {
        return meterService.getMeterById(id);
    }

    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR', 'FINANCE', 'CUSTOMER')")
    @Operation(summary = "Get meters by customer")
    public List<MeterResponse> getMetersByCustomer(@PathVariable Long customerId) {
        return meterService.getMetersByCustomer(customerId);
    }
}
