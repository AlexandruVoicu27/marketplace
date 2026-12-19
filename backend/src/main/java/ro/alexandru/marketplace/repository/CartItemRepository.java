package ro.alexandru.marketplace.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.alexandru.marketplace.entity.CartItem;
import ro.alexandru.marketplace.entity.Order;

import java.util.List;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

}
