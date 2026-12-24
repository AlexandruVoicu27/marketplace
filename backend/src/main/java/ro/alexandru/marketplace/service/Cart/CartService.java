package ro.alexandru.marketplace.service.Cart;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.alexandru.marketplace.cache.CachedUser;
import ro.alexandru.marketplace.dto.Cart.AddToCartRequest;
import ro.alexandru.marketplace.dto.Cart.CartResponse;
import ro.alexandru.marketplace.dto.Cart.UpdateQuantityRequest;
import ro.alexandru.marketplace.entity.Cart.Cart;
import ro.alexandru.marketplace.entity.Cart.CartItem;
import ro.alexandru.marketplace.entity.Product.Product;
import ro.alexandru.marketplace.exceptions.BadRequestException;
import ro.alexandru.marketplace.exceptions.NotFoundException;
import ro.alexandru.marketplace.repository.Cart.CartItemRepository;
import ro.alexandru.marketplace.repository.Cart.CartRepository;
import ro.alexandru.marketplace.repository.Product.ProductRepository;
import ro.alexandru.marketplace.repository.User.UserRepository;
import ro.alexandru.marketplace.service.Auth.CurrentUserService;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;

    // no cart yet -> answer with an empty one, without saving anything
    @Transactional(readOnly = true)
    public CartResponse getMyCart() {
        CachedUser user = currentUserService.get();
        return CartResponse.from(cartRepository.findByUserId(user.id()).orElseGet(Cart::new));
    }

    @Transactional
    public CartResponse addItem(AddToCartRequest request) {
        CachedUser user = currentUserService.get();

        //searches to see if the product is available
        Product product = productRepository.findByIdAndActiveTrue(request.productId())
                .orElseThrow(() -> new NotFoundException("Product " + request.productId() + " not found"));

        if (product.getSeller().getId().equals(user.id())) {
            throw new BadRequestException("You cannot buy your own product");
        }

        Cart cart = cartRepository.findByUserId(user.id())
                .orElseGet(() -> createCart(user.id()));     // first time: create the cart

        // is this product already in the cart?
        CartItem item = cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(product.getId()))
                .findFirst()
                .orElse(null);

        int alreadyInCart = (item == null) ? 0 : item.getQuantity();
        checkStock(product, (long) alreadyInCart + request.quantity());

        if (item == null) {
            item = new CartItem();
            item.setCart(cart);
            item.setProduct(product);
            item.setQuantity(request.quantity());
            cart.getItems().add(cartItemRepository.save(item));
        } else {
            item.setQuantity(alreadyInCart + request.quantity());
        }
        return CartResponse.from(cart);
    }

    @Transactional
    public CartResponse updateQuantity(Long itemId, UpdateQuantityRequest request) {
        Cart cart = findMyCart();
        CartItem item = findItem(cart, itemId);

        if (!item.getProduct().isActive()) {
            throw new BadRequestException("'" + item.getProduct().getName() + "' is no longer available");
        }
        checkStock(item.getProduct(), request.quantity());

        item.setQuantity(request.quantity());
        return CartResponse.from(cart);
    }

    @Transactional
    public CartResponse removeItem(Long itemId) {
        Cart cart = findMyCart();
        cart.getItems().remove(findItem(cart, itemId));
        return CartResponse.from(cart);
    }

    @Transactional
    public void clear() {
        CachedUser user = currentUserService.get();
        cartRepository.findByUserId(user.id())
                .ifPresent(cart -> cart.getItems().clear());
    }

    private Cart createCart(Long userId) {
        Cart cart = new Cart();
        cart.setUser(userRepository.getReferenceById(userId));
        return cartRepository.save(cart);
    }

    private Cart findMyCart() {
        CachedUser user = currentUserService.get();
        return cartRepository.findByUserId(user.id())
                .orElseThrow(() -> new NotFoundException("Your cart is empty"));
    }

    // searches only in MY cart, so another buyer's item id gives 404
    private CartItem findItem(Cart cart, Long itemId) {
        return cart.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Cart item " + itemId + " not found"));
    }

    private void checkStock(Product product, long wanted) {
        if (wanted > product.getStock()) {
            throw new BadRequestException("Only " + product.getStock() + " left of '" + product.getName() + "'");
        }
    }
}