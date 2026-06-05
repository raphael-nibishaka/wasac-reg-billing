package rapha.dev.java_app.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rapha.dev.java_app.dto.response.DashboardStatsResponse;
import rapha.dev.java_app.service.DashboardService;

// Aggregated KPIs for admin/finance dashboards (counts, revenue, overdue totals).
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Dashboard")
@PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/stats")
    @Operation(summary = "Get dashboard statistics")
    public DashboardStatsResponse getStats() {
        return dashboardService.getStats();
    }
}
