package ro.alexandru.marketplace.dto.Orders;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import ro.alexandru.marketplace.entity.Order.PaymentMethod;

// POST /api/orders/checkout
// { "address": { "fullName": "Ana Marin", "phone": "0712345678", "county": "Cluj", "city": "Cluj-Napoca",
//                "street": "Strada Lalelelor", "number": "12" }, "paymentMethod": "CASH_ON_DELIVERY" }
// the products come from the buyer's cart, not from this request
public record CheckoutRequest(

        @NotNull(message = "Address is required")
        @Valid      // without it, the rules inside AddressRequest are not checked
        AddressRequest address,

        @NotNull(message = "Payment method is required")
        PaymentMethod paymentMethod
) {}
