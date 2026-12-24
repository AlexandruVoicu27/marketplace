package ro.alexandru.marketplace.dto.Cart;

import ro.alexandru.marketplace.entity.Cart.CartItem;
import ro.alexandru.marketplace.entity.Product.Product;

import java.math.BigDecimal;

// one line in the cart
public record CartItemResponse(
        Long id,                 // the cart item id (used by PUT / DELETE /api/cart/items/{itemId})
        Long productId,
        String productName,
        String imageUrl,
        BigDecimal unitPrice,    // the product's CURRENT price (the cart is not an order yet)
        int quantity,
        BigDecimal lineTotal     // unitPrice x quantity
) {
    public static CartItemResponse from(CartItem item) {
        Product product = item.getProduct();
        BigDecimal lineTotal = product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));

        return new CartItemResponse(
                item.getId(),
                product.getId(),
                product.getName(),
                product.getImageUrl(),
                product.getPrice(),
                item.getQuantity(),
                lineTotal
        );
    }
}
