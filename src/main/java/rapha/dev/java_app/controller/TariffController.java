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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import rapha.dev.java_app.domain.enums.MeterType;

import java.time.LocalDate;
import rapha.dev.java_app.dto.request.TariffRequest;
import rapha.dev.java_app.dto.response.TariffResponse;
import rapha.dev.java_app.service.TariffService;

import java.util.List;

// Tariff versions per meter type — FLAT_RATE (single rate) or TIER_BASED (consumption bands). Admin only.
@RestController
@RequestMapping("/api/tariffs")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Tariff Configuration")
@PreAuthorize("hasRole('ADMIN')")
public class TariffController {

    private final TariffService tariffService;

    // New tariff version; effectiveFrom controls which tariff applies on a given billing date.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create tariff version")
    public TariffResponse createTariff(@Valid @RequestBody TariffRequest request) {
        return tariffService.createTariffVersion(request);
    }

    @GetMapping
    @Operation(summary = "List all tariffs")
    public List<TariffResponse> getAllTariffs() {
        return tariffService.getAllTariffs();
    }

    @GetMapping("/active")
    @Operation(summary = "Get active tariff for date")
    public TariffResponse getActiveTariff(
            @RequestParam MeterType meterType,
            @RequestParam(required = false) LocalDate date
    ) {
        return tariffService.getActiveTariff(meterType, date);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get tariff by ID")
    public TariffResponse getTariffById(@PathVariable Long id) {
        return tariffService.getTariffById(id);
    }

    @GetMapping("/type/{meterType}")
    @Operation(summary = "Get tariffs by meter type")
    public List<TariffResponse> getTariffsByMeterType(@PathVariable MeterType meterType) {
        return tariffService.getTariffsByMeterType(meterType);
    }
}
