package ro.alexandru.marketplace.repository.Order;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.alexandru.marketplace.entity.Order.OrderItem;

public interface OrderItemRepository  extends JpaRepository<OrderItem, Long> {
}
