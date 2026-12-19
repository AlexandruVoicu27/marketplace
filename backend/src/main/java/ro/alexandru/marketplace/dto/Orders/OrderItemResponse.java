package ro.alexandru.marketplace.dto.Orders;

import ro.alexandru.marketplace.entity.Order.OrderItem;

import java.math.BigDecimal;

// one line in an order
public record OrderItemResponse(
        Long id,
        Long productId,
        String productName,
        int quantity,
        BigDecimal unitPrice,    // the price SAVED at checkout, not the product's current price
        BigDecimal lineTotal     // unitPrice x quantity
) {
    // call only inside a @Transactional service method: item.getProduct() is LAZY
    public static OrderItemResponse from(OrderItem item) {
        BigDecimal lineTotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));

        return new OrderItemResponse(
                item.getId(),
                item.getProduct().getId(),
                item.getProduct().getName(),
                item.getQuantity(),
                item.getUnitPrice(),
                lineTotal
        );
    }
}
