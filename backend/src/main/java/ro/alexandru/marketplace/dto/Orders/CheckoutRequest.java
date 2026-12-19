package ro.alexandru.marketplace.dto.Orders;

// POST /api/orders/checkout  ->  { "shippingAddress": "Str. Exemplu 1, Cluj-Napoca" }
// the products come from the buyer's cart, not from this request
public record CheckoutRequest(
        String shippingAddress
) {}
