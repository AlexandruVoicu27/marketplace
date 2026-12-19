package ro.alexandru.marketplace.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.alexandru.marketplace.entity.OrderItem;

public interface OrderItemRepository  extends JpaRepository<OrderItem, Long> {
}
