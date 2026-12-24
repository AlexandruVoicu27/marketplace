package ro.alexandru.marketplace.dto.Dashboard;

import java.math.BigDecimal;

// how much one product sold
public record ProductSalesResponse(
        Long productId,
        String productName,
        String imageUrl,
        boolean active,
        int stock,
        int unitsSold,
        BigDecimal revenue
) {
}