package ro.alexandru.marketplace.repository.Order;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.alexandru.marketplace.entity.Order.Order;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByBuyerIdOrderByCreatedAtDesc(Long buyerId);
}
