package ro.alexandru.marketplace.dto.Orders;

import jakarta.validation.constraints.NotNull;
import ro.alexandru.marketplace.entity.Order.OrderStatus;

// PUT /api/admin/orders/{id}/status  ->  { "status": "SHIPPED" }
public record OrderStatusRequest(
        @NotNull(message = "Status is required")
        OrderStatus status
) {
}
