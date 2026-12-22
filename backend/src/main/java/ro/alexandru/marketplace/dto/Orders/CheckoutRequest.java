package ro.alexandru.marketplace.dto.Orders;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// POST /api/orders/checkout  ->  { "shippingAddress": "Str. Exemplu 1, Cluj-Napoca" }
// the products come from the buyer's cart, not from this request
public record CheckoutRequest(

        @NotBlank(message = "Shipping address is required")
        @Size(max = 255, message = "Shipping address can have at most 255 characters")
        String shippingAddress
) {}
