package ro.alexandru.marketplace.controller.Cart;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ro.alexandru.marketplace.dto.Cart.AddToCartRequest;
import ro.alexandru.marketplace.dto.Cart.CartResponse;
import ro.alexandru.marketplace.dto.Cart.UpdateQuantityRequest;
import ro.alexandru.marketplace.service.Cart.CartService;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    //cosul meu
    @GetMapping
    public CartResponse getMyCart() {
        return cartService.getMyCart();
    }

    //adauga in cos (daca produsul e deja in cos, creste cantitatea)
    @PostMapping("/items")
    public CartResponse addItem(@Valid @RequestBody AddToCartRequest request) {
        return cartService.addItem(request);
    }

    //schimba cantitatea
    @PutMapping("/items/{itemId}")
    public CartResponse updateQuantity(@PathVariable Long itemId, @Valid @RequestBody UpdateQuantityRequest request) {
        return cartService.updateQuantity(itemId, request);
    }

    //scoate un produs din cos
    @DeleteMapping("/items/{itemId}")
    public CartResponse removeItem(@PathVariable Long itemId) {
        return cartService.removeItem(itemId);
    }

    //goleste cosul
    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clear() {
        cartService.clear();
    }
}