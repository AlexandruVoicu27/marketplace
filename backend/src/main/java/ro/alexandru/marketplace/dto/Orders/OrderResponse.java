package ro.alexandru.marketplace.dto.Orders;

import ro.alexandru.marketplace.entity.Order.Order;
import ro.alexandru.marketplace.entity.Order.OrderStatus;
import ro.alexandru.marketplace.entity.Order.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

// a whole order: used by the buyer ("my orders") and by the admin ("all orders")
public record OrderResponse(
        Long id,
        OrderStatus status,
        BigDecimal totalPrice,
        String shippingAddress,
        PaymentMethod paymentMethod,
        LocalDateTime createdAt,
        Long buyerId,
        String buyerName,        // useful in the admin's order list
        List<OrderItemResponse> items
) {
    // call only inside a @Transactional service method: buyer and items are LAZY
    public static OrderResponse from(Order order) {
        List<OrderItemResponse> items = order.getItems().stream()
                .map(OrderItemResponse::from)
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getStatus(),
                order.getTotalPrice(),
                order.getShippingAddress(),
                order.getPaymentMethod(),
                order.getCreatedAt(),
                order.getBuyer().getId(),
                order.getBuyer().getFullName(),
                items
        );
    }
}
