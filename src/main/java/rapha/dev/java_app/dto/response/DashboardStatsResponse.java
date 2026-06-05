package rapha.dev.java_app.dto.response;

import java.math.BigDecimal;

public record DashboardStatsResponse(
        long totalCustomers,
        long activeMeters,
        long pendingBills,
        long approvedBills,
        long overdueBills,
        long paidBills,
        long unbilledReadings,
        BigDecimal totalOutstanding,
        long paymentsToday
) {
}
