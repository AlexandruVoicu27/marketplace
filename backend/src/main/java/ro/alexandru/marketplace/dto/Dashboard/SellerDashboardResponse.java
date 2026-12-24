package ro.alexandru.marketplace.dto.Dashboard;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

public record SellerDashboardResponse(
        YearMonth month,
        BigDecimal revenue,
        int unitsSold,
        long orderCount,
        DailySalesResponse bestDay,           // null = nothing sold this month
        ProductSalesResponse bestProduct,     // null = nothing sold this month
        ProductSalesResponse worstProduct,    // null = fewer than 2 products on sale
        List<DailySalesResponse> days,        // only the days with sales
        List<ProductSalesResponse> products   // all products, best sold first
) {
}