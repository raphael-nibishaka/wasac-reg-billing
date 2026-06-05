package rapha.dev.java_app.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class BillingFormatUtils {

    private static final DateTimeFormatter BILLING_PERIOD =
            DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH);

    private BillingFormatUtils() {
    }

    public static String billingPeriod(int month, int year) {
        return LocalDate.of(year, month, 1).format(BILLING_PERIOD);
    }

    public static String formatFrw(BigDecimal amount) {
        if (amount == null) {
            return "0.00";
        }
        return String.format(Locale.US, "%,.2f", amount);
    }
}
