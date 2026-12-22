package ro.alexandru.marketplace.repository.Cart;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import ro.alexandru.marketplace.entity.Cart.Cart;

import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {

    // the cart with its items and their products, all in one query
    @EntityGraph(attributePaths = {"items", "items.product"})
    Optional<Cart> findByUserId(Long userId);
}
