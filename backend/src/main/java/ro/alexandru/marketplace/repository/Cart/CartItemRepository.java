package ro.alexandru.marketplace.repository.Cart;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.alexandru.marketplace.entity.Cart.CartItem;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

}
