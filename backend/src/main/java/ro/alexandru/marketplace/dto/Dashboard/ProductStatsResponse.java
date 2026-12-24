package ro.alexandru.marketplace.dto.Dashboard;

import ro.alexandru.marketplace.dto.Products.ProductResponse;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

public record ProductStatsResponse(
        ProductResponse product,
        YearMonth month,
        int unitsSold,              // in this month
        BigDecimal revenue,         // in this month
        int totalUnitsSold,         // since the beginning
        BigDecimal totalRevenue,    // since the beginning
        List<DailySalesResponse> days
) {
}