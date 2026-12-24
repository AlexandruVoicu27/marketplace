package ro.alexandru.marketplace.dto.Dashboard;

import java.math.BigDecimal;
import java.time.LocalDate;

// how much was sold in one day
public record DailySalesResponse(
        LocalDate date,
        int unitsSold,
        BigDecimal revenue
) {
}