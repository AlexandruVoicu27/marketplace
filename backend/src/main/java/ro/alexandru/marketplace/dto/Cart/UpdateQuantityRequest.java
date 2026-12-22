package ro.alexandru.marketplace.dto.Cart;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

// PUT /api/cart/items/{itemId}  ->  { "quantity": 3 }
public record UpdateQuantityRequest(
        @NotNull(message = "Quantity is required")
        @Positive(message = "Quantity must be at least 1")
        Integer quantity
) {}
