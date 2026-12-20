package ro.alexandru.marketplace.repository.Cart;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.alexandru.marketplace.entity.Cart.Cart;

import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {
    Optional<Cart> findByUserId(Long userId);
}
