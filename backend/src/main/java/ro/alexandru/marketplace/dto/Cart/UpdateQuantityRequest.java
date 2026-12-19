package ro.alexandru.marketplace.dto.Cart;

// PUT /api/cart/items/{itemId}  ->  { "quantity": 3 }
public record UpdateQuantityRequest(
        int quantity
) {}
