package ro.alexandru.marketplace.dto.Cart;

// POST /api/cart/items  ->  { "productId": 1, "quantity": 2 }
public record AddToCartRequest(
        Long productId,
        int quantity
) {}
