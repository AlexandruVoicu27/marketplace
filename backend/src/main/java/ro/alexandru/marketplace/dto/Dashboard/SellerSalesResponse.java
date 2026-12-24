package ro.alexandru.marketplace.dto.Dashboard;

import java.math.BigDecimal;

// how much one seller sold (for the admin's dashboard)
public record SellerSalesResponse(
        Long sellerId,
        String sellerName,
        int unitsSold,
        BigDecimal revenue
) {
}
