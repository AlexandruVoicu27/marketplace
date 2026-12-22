package ro.alexandru.marketplace.dto.Cart;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

// POST /api/cart/items  ->  { "productId": 1, "quantity": 2 }
public record AddToCartRequest(
        @NotNull(message = "Product is required")
        Long productId,

        @NotNull(message = "Quantity is required")
        @Positive(message = "Quantity must be at least 1")
        Integer quantity
) {}
