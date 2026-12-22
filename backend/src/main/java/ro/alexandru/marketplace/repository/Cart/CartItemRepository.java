package ro.alexandru.marketplace.repository.Cart;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import ro.alexandru.marketplace.entity.Cart.Cart;
import ro.alexandru.marketplace.entity.Cart.CartItem;

import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    @EntityGraph(attributePaths = {"items", "items.product"})
    //items-load the lines in the cart
    Optional<Cart> findByUserId(Long userId);

}
