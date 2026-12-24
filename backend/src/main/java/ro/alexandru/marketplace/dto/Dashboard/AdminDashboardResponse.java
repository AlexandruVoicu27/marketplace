package ro.alexandru.marketplace.dto.Dashboard;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

public record AdminDashboardResponse(
        // the chosen month
        YearMonth month,
        BigDecimal revenue,
        int unitsSold,
        long orderCount,
        DailySalesResponse bestDay,              // null = nothing sold this month
        List<DailySalesResponse> days,           // only the days with sales
        List<ProductSalesResponse> topProducts,  // at most 5, most pieces first
        List<SellerSalesResponse> topSellers,    // at most 5, most money first

        // right now
        long ordersToShip,
        long sellerRequests,
        long userCount,                          // all accounts: buyers, sellers and the admin
        long buyerCount,
        long sellerCount,
        long productCount                        // on sale, without the hidden ones
) {
}
