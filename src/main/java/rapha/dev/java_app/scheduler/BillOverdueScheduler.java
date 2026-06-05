package rapha.dev.java_app.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import rapha.dev.java_app.service.BillService;

@Slf4j
@Component
@RequiredArgsConstructor
public class BillOverdueScheduler {

    private final BillService billService;

    @Scheduled(cron = "${app.billing.overdue-check-cron}")
    public void processOverdueBills() {
        int updated = billService.markOverdueBills();
        if (updated > 0) {
            log.info("Automatically marked {} bill(s) as overdue and notified customers", updated);
        }
    }
}
